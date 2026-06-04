package com.book.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.Result;
import com.book.secondhand.dto.OrderRequest;
import com.book.secondhand.entity.ExchangeRecord;
import com.book.secondhand.entity.SalesOrder;
import com.book.secondhand.service.ExchangeService;
import com.book.secondhand.service.InventoryService;
import com.book.secondhand.service.SalesOrderService;
import com.book.secondhand.vo.InventoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shop")
@RequiredArgsConstructor
public class ShopController {

    private final InventoryService inventoryService;
    private final SalesOrderService salesOrderService;
    private final ExchangeService exchangeService;

    @GetMapping("/books")
    public Result<Page<InventoryVO>> listBooks(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long courseId) {
        if (courseId != null) {
            return Result.success(inventoryService.pageByCourse(current, size, keyword, courseId));
        }
        return Result.success(inventoryService.page(current, size, keyword, 1, null));
    }

    @GetMapping("/book/{id}")
    public Result<InventoryVO> getBook(@PathVariable Long id) {
        InventoryVO vo = inventoryService.getById(id);
        if (vo == null || vo.getStatus() != 1) {
            return Result.error("商品不存在或已下架");
        }
        return Result.success(vo);
    }

    @PostMapping("/order")
    public Result<SalesOrder> createOrder(@RequestBody OrderRequest request) {
        return Result.success(salesOrderService.createOrder(request));
    }

    @GetMapping("/orders")
    public Result<List<SalesOrder>> queryOrders(@RequestParam String phone) {
        return Result.success(salesOrderService.queryByPhone(phone));
    }

    // 买家提交退换货申请
    @PostMapping("/return")
    public Result<ExchangeRecord> submitReturn(@RequestBody Map<String, Object> body) {
        String phone = (String) body.get("phone");
        String transactionCode = (String) body.get("transactionCode");
        String reason = (String) body.get("reason");
        return Result.success(exchangeService.submitReturn(phone, transactionCode, reason));
    }

    // 买家查询退换货记录
    @GetMapping("/returns")
    public Result<List<ExchangeRecord>> queryReturns(@RequestParam String phone) {
        return Result.success(exchangeService.queryByPhone(phone));
    }
}
