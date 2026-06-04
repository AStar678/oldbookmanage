package com.book.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.Result;
import com.book.secondhand.dto.ExchangeRequest;
import com.book.secondhand.entity.ExchangeRecord;
import com.book.secondhand.service.ExchangeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exchange")
@RequiredArgsConstructor
public class ExchangeController {

    private final ExchangeService exchangeService;

    @PostMapping
    public Result<Void> exchange(@RequestBody ExchangeRequest request) {
        exchangeService.exchange(request);
        return Result.success();
    }

    // 管理员审批退换货申请（status 0→3，移交仓库）
    @PutMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        exchangeService.approve(id);
        return Result.success();
    }

    @GetMapping("/page")
    public Result<Page<ExchangeRecord>> page(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(exchangeService.page(current, size));
    }
}
