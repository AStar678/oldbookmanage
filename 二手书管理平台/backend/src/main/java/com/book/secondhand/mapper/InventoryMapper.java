package com.book.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.secondhand.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    @Select("SELECT COUNT(*) FROM inventory WHERE warehouse_code = #{warehouseCode} AND shelf_code = #{shelfCode}")
    Integer countByShelf(@Param("warehouseCode") String warehouseCode, @Param("shelfCode") String shelfCode);
}
