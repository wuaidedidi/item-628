package com.warehouse.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.warehouse.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {
    
    @Select("SELECT i.*, w.name as warehouse_name, p.name as product_name, " +
            "p.code as product_code, p.unit as product_unit, p.warning_stock " +
            "FROM inventory i " +
            "LEFT JOIN warehouse w ON i.warehouse_id = w.id " +
            "LEFT JOIN product p ON i.product_id = p.id " +
            "WHERE i.warehouse_id = #{warehouseId}")
    List<Inventory> selectByWarehouseId(@Param("warehouseId") Long warehouseId);
    
    @Select("SELECT i.*, w.name as warehouse_name, p.name as product_name, " +
            "p.code as product_code, p.unit as product_unit, p.warning_stock " +
            "FROM inventory i " +
            "LEFT JOIN warehouse w ON i.warehouse_id = w.id " +
            "LEFT JOIN product p ON i.product_id = p.id " +
            "WHERE i.quantity < p.warning_stock")
    List<Inventory> selectLowStock();
}
