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

@Service
@RequiredArgsConstructor
public class ExchangeService {

    private final ExchangeRecordMapper exchangeRecordMapper;
    private final InventoryMapper inventoryMapper;
    private final SalesOrderMapper salesOrderMapper;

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

    public Page<ExchangeRecord> page(int current, int size) {
        Page<ExchangeRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<ExchangeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ExchangeRecord::getCreateTime);
        return exchangeRecordMapper.selectPage(page, wrapper);
    }
}
