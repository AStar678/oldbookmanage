package com.book.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.BusinessException;
import com.book.secondhand.dto.OrderItemRequest;
import com.book.secondhand.dto.OrderRequest;
import com.book.secondhand.entity.*;
import com.book.secondhand.mapper.*;
import com.book.secondhand.vo.OrderItemVO;
import com.book.secondhand.vo.SalesOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SalesOrderService {

    private final SalesOrderMapper salesOrderMapper;
    private final SalesOrderItemMapper salesOrderItemMapper;
    private final InventoryMapper inventoryMapper;
    private final BookInfoMapper bookInfoMapper;

    @Transactional
    public SalesOrder createOrder(OrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BusinessException("订单商品不能为空");
        }

        String orderNo = "SO" + System.currentTimeMillis();
        String transactionCode = UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        SalesOrder order = new SalesOrder();
        order.setOrderNo(orderNo);
        order.setBuyerName(request.getBuyerName());
        order.setBuyerPhone(request.getBuyerPhone());
        order.setBuyerAddress(request.getBuyerAddress());
        order.setTransactionCode(transactionCode);
        order.setStatus(0);
        order.setRemark(request.getRemark());
        order.setTotalAmount(BigDecimal.ZERO);
        salesOrderMapper.insert(order);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.getItems()) {
            Inventory inventory = inventoryMapper.selectById(itemReq.getInventoryId());
            if (inventory == null) {
                throw new BusinessException("库存商品不存在");
            }
            if (inventory.getStatus() != 1) {
                throw new BusinessException("商品未上架或已售出: " + inventory.getCode());
            }

            BookInfo bookInfo = bookInfoMapper.selectById(inventory.getBookInfoId());

            SalesOrderItem item = new SalesOrderItem();
            item.setOrderId(order.getId());
            item.setInventoryId(inventory.getId());
            item.setBookTitle(bookInfo != null ? bookInfo.getTitle() : "");
            item.setQuality(inventory.getQuality());
            item.setCode(inventory.getCode());
            item.setSalePrice(itemReq.getSalePrice());
            item.setQuantity(1);
            item.setAmount(itemReq.getSalePrice());
            salesOrderItemMapper.insert(item);

            totalAmount = totalAmount.add(itemReq.getSalePrice());

            inventory.setStatus(2);
            inventory.setSalePrice(itemReq.getSalePrice());
            inventoryMapper.updateById(inventory);
        }

        order.setTotalAmount(totalAmount);
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        salesOrderMapper.updateById(order);

        return order;
    }

    // 管理员批准移交仓库（status 1→2，仓库端才能看到）
    @Transactional
    public void approveWarehouse(Long orderId) {
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("当前状态不允许移交仓库（需已付款状态）");
        }
        order.setStatus(2); // 已批准，待仓库发货
        salesOrderMapper.updateById(order);
    }

    @Transactional
    public void shipOrder(Long orderId) {
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("订单状态不正确");
        }
        order.setStatus(3);
        order.setShipTime(LocalDateTime.now());
        salesOrderMapper.updateById(order);
    }

    @Transactional
    public void completeOrder(Long orderId) {
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 3) {
            throw new BusinessException("订单状态不正确");
        }
        order.setStatus(4);
        order.setCompleteTime(LocalDateTime.now());
        salesOrderMapper.updateById(order);
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() >= 3) {
            throw new BusinessException("已发货的订单不能取消");
        }

        List<SalesOrderItem> items = salesOrderItemMapper.selectList(
                new LambdaQueryWrapper<SalesOrderItem>().eq(SalesOrderItem::getOrderId, orderId)
        );
        for (SalesOrderItem item : items) {
            Inventory inventory = inventoryMapper.selectById(item.getInventoryId());
            if (inventory != null) {
                inventory.setStatus(1);
                inventoryMapper.updateById(inventory);
            }
        }

        order.setStatus(5);
        salesOrderMapper.updateById(order);
    }

    public SalesOrderVO getById(Long id) {
        SalesOrder order = salesOrderMapper.selectById(id);
        if (order == null) return null;
        return convertToVO(order);
    }

    public SalesOrderVO getByOrderNo(String orderNo) {
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalesOrder::getOrderNo, orderNo);
        SalesOrder order = salesOrderMapper.selectOne(wrapper);
        if (order == null) return null;
        return convertToVO(order);
    }

    public Page<SalesOrderVO> page(int current, int size, String keyword, Integer status) {
        Page<SalesOrder> page = new Page<>(current, size);
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SalesOrder::getOrderNo, keyword)
                    .or().like(SalesOrder::getBuyerName, keyword)
                    .or().like(SalesOrder::getBuyerPhone, keyword)
                    .or().like(SalesOrder::getTransactionCode, keyword));
        }
        if (status != null) {
            wrapper.eq(SalesOrder::getStatus, status);
        }
        wrapper.orderByDesc(SalesOrder::getCreateTime);

        Page<SalesOrder> result = salesOrderMapper.selectPage(page, wrapper);
        List<SalesOrderVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        Page<SalesOrderVO> voPage = new Page<>();
        voPage.setCurrent(result.getCurrent());
        voPage.setSize(result.getSize());
        voPage.setTotal(result.getTotal());
        voPage.setPages(result.getPages());
        voPage.setRecords(records);
        return voPage;
    }

    private SalesOrderVO convertToVO(SalesOrder order) {
        SalesOrderVO vo = new SalesOrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setBuyerName(order.getBuyerName());
        vo.setBuyerPhone(order.getBuyerPhone());
        vo.setBuyerAddress(order.getBuyerAddress());
        vo.setTransactionCode(order.getTransactionCode());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setStatus(order.getStatus());
        vo.setStatusLabel(getStatusLabel(order.getStatus()));
        vo.setRemark(order.getRemark());
        vo.setCreateTime(order.getCreateTime());
        vo.setUpdateTime(order.getUpdateTime());
        vo.setPayTime(order.getPayTime());
        vo.setShipTime(order.getShipTime());
        vo.setCompleteTime(order.getCompleteTime());

        List<SalesOrderItem> items = salesOrderItemMapper.selectList(
                new LambdaQueryWrapper<SalesOrderItem>().eq(SalesOrderItem::getOrderId, order.getId())
        );
        vo.setItems(items.stream().map(this::convertItemToVO).collect(Collectors.toList()));

        return vo;
    }

    private OrderItemVO convertItemToVO(SalesOrderItem item) {
        OrderItemVO vo = new OrderItemVO();
        vo.setId(item.getId());
        vo.setInventoryId(item.getInventoryId());
        vo.setBookTitle(item.getBookTitle());
        vo.setQuality(item.getQuality());
        vo.setQualityLabel(getQualityLabel(item.getQuality()));
        vo.setCode(item.getCode());
        vo.setSalePrice(item.getSalePrice());
        vo.setQuantity(item.getQuantity());
        vo.setAmount(item.getAmount());
        return vo;
    }

    public List<SalesOrder> queryByPhone(String phone) {
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SalesOrder::getBuyerPhone, phone);
        wrapper.orderByDesc(SalesOrder::getCreateTime);
        return salesOrderMapper.selectList(wrapper);
    }

    private String getStatusLabel(Integer status) {
        return switch (status) {
            case 0 -> "待付款";
            case 1 -> "已付款";
            case 2 -> "已批准(待发货)";
            case 3 -> "已发货";
            case 4 -> "已完成";
            case 5 -> "已取消";
            default -> "未知";
        };
    }

    private String getQualityLabel(Integer quality) {
        return switch (quality) {
            case 1 -> "优";
            case 2 -> "良";
            case 3 -> "一般";
            default -> "未知";
        };
    }
}
