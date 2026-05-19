package com.book.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.secondhand.entity.WarehouseShelf;
import com.book.secondhand.mapper.WarehouseShelfMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseShelfService {

    private final WarehouseShelfMapper warehouseShelfMapper;

    public List<WarehouseShelf> listAll() {
        LambdaQueryWrapper<WarehouseShelf> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(WarehouseShelf::getWarehouseCode).orderByAsc(WarehouseShelf::getShelfCode);
        return warehouseShelfMapper.selectList(wrapper);
    }
}
