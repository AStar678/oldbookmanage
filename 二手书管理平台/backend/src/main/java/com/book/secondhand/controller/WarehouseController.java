package com.book.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.Result;
import com.book.secondhand.entity.*;
import com.book.secondhand.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/warehouse")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    // ==================== 入库 ====================

    @GetMapping("/pending-inbound")
    public Result<Page<RecycleRequest>> pendingInbound(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(warehouseService.pendingInbound(current, size, keyword));
    }

    @PostMapping("/inbound/{requestId}")
    public Result<Inventory> confirmInbound(@PathVariable Long requestId,
                                             @RequestBody Map<String, Object> body) {
        Integer quality = body.get("quality") != null ? (Integer) body.get("quality") : 2;
        BigDecimal cost = body.get("cost") != null ? new BigDecimal(body.get("cost").toString()) : BigDecimal.ZERO;
        String warehouseCode = (String) body.get("warehouseCode");
        String shelfCode = (String) body.get("shelfCode");
        String location = (String) body.get("location");
        String remark = (String) body.get("remark");
        return Result.success(warehouseService.confirmInbound(
                requestId, quality, cost, warehouseCode, shelfCode, location, remark));
    }

    // ==================== 出库 ====================

    @GetMapping("/pending-outbound")
    public Result<Page<SalesOrder>> pendingOutbound(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(warehouseService.pendingOutbound(current, size, keyword));
    }

    @PostMapping("/outbound/{orderId}")
    public Result<Void> confirmOutbound(@PathVariable Long orderId) {
        warehouseService.confirmOutbound(orderId);
        return Result.success();
    }

    @GetMapping("/order-items/{orderId}")
    public Result<List<SalesOrderItem>> getOrderItems(@PathVariable Long orderId) {
        return Result.success(warehouseService.getOrderItems(orderId));
    }

    // ==================== 退换货 ====================

    @GetMapping("/pending-returns")
    public Result<Map<String, Object>> pendingReturns(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(warehouseService.enrichedPendingReturns(current, size));
    }

    @PostMapping("/handle-return/{id}")
    public Result<Void> handleReturn(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        boolean approved = Boolean.TRUE.equals(body.get("approved"));
        Long newInventoryId = body.get("newInventoryId") != null ?
                Long.valueOf(body.get("newInventoryId").toString()) : null;
        warehouseService.handleReturn(id, approved, newInventoryId);
        return Result.success();
    }

    // ==================== 已完成 ====================

    @GetMapping("/completed-inbound")
    public Result<Page<RecycleRequest>> completedInbound(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(warehouseService.completedInbound(current, size));
    }

    @GetMapping("/completed-outbound")
    public Result<Page<SalesOrder>> completedOutbound(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(warehouseService.completedOutbound(current, size));
    }

    // ==================== 货架 ====================

    @GetMapping("/shelves")
    public Result<List<WarehouseShelf>> listShelves() {
        return Result.success(warehouseService.listShelves());
    }

    // ==================== 可用库存 ====================

    @GetMapping("/available-inventory")
    public Result<List<Inventory>> availableInventory(
            @RequestParam(required = false) String keyword) {
        return Result.success(warehouseService.availableInventory(keyword));
    }
}
