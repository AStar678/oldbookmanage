package com.book.secondhand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.secondhand.common.BusinessException;
import com.book.secondhand.dto.InboundRequest;
import com.book.secondhand.entity.*;
import com.book.secondhand.mapper.*;
import com.book.secondhand.vo.InventoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryMapper inventoryMapper;
    private final BookInfoMapper bookInfoMapper;
    private final WarehouseShelfMapper warehouseShelfMapper;
    private final CourseBookMapper courseBookMapper;

    // ==================== 入库 ====================

    @Transactional
    public Inventory inbound(InboundRequest request, Long userId) {
        if (request.getBookInfoId() == null) {
            throw new BusinessException("书籍信息不能为空");
        }
        if (!StringUtils.hasText(request.getWarehouseCode()) || !StringUtils.hasText(request.getShelfCode())) {
            throw new BusinessException("仓库和货架不能为空");
        }

        // 生成库存编号: warehouseCode-shelfCode-序号
        String prefix = request.getWarehouseCode() + "-" + request.getShelfCode() + "-";
        List<Inventory> existing = inventoryMapper.selectList(
                new LambdaQueryWrapper<Inventory>()
                        .likeRight(Inventory::getCode, prefix)
                        .orderByDesc(Inventory::getCode)
                        .last("LIMIT 1"));
        int seq = 1;
        if (!existing.isEmpty()) {
            String lastCode = existing.get(0).getCode();
            String numPart = lastCode.substring(lastCode.lastIndexOf("-") + 1);
            try {
                seq = Integer.parseInt(numPart) + 1;
            } catch (NumberFormatException ignored) {}
        }
        String code = prefix + String.format("%04d", seq);

        Inventory inventory = new Inventory();
        inventory.setCode(code);
        inventory.setBookInfoId(request.getBookInfoId());
        inventory.setAgentId(request.getAgentId());
        inventory.setQuality(request.getQuality() != null ? request.getQuality() : 2);
        inventory.setStatus(1);
        inventory.setCost(request.getCost() != null ? request.getCost() : BigDecimal.ZERO);
        inventory.setWarehouseCode(request.getWarehouseCode());
        inventory.setShelfCode(request.getShelfCode());
        inventory.setLocation(request.getLocation());
        inventory.setCreatorId(userId);
        inventory.setRemark(request.getRemark());
        inventory.setInboundTime(LocalDateTime.now());
        inventoryMapper.insert(inventory);

        return inventory;
    }

    // ==================== 状态/价格更新 ====================

    public void updateStatus(Long id, Integer status) {
        Inventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) {
            throw new BusinessException("库存记录不存在");
        }
        inventory.setStatus(status);
        inventoryMapper.updateById(inventory);
    }

    public void updateSalePrice(Long id, BigDecimal salePrice) {
        Inventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) {
            throw new BusinessException("库存记录不存在");
        }
        inventory.setSalePrice(salePrice);
        inventoryMapper.updateById(inventory);
    }

    // ==================== 查询 ====================

    /**
     * 管理端分页查询（支持关键词搜索书名+库存码，可按状态/品相筛选）
     */
    public Page<InventoryVO> page(int current, int size, String keyword, Integer status, Integer quality) {
        Page<Inventory> page = new Page<>(current, size);
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            List<BookInfo> matchedBooks = bookInfoMapper.selectList(
                    new LambdaQueryWrapper<BookInfo>().like(BookInfo::getTitle, keyword));
            List<Long> matchedBookIds = matchedBooks.stream().map(BookInfo::getId).toList();

            wrapper.and(w -> {
                w.like(Inventory::getCode, keyword);
                if (!matchedBookIds.isEmpty()) {
                    w.or().in(Inventory::getBookInfoId, matchedBookIds);
                }
            });
        }
        if (status != null) {
            wrapper.eq(Inventory::getStatus, status);
        }
        if (quality != null) {
            wrapper.eq(Inventory::getQuality, quality);
        }
        wrapper.orderByDesc(Inventory::getCreateTime);

        Page<Inventory> result = inventoryMapper.selectPage(page, wrapper);
        return convertToVOPage(result);
    }

    /**
     * 买家端按课程筛选库存（支持关键词搜索）
     */
    public Page<InventoryVO> pageByCourse(int current, int size, String keyword, Long courseId) {
        List<CourseBook> links = courseBookMapper.selectList(
                new LambdaQueryWrapper<CourseBook>().eq(CourseBook::getCourseId, courseId));
        List<Long> courseBookIds = links.stream().map(CourseBook::getBookInfoId).distinct().toList();

        if (courseBookIds.isEmpty()) {
            Page<InventoryVO> emptyPage = new Page<>();
            emptyPage.setCurrent(current);
            emptyPage.setSize(size);
            emptyPage.setTotal(0);
            emptyPage.setRecords(List.of());
            return emptyPage;
        }

        Page<Inventory> page = new Page<>(current, size);
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getStatus, 1);
        wrapper.in(Inventory::getBookInfoId, courseBookIds);

        if (StringUtils.hasText(keyword)) {
            List<BookInfo> matchedBooks = bookInfoMapper.selectList(
                    new LambdaQueryWrapper<BookInfo>()
                            .like(BookInfo::getTitle, keyword)
                            .in(BookInfo::getId, courseBookIds));
            List<Long> matchedBookIds = matchedBooks.stream().map(BookInfo::getId).toList();

            wrapper.and(w -> {
                w.like(Inventory::getCode, keyword);
                if (!matchedBookIds.isEmpty()) {
                    w.or().in(Inventory::getBookInfoId, matchedBookIds);
                }
            });
        }
        wrapper.orderByDesc(Inventory::getCreateTime);

        Page<Inventory> result = inventoryMapper.selectPage(page, wrapper);
        return convertToVOPage(result);
    }

    public InventoryVO getById(Long id) {
        Inventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) return null;
        return convertToVO(inventory);
    }

    public InventoryVO getByCode(String code) {
        Inventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getCode, code));
        if (inventory == null) return null;
        return convertToVO(inventory);
    }

    public List<InventoryVO> listAvailable(Long bookInfoId) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getStatus, 1);
        if (bookInfoId != null) {
            wrapper.eq(Inventory::getBookInfoId, bookInfoId);
        }
        wrapper.orderByAsc(Inventory::getQuality);
        List<Inventory> list = inventoryMapper.selectList(wrapper);
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    // ==================== VO转换 ====================

    private Page<InventoryVO> convertToVOPage(Page<Inventory> result) {
        List<InventoryVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        Page<InventoryVO> voPage = new Page<>();
        voPage.setCurrent(result.getCurrent());
        voPage.setSize(result.getSize());
        voPage.setTotal(result.getTotal());
        voPage.setPages(result.getPages());
        voPage.setRecords(records);
        return voPage;
    }

    private InventoryVO convertToVO(Inventory inventory) {
        InventoryVO vo = new InventoryVO();
        vo.setId(inventory.getId());
        vo.setCode(inventory.getCode());
        vo.setBookInfoId(inventory.getBookInfoId());
        vo.setAgentId(inventory.getAgentId());
        vo.setQuality(inventory.getQuality());
        vo.setQualityLabel(getQualityLabel(inventory.getQuality()));
        vo.setStatus(inventory.getStatus());
        vo.setStatusLabel(getStatusLabel(inventory.getStatus()));
        vo.setCost(inventory.getCost());
        vo.setSalePrice(inventory.getSalePrice());
        vo.setWarehouseCode(inventory.getWarehouseCode());
        vo.setShelfCode(inventory.getShelfCode());
        vo.setLocation(inventory.getLocation());
        vo.setCreatorId(inventory.getCreatorId());
        vo.setRemark(inventory.getRemark());
        vo.setInboundTime(inventory.getInboundTime());
        vo.setCreateTime(inventory.getCreateTime());

        // 查书名/ISBN/作者
        if (inventory.getBookInfoId() != null) {
            BookInfo book = bookInfoMapper.selectById(inventory.getBookInfoId());
            if (book != null) {
                vo.setBookTitle(book.getTitle());
                vo.setIsbn(book.getIsbn());
                vo.setAuthor(book.getAuthor());
            }
        }

        // 查仓库/货架名称
        if (StringUtils.hasText(inventory.getWarehouseCode()) && StringUtils.hasText(inventory.getShelfCode())) {
            List<WarehouseShelf> shelves = warehouseShelfMapper.selectList(
                    new LambdaQueryWrapper<WarehouseShelf>()
                            .eq(WarehouseShelf::getWarehouseCode, inventory.getWarehouseCode())
                            .eq(WarehouseShelf::getShelfCode, inventory.getShelfCode()));
            if (!shelves.isEmpty()) {
                WarehouseShelf ws = shelves.get(0);
                vo.setWarehouseName(ws.getWarehouseName());
                vo.setShelfName(ws.getShelfName());
            }
        }

        return vo;
    }

    private String getStatusLabel(Integer status) {
        return switch (status) {
            case 0 -> "待上架";
            case 1 -> "已上架";
            case 2 -> "已售出";
            case 3 -> "下架";
            default -> "未知";
        };
    }

    private String getQualityLabel(Integer quality) {
        return switch (quality) {
            case 1 -> "优";
            case 2 -> "良";
            case 3 -> "一般";
            default -> "未知";
        };
    }
}
