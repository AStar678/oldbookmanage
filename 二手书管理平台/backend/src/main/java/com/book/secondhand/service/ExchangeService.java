package com.book.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.BusinessException;
import com.book.secondhand.dto.ExchangeRequest;
import com.book.secondhand.entity.*;
import com.book.secondhand.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExchangeService {

    private final ExchangeRecordMapper exchangeRecordMapper;
    private final InventoryMapper inventoryMapper;
    private final SalesOrderMapper salesOrderMapper;
    private final SalesOrderItemMapper salesOrderItemMapper;

    @Transactional
    public void exchange(ExchangeRequest request) {
        SalesOrder order = salesOrderMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        Inventory oldBook = inventoryMapper.selectById(request.getOldInventoryId());
        if (oldBook == null) {
            throw new BusinessException("旧书库存不存在");
        }

        Inventory newBook = inventoryMapper.selectById(request.getNewInventoryId());
        if (newBook == null) {
            throw new BusinessException("新书库存不存在");
        }
        if (newBook.getStatus() != 1) {
            throw new BusinessException("新书未上架或已售出");
        }

        // 旧书退回入库
        oldBook.setStatus(0);
        inventoryMapper.updateById(oldBook);

        // 新书出库
        newBook.setStatus(2);
        newBook.setSalePrice(oldBook.getSalePrice());
        inventoryMapper.updateById(newBook);

        // 记录换货
        ExchangeRecord record = new ExchangeRecord();
        record.setOrderId(request.getOrderId());
        record.setOldInventoryId(request.getOldInventoryId());
        record.setNewInventoryId(request.getNewInventoryId());
        record.setReason(request.getReason());
        record.setStatus(1);
        exchangeRecordMapper.insert(record);
    }

    // 管理员审批退换货申请（status 0→3，仓库端才能看到）
    public void approve(Long id) {
        ExchangeRecord record = exchangeRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("退换货记录不存在");
        }
        if (record.getStatus() != 0) {
            throw new BusinessException("该申请已处理");
        }
        record.setStatus(3); // 已审批，待仓库处理
        exchangeRecordMapper.updateById(record);
    }

    public Page<ExchangeRecord> page(int current, int size) {
        Page<ExchangeRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<ExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ExchangeRecord::getCreateTime);
        return exchangeRecordMapper.selectPage(page, wrapper);
    }

    // 买家提交退换货申请
    @Transactional
    public ExchangeRecord submitReturn(String phone, String transactionCode, String reason) {
        SalesOrder order = salesOrderMapper.selectOne(
                new LambdaQueryWrapper<SalesOrder>().eq(SalesOrder::getTransactionCode, transactionCode)
        );
        if (order == null) {
            throw new BusinessException("订单不存在，请检查交易码");
        }
        if (!order.getBuyerPhone().equals(phone)) {
            throw new BusinessException("手机号与订单不匹配");
        }

        // 查找订单的第一个商品作为退换货对象
        List<SalesOrderItem> items = salesOrderItemMapper.selectList(
                new LambdaQueryWrapper<SalesOrderItem>().eq(SalesOrderItem::getOrderId, order.getId())
        );
        Long oldInventoryId = items.isEmpty() ? null : items.get(0).getInventoryId();

        ExchangeRecord record = new ExchangeRecord();
        record.setOrderId(order.getId());
        record.setOldInventoryId(oldInventoryId);
        record.setReason(reason);
        record.setStatus(0); // 待管理审核
        exchangeRecordMapper.insert(record);
        return record;
    }

    // 买家按手机号查询退换货记录
    public List<ExchangeRecord> queryByPhone(String phone) {
        // 先查找该手机号的所有订单
        List<SalesOrder> orders = salesOrderMapper.selectList(
                new LambdaQueryWrapper<SalesOrder>().eq(SalesOrder::getBuyerPhone, phone)
        );
        if (orders.isEmpty()) {
            return List.of();
        }
        List<Long> orderIds = orders.stream().map(SalesOrder::getId).toList();
        return exchangeRecordMapper.selectList(
                new LambdaQueryWrapper<ExchangeRecord>()
                        .in(ExchangeRecord::getOrderId, orderIds)
                        .orderByDesc(ExchangeRecord::getCreateTime)
        );
    }
}
