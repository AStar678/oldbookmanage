package com.book.secondhand.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.secondhand.common.Result;
import com.book.secondhand.entity.Inventory;
import com.book.secondhand.entity.SalesOrder;
import com.book.secondhand.mapper.InventoryMapper;
import com.book.secondhand.mapper.SalesOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final InventoryMapper inventoryMapper;
    private final SalesOrderMapper salesOrderMapper;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = new HashMap<>();

        // 库存统计
        long totalInventory = inventoryMapper.selectCount(new LambdaQueryWrapper<>());
        long inStock = inventoryMapper.selectCount(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getStatus, 0));
        long onShelf = inventoryMapper.selectCount(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getStatus, 1));
        long sold = inventoryMapper.selectCount(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getStatus, 2));
        long returned = inventoryMapper.selectCount(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getStatus, 3));

        data.put("totalInventory", totalInventory);
        data.put("inStock", inStock);
        data.put("onShelf", onShelf);
        data.put("sold", sold);
        data.put("returned", returned);

        // 订单统计
        long totalOrders = salesOrderMapper.selectCount(new LambdaQueryWrapper<>());
        long pendingShip = salesOrderMapper.selectCount(
                new LambdaQueryWrapper<SalesOrder>().eq(SalesOrder::getStatus, 1));
        long shipped = salesOrderMapper.selectCount(
                new LambdaQueryWrapper<SalesOrder>().eq(SalesOrder::getStatus, 3));
        long completed = salesOrderMapper.selectCount(
                new LambdaQueryWrapper<SalesOrder>().eq(SalesOrder::getStatus, 4));

        data.put("totalOrders", totalOrders);
        data.put("pendingShip", pendingShip);
        data.put("shipped", shipped);
        data.put("completed", completed);

        // 总销售额（包括待发货、已发货、已完成）
        List<SalesOrder> paidOrders = salesOrderMapper.selectList(
                new LambdaQueryWrapper<SalesOrder>().ge(SalesOrder::getStatus, 1)
        );
        BigDecimal totalSales = paidOrders.stream()
                .map(SalesOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("totalSales", totalSales);

        // 净销售额（已发货 + 已完成）
        List<SalesOrder> netOrders = salesOrderMapper.selectList(
                new LambdaQueryWrapper<SalesOrder>().ge(SalesOrder::getStatus, 3)
        );
        BigDecimal netSales = netOrders.stream()
                .map(SalesOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("netSales", netSales);

        // 总成本（所有库存的 cost 之和）
        List<Inventory> allInventory = inventoryMapper.selectList(new LambdaQueryWrapper<>());
        BigDecimal totalCost = allInventory.stream()
                .map(inv -> inv.getCost() != null ? inv.getCost() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("totalCost", totalCost);

        return Result.success(data);
    }
}
