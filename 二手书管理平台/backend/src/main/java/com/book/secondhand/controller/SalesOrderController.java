package com.book.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.Result;
import com.book.secondhand.dto.OrderRequest;
import com.book.secondhand.entity.SalesOrder;
import com.book.secondhand.service.SalesOrderService;
import com.book.secondhand.vo.SalesOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class SalesOrderController {

    private final SalesOrderService salesOrderService;

    @PostMapping
    public Result<SalesOrder> create(@RequestBody OrderRequest request) {
        return Result.success(salesOrderService.createOrder(request));
    }

    // 管理员批准移交仓库（status 1→2）
    @PutMapping("/{id}/approve-warehouse")
    public Result<Void> approveWarehouse(@PathVariable Long id) {
        salesOrderService.approveWarehouse(id);
        return Result.success();
    }

    @PutMapping("/{id}/ship")
    public Result<Void> ship(@PathVariable Long id) {
        salesOrderService.shipOrder(id);
        return Result.success();
    }

    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        salesOrderService.completeOrder(id);
        return Result.success();
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        salesOrderService.cancelOrder(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<SalesOrderVO> getById(@PathVariable Long id) {
        return Result.success(salesOrderService.getById(id));
    }

    @GetMapping("/no/{orderNo}")
    public Result<SalesOrderVO> getByOrderNo(@PathVariable String orderNo) {
        return Result.success(salesOrderService.getByOrderNo(orderNo));
    }

    @GetMapping("/page")
    public Result<Page<SalesOrderVO>> page(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return Result.success(salesOrderService.page(current, size, keyword, status));
    }
}
