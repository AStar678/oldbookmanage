package com.book.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.Result;
import com.book.secondhand.entity.RecycleRequest;
import com.book.secondhand.service.RecycleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/seller")
@RequiredArgsConstructor
public class SellerController {

    private final RecycleService recycleService;

    // 卖家提交回收申请
    @PostMapping("/request")
    public Result<RecycleRequest> submitRequest(@RequestBody RecycleRequest request) {
        return Result.success(recycleService.submitRequest(request));
    }

    // 卖家查看自己的申请列表
    @GetMapping("/requests")
    public Result<Page<RecycleRequest>> myRequests(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam String phone,
            @RequestParam(required = false) Integer status) {
        return Result.success(recycleService.pageByPhone(current, size, phone, status));
    }

    // 卖家确认出售
    @PutMapping("/request/{id}/confirm")
    public Result<Void> confirmRequest(@PathVariable Long id) {
        recycleService.confirmRequest(id);
        return Result.success();
    }
}
