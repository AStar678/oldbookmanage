package com.book.secondhand.controller;

import com.book.secondhand.common.Result;
import com.book.secondhand.entity.WarehouseShelf;
import com.book.secondhand.service.WarehouseShelfService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/shelf")
@RequiredArgsConstructor
public class WarehouseShelfController {

    private final WarehouseShelfService warehouseShelfService;

    @GetMapping("/list")
    public Result<List<WarehouseShelf>> listAll() {
        return Result.success(warehouseShelfService.listAll());
    }
}
