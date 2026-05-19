package com.book.secondhand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.Result;
import com.book.secondhand.entity.BookInfo;
import com.book.secondhand.service.BookInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/book")
@RequiredArgsConstructor
public class BookInfoController {

    private final BookInfoService bookInfoService;

    @PostMapping
    public Result<Void> add(@RequestBody BookInfo bookInfo) {
        bookInfoService.add(bookInfo);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody BookInfo bookInfo) {
        bookInfo.setId(id);
        bookInfoService.update(bookInfo);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bookInfoService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<BookInfo> getById(@PathVariable Long id) {
        return Result.success(bookInfoService.getById(id));
    }

    @GetMapping("/isbn/{isbn}")
    public Result<BookInfo> getByIsbn(@PathVariable String isbn) {
        return Result.success(bookInfoService.getByIsbn(isbn));
    }

    @GetMapping("/page")
    public Result<Page<BookInfo>> page(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(bookInfoService.page(current, size, keyword));
    }
}
