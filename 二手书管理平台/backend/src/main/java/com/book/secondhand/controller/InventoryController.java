package com.book.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.Result;
import com.book.secondhand.dto.InboundRequest;
import com.book.secondhand.entity.Inventory;
import com.book.secondhand.service.InventoryService;
import com.book.secondhand.vo.InventoryVO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/inbound")
    public Result<Inventory> inbound(@RequestBody InboundRequest request, HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        return Result.success(inventoryService.inbound(request, userId));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        inventoryService.updateStatus(id, status);
        return Result.success();
    }

    @PutMapping("/{id}/price")
    public Result<Void> updateSalePrice(@PathVariable Long id, @RequestParam BigDecimal salePrice) {
        inventoryService.updateSalePrice(id, salePrice);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<InventoryVO> getById(@PathVariable Long id) {
        return Result.success(inventoryService.getById(id));
    }

    @GetMapping("/code/{code}")
    public Result<InventoryVO> getByCode(@PathVariable String code) {
        return Result.success(inventoryService.getByCode(code));
    }

    @GetMapping("/page")
    public Result<Page<InventoryVO>> page(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer quality) {
        return Result.success(inventoryService.page(current, size, keyword, status, quality));
    }

    @GetMapping("/available")
    public Result<List<InventoryVO>> listAvailable(@RequestParam(required = false) Long bookInfoId) {
        return Result.success(inventoryService.listAvailable(bookInfoId));
    }
}
