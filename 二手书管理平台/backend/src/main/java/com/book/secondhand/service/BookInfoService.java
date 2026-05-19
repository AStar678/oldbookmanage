package com.book.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.BusinessException;
import com.book.secondhand.entity.BookInfo;
import com.book.secondhand.mapper.BookInfoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class BookInfoService {

    private final BookInfoMapper bookInfoMapper;

    public void add(BookInfo bookInfo) {
        bookInfoMapper.insert(bookInfo);
    }

    public void update(BookInfo bookInfo) {
        BookInfo exist = bookInfoMapper.selectById(bookInfo.getId());
        if (exist == null) {
            throw new BusinessException("书籍信息不存在");
        }
        bookInfoMapper.updateById(bookInfo);
    }

    public void delete(Long id) {
        bookInfoMapper.deleteById(id);
    }

    public BookInfo getById(Long id) {
        return bookInfoMapper.selectById(id);
    }

    public BookInfo getByIsbn(String isbn) {
        LambdaQueryWrapper<BookInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookInfo::getIsbn, isbn);
        return bookInfoMapper.selectOne(wrapper);
    }

    public Page<BookInfo> page(int current, int size, String keyword) {
        Page<BookInfo> page = new Page<>(current, size);
        LambdaQueryWrapper<BookInfo> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(BookInfo::getTitle, keyword).or()
                   .like(BookInfo::getIsbn, keyword).or()
                   .like(BookInfo::getAuthor, keyword);
        }
        wrapper.orderByDesc(BookInfo::getCreateTime);
        return bookInfoMapper.selectPage(page, wrapper);
    }
}
