package com.book.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.Result;
import com.book.secondhand.entity.RecycleRequest;
import com.book.secondhand.service.RecycleService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/recycle")
@RequiredArgsConstructor
public class RecycleController {

    private final RecycleService recycleService;

    // 管理员：分页查询所有回收申请
    @GetMapping("/page")
    public Result<Page<RecycleRequest>> page(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(recycleService.pageAll(current, size, status, keyword));
    }

    // 管理员：审核申请
    @PutMapping("/{id}/review")
    public Result<Void> review(@PathVariable Long id, @RequestBody Map<String, Object> body,
                                HttpServletRequest request) {
        Long reviewerId = (Long) request.getAttribute("userId");
        Integer status = (Integer) body.get("status");
        BigDecimal offerPrice = body.get("offerPrice") != null ?
                new BigDecimal(body.get("offerPrice").toString()) : null;
        String comment = (String) body.get("comment");
        recycleService.reviewRequest(id, status, offerPrice, comment, reviewerId);
        return Result.success();
    }

    // 管理员：标记付款
    @PutMapping("/{id}/pay")
    public Result<Void> markPaid(@PathVariable Long id) {
        recycleService.markPaid(id);
        return Result.success();
    }

    // 管理员：批准移交仓库（status 4→6）
    @PutMapping("/{id}/approve-warehouse")
    public Result<Void> approveWarehouse(@PathVariable Long id) {
        recycleService.approveWarehouse(id);
        return Result.success();
    }
}
