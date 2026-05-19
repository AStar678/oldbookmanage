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
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryMapper inventoryMapper;
    private final BookInfoMapper bookInfoMapper;
    private final AgentMapper agentMapper;
    private final UserMapper userMapper;
    private final WarehouseShelfMapper warehouseShelfMapper;

    @Transactional
    public Inventory inbound(InboundRequest request, Long creatorId) {
        BookInfo bookInfo = bookInfoMapper.selectById(request.getBookInfoId());
        if (bookInfo == null) {
            throw new BusinessException("书籍信息不存在");
        }

        WarehouseShelf shelf = warehouseShelfMapper.selectOne(
                new LambdaQueryWrapper<WarehouseShelf>()
                        .eq(WarehouseShelf::getWarehouseCode, request.getWarehouseCode())
                        .eq(WarehouseShelf::getShelfCode, request.getShelfCode())
        );
        if (shelf == null) {
            throw new BusinessException("货架不存在");
        }

        Integer count = inventoryMapper.countByShelf(request.getWarehouseCode(), request.getShelfCode());
        String code = String.format("%s-%s-%04d", request.getWarehouseCode(), request.getShelfCode(), count + 1);

        Inventory inventory = new Inventory();
        inventory.setCode(code);
        inventory.setBookInfoId(request.getBookInfoId());
        inventory.setAgentId(request.getAgentId());
        inventory.setQuality(request.getQuality());
        inventory.setCost(request.getCost());
        inventory.setStatus(0);
        inventory.setWarehouseCode(request.getWarehouseCode());
        inventory.setShelfCode(request.getShelfCode());
        inventory.setLocation(request.getLocation());
        inventory.setCreatorId(creatorId);
        inventory.setRemark(request.getRemark());

        inventoryMapper.insert(inventory);
        return inventory;
    }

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

    public InventoryVO getById(Long id) {
        Inventory inventory = inventoryMapper.selectById(id);
        if (inventory == null) return null;
        return convertToVO(inventory);
    }

    public InventoryVO getByCode(String code) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getCode, code);
        Inventory inventory = inventoryMapper.selectOne(wrapper);
        if (inventory == null) return null;
        return convertToVO(inventory);
    }

    public Page<InventoryVO> page(int current, int size, String keyword, Integer status, Integer quality) {
        Page<Inventory> page = new Page<>(current, size);
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Inventory::getCode, keyword));
        }
        if (status != null) {
            wrapper.eq(Inventory::getStatus, status);
        }
        if (quality != null) {
            wrapper.eq(Inventory::getQuality, quality);
        }
        wrapper.orderByDesc(Inventory::getCreateTime);

        Page<Inventory> result = inventoryMapper.selectPage(page, wrapper);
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

    public List<InventoryVO> listAvailable(Long bookInfoId) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Inventory::getStatus, 1);
        if (bookInfoId != null) {
            wrapper.eq(Inventory::getBookInfoId, bookInfoId);
        }
        wrapper.orderByAsc(Inventory::getCode);
        return inventoryMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private InventoryVO convertToVO(Inventory inventory) {
        InventoryVO vo = new InventoryVO();
        vo.setId(inventory.getId());
        vo.setCode(inventory.getCode());
        vo.setBookInfoId(inventory.getBookInfoId());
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

        BookInfo bookInfo = bookInfoMapper.selectById(inventory.getBookInfoId());
        if (bookInfo != null) {
            vo.setBookTitle(bookInfo.getTitle());
            vo.setIsbn(bookInfo.getIsbn());
            vo.setAuthor(bookInfo.getAuthor());
        }

        if (inventory.getAgentId() != null) {
            Agent agent = agentMapper.selectById(inventory.getAgentId());
            if (agent != null) {
                vo.setAgentId(agent.getId());
                vo.setAgentName(agent.getName());
            }
        }

        if (inventory.getCreatorId() != null) {
            User user = userMapper.selectById(inventory.getCreatorId());
            if (user != null) {
                vo.setCreatorName(user.getRealName());
            }
        }

        if (inventory.getWarehouseCode() != null && inventory.getShelfCode() != null) {
            WarehouseShelf shelf = warehouseShelfMapper.selectOne(
                    new LambdaQueryWrapper<WarehouseShelf>()
                            .eq(WarehouseShelf::getWarehouseCode, inventory.getWarehouseCode())
                            .eq(WarehouseShelf::getShelfCode, inventory.getShelfCode())
            );
            if (shelf != null) {
                vo.setWarehouseName(shelf.getWarehouseName());
                vo.setShelfName(shelf.getShelfName());
            }
        }

        return vo;
    }

    private String getQualityLabel(Integer quality) {
        return switch (quality) {
            case 1 -> "优";
            case 2 -> "良";
            case 3 -> "一般";
            default -> "未知";
        };
    }

    private String getStatusLabel(Integer status) {
        return switch (status) {
            case 0 -> "在库";
            case 1 -> "已上架";
            case 2 -> "已售出";
            case 3 -> "已退货";
            default -> "未知";
        };
    }
}
