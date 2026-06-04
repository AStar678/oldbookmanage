package com.book.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.BusinessException;
import com.book.secondhand.entity.*;
import com.book.secondhand.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RecycleService {

    private final RecycleRequestMapper recycleRequestMapper;
    private final InventoryMapper inventoryMapper;
    private final BookInfoMapper bookInfoMapper;
    private final WarehouseShelfMapper warehouseShelfMapper;

    // 卖家提交回收申请
    public RecycleRequest submitRequest(RecycleRequest request) {
        request.setStatus(0); // 待审核
        recycleRequestMapper.insert(request);
        return request;
    }

    // 卖家查看自己的申请（按手机号）
    public Page<RecycleRequest> pageByPhone(int current, int size, String phone, Integer status) {
        Page<RecycleRequest> page = new Page<>(current, size);
        LambdaQueryWrapper<RecycleRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecycleRequest::getSellerPhone, phone);
        if (status != null) {
            wrapper.eq(RecycleRequest::getStatus, status);
        }
        wrapper.orderByDesc(RecycleRequest::getCreateTime);
        return recycleRequestMapper.selectPage(page, wrapper);
    }

    // 管理员分页查询所有申请
    public Page<RecycleRequest> pageAll(int current, int size, Integer status, String keyword) {
        Page<RecycleRequest> page = new Page<>(current, size);
        LambdaQueryWrapper<RecycleRequest> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(RecycleRequest::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(RecycleRequest::getBookTitle, keyword)
                    .or().like(RecycleRequest::getSellerName, keyword)
                    .or().like(RecycleRequest::getSellerPhone, keyword));
        }
        wrapper.orderByDesc(RecycleRequest::getCreateTime);
        return recycleRequestMapper.selectPage(page, wrapper);
    }

    // 管理员审核申请
    @Transactional
    public void reviewRequest(Long id, Integer status, BigDecimal offerPrice, String comment, Long reviewerId) {
        RecycleRequest request = recycleRequestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException("回收申请不存在");
        }
        if (request.getStatus() != 0) {
            throw new BusinessException("该申请已处理");
        }
        request.setStatus(status); // 1-通过 2-驳回
        request.setOfferPrice(offerPrice);
        request.setReviewComment(comment);
        request.setReviewerId(reviewerId);
        request.setReviewTime(LocalDateTime.now());
        recycleRequestMapper.updateById(request);
    }

    // 卖家确认出售
    public void confirmRequest(Long id) {
        RecycleRequest request = recycleRequestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException("回收申请不存在");
        }
        if (request.getStatus() != 1) {
            throw new BusinessException("当前状态不允许确认");
        }
        request.setStatus(3); // 已确认
        request.setConfirmTime(LocalDateTime.now());
        recycleRequestMapper.updateById(request);
    }

    // 管理员记录付款
    public void markPaid(Long id) {
        RecycleRequest request = recycleRequestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException("回收申请不存在");
        }
        if (request.getStatus() != 3) {
            throw new BusinessException("当前状态不允许标记付款");
        }
        request.setStatus(4);
        request.setPaymentStatus(1);
        request.setPaymentTime(LocalDateTime.now());
        recycleRequestMapper.updateById(request);
    }

    // 管理员批准移交仓库（status 4→6，仓库端才能看到）
    public void approveWarehouse(Long id) {
        RecycleRequest request = recycleRequestMapper.selectById(id);
        if (request == null) {
            throw new BusinessException("回收申请不存在");
        }
        if (request.getStatus() != 4) {
            throw new BusinessException("当前状态不允许移交仓库（需已付款状态）");
        }
        request.setStatus(6); // 待仓库入库
        recycleRequestMapper.updateById(request);
    }

    // 仓库管理员：从回收申请直接质检入库
    @Transactional
    public Inventory inboundFromRecycle(Long requestId, Integer quality, BigDecimal cost,
                                         String warehouseCode, String shelfCode,
                                         String location, String remark, Long creatorId) {
        RecycleRequest request = recycleRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("回收申请不存在");
        }
        if (request.getStatus() != 3 && request.getStatus() != 4) {
            throw new BusinessException("当前状态不允许入库（需先确认或付款）");
        }

        // 查找或创建 book_info
        BookInfo bookInfo = null;
        if (StringUtils.hasText(request.getIsbn())) {
            bookInfo = bookInfoMapper.selectOne(
                    new LambdaQueryWrapper<BookInfo>().eq(BookInfo::getIsbn, request.getIsbn())
            );
        }
        if (bookInfo == null) {
            bookInfo = new BookInfo();
            bookInfo.setIsbn(request.getIsbn());
            bookInfo.setTitle(request.getBookTitle());
            bookInfo.setAuthor(request.getAuthor());
            bookInfo.setPublisher(request.getPublisher());
            bookInfo.setCategory(request.getCategory());
            bookInfo.setPurchasePrice(cost);
            bookInfo.setSalePrice(BigDecimal.ZERO);
            bookInfoMapper.insert(bookInfo);
        }

        // 生成识别码
        Integer count = inventoryMapper.countByShelf(warehouseCode, shelfCode);
        String code = String.format("%s-%s-%04d", warehouseCode, shelfCode, count + 1);

        Inventory inventory = new Inventory();
        inventory.setCode(code);
        inventory.setBookInfoId(bookInfo.getId());
        inventory.setRecycleRequestId(requestId);
        inventory.setQuality(quality);
        inventory.setCost(cost);
        inventory.setStatus(0); // 在库
        inventory.setWarehouseCode(warehouseCode);
        inventory.setShelfCode(shelfCode);
        inventory.setLocation(location);
        inventory.setCreatorId(creatorId);
        inventory.setRemark(remark);
        inventoryMapper.insert(inventory);

        // 更新回收申请状态为已入库
        request.setStatus(5);
        recycleRequestMapper.updateById(request);

        return inventory;
    }
}
