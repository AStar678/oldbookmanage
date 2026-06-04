package com.book.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.BusinessException;
import com.book.secondhand.entity.*;
import com.book.secondhand.mapper.*;
import com.book.secondhand.vo.SalesOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final RecycleRequestMapper recycleRequestMapper;
    private final SalesOrderMapper salesOrderMapper;
    private final SalesOrderItemMapper salesOrderItemMapper;
    private final ExchangeRecordMapper exchangeRecordMapper;
    private final InventoryMapper inventoryMapper;
    private final BookInfoMapper bookInfoMapper;
    private final WarehouseShelfMapper warehouseShelfMapper;

    // ==================== 入库 ====================

    /**
     * 查询待入库的回收申请（status=6 管理已批准移交仓库）
     */
    public Page<RecycleRequest> pendingInbound(int current, int size, String keyword) {
        Page<RecycleRequest> page = new Page<>(current, size);
        LambdaQueryWrapper<RecycleRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecycleRequest::getStatus, 6);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(RecycleRequest::getBookTitle, keyword)
                    .or().like(RecycleRequest::getSellerName, keyword)
                    .or().like(RecycleRequest::getSellerPhone, keyword));
        }
        wrapper.orderByAsc(RecycleRequest::getPaymentTime);
        return recycleRequestMapper.selectPage(page, wrapper);
    }

    /**
     * 仓库确认入库：从回收申请创建库存，放至指定货架
     */
    @Transactional
    public Inventory confirmInbound(Long requestId, Integer quality, BigDecimal cost,
                                     String warehouseCode, String shelfCode,
                                     String location, String remark) {
        RecycleRequest request = recycleRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("回收申请不存在");
        }
        if (request.getStatus() != 6) {
            throw new BusinessException("当前状态不允许入库（需管理端已批准移交仓库）");
        }

        // 查找或创建 book_info
        BookInfo bookInfo = null;
        if (StringUtils.hasText(request.getIsbn())) {
            bookInfo = bookInfoMapper.selectOne(
                    new LambdaQueryWrapper<BookInfo>().eq(BookInfo::getIsbn, request.getIsbn()));
        }
        if (bookInfo == null) {
            bookInfo = new BookInfo();
            bookInfo.setIsbn(request.getIsbn());
            bookInfo.setTitle(request.getBookTitle());
            bookInfo.setAuthor(request.getAuthor());
            bookInfo.setPublisher(request.getPublisher());
            bookInfo.setCategory(request.getCategory());
            bookInfo.setPurchasePrice(cost);
            bookInfo.setSalePrice(BigDecimal.ZERO);
            bookInfoMapper.insert(bookInfo);
        }

        // 生成库存编号
        Integer count = inventoryMapper.countByShelf(warehouseCode, shelfCode);
        String code = String.format("%s-%s-%04d", warehouseCode, shelfCode, count + 1);

        Inventory inventory = new Inventory();
        inventory.setCode(code);
        inventory.setBookInfoId(bookInfo.getId());
        inventory.setRecycleRequestId(requestId);
        inventory.setQuality(quality != null ? quality : 2);
        inventory.setCost(cost != null ? cost : BigDecimal.ZERO);
        inventory.setStatus(1); // 已上架
        inventory.setWarehouseCode(warehouseCode);
        inventory.setShelfCode(shelfCode);
        inventory.setLocation(location);
        inventory.setRemark(remark);
        inventory.setInboundTime(LocalDateTime.now());
        inventory.setCreatorId(1L); // 仓库操作员
        inventoryMapper.insert(inventory);

        // 更新回收申请状态
        request.setStatus(5); // 已入库
        recycleRequestMapper.updateById(request);

        return inventory;
    }

    // ==================== 出库 ====================

    /**
     * 查询待出库的订单（status=2 管理已批准移交仓库）
     */
    public Page<SalesOrder> pendingOutbound(int current, int size, String keyword) {
        Page<SalesOrder> page = new Page<>(current, size);
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalesOrder::getStatus, 2);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SalesOrder::getOrderNo, keyword)
                    .or().like(SalesOrder::getBuyerName, keyword)
                    .or().like(SalesOrder::getBuyerPhone, keyword));
        }
        wrapper.orderByAsc(SalesOrder::getPayTime);
        return salesOrderMapper.selectPage(page, wrapper);
    }

    /**
     * 仓库确认发货
     */
    @Transactional
    public void confirmOutbound(Long orderId) {
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new BusinessException("当前状态不允许发货（需管理端已批准移交仓库）");
        }
        order.setStatus(3); // 已发货
        order.setShipTime(LocalDateTime.now());
        salesOrderMapper.updateById(order);
    }

    // ==================== 退换货 ====================

    /**
     * 查询待处理的退换货申请（status=3 管理已审批），附带订单和库存信息
     */
    public Map<String, Object> enrichedPendingReturns(int current, int size) {
        Page<ExchangeRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<ExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExchangeRecord::getStatus, 3);
        wrapper.orderByAsc(ExchangeRecord::getCreateTime);
        Page<ExchangeRecord> result = exchangeRecordMapper.selectPage(page, wrapper);

        List<Map<String, Object>> records = result.getRecords().stream().map(rec -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", rec.getId());
            item.put("orderId", rec.getOrderId());
            item.put("oldInventoryId", rec.getOldInventoryId());
            item.put("newInventoryId", rec.getNewInventoryId());
            item.put("reason", rec.getReason());
            item.put("status", rec.getStatus());
            item.put("createTime", rec.getCreateTime());
            // 关联订单
            if (rec.getOrderId() != null) {
                SalesOrder order = salesOrderMapper.selectById(rec.getOrderId());
                if (order != null) {
                    item.put("orderNo", order.getOrderNo());
                    item.put("buyerName", order.getBuyerName());
                    item.put("buyerPhone", order.getBuyerPhone());
                }
            }
            // 关联旧库存
            if (rec.getOldInventoryId() != null) {
                Inventory inv = inventoryMapper.selectById(rec.getOldInventoryId());
                if (inv != null) {
                    item.put("oldCode", inv.getCode());
                    item.put("oldQuality", inv.getQuality());
                    if (inv.getBookInfoId() != null) {
                        BookInfo book = bookInfoMapper.selectById(inv.getBookInfoId());
                        if (book != null) {
                            item.put("oldBookTitle", book.getTitle());
                        }
                    }
                }
            }
            return item;
        }).collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("records", records);
        response.put("total", result.getTotal());
        response.put("current", result.getCurrent());
        response.put("size", result.getSize());
        return response;
    }

    /**
     * 仓库处理退换货
     */
    @Transactional
    public void handleReturn(Long id, boolean approved, Long newInventoryId) {
        ExchangeRecord record = exchangeRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("退换货记录不存在");
        }
        if (record.getStatus() != 3) {
            throw new BusinessException("该申请尚未通过管理端审批");
        }

        if (approved && newInventoryId != null) {
            // 换货：旧书退回，新书出库
            Inventory oldInv = inventoryMapper.selectById(record.getOldInventoryId());
            if (oldInv != null) {
                oldInv.setStatus(1); // 退回上架
                inventoryMapper.updateById(oldInv);
            }
            Inventory newInv = inventoryMapper.selectById(newInventoryId);
            if (newInv != null) {
                newInv.setStatus(2); // 已售出
                if (oldInv != null) {
                    newInv.setSalePrice(oldInv.getSalePrice());
                }
                inventoryMapper.updateById(newInv);
            }
            record.setNewInventoryId(newInventoryId);
            record.setStatus(1); // 已完成
        } else if (approved) {
            // 退货：旧书退回上架
            Inventory oldInv = inventoryMapper.selectById(record.getOldInventoryId());
            if (oldInv != null) {
                oldInv.setStatus(1);
                inventoryMapper.updateById(oldInv);
            }
            record.setStatus(1);
        } else {
            // 驳回
            record.setStatus(2);
        }
        exchangeRecordMapper.updateById(record);
    }

    // ==================== 已完成 ====================

    public Page<RecycleRequest> completedInbound(int current, int size) {
        Page<RecycleRequest> page = new Page<>(current, size);
        LambdaQueryWrapper<RecycleRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecycleRequest::getStatus, 5);
        wrapper.orderByDesc(RecycleRequest::getUpdateTime);
        return recycleRequestMapper.selectPage(page, wrapper);
    }

    public Page<SalesOrder> completedOutbound(int current, int size) {
        Page<SalesOrder> page = new Page<>(current, size);
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SalesOrder::getStatus, List.of(3, 4)); // 已发货或已完成
        wrapper.orderByDesc(SalesOrder::getShipTime);
        return salesOrderMapper.selectPage(page, wrapper);
    }

    public List<SalesOrderItem> getOrderItems(Long orderId) {
        return salesOrderItemMapper.selectList(
                new LambdaQueryWrapper<SalesOrderItem>().eq(SalesOrderItem::getOrderId, orderId));
    }

    public List<WarehouseShelf> listShelves() {
        return warehouseShelfMapper.selectList(
                new LambdaQueryWrapper<WarehouseShelf>().orderByAsc(WarehouseShelf::getWarehouseCode, WarehouseShelf::getShelfCode));
    }

    public List<Inventory> availableInventory(String keyword) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getStatus, 1); // 已上架
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Inventory::getCode, keyword);
        }
        wrapper.orderByAsc(Inventory::getWarehouseCode, Inventory::getShelfCode);
        return inventoryMapper.selectList(wrapper);
    }
}
