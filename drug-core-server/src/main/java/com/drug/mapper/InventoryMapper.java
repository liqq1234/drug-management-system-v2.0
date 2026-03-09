package com.drug.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drug.entity.Inventory;
import com.drug.dto.InventoryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    /**
     * 原子增加/减少库存
     */
    @Update("UPDATE inventory SET stock_num = stock_num + #{num} " +
            "WHERE location_id = #{locationId} AND batch_id = #{batchId} " +
            "AND (stock_num + #{num} >= 0)")
    int updateStock(@Param("locationId") Integer locationId, 
                    @Param("batchId") Integer batchId, 
                    @Param("num") Integer num);

    /**
     * 聚合查询库存明细（关联药品名称、批次信息、库位名称）
     */
    @Select("<script>" +
            "SELECT i.id, d.name AS drug_name, d.code AS drug_code, " +
            "b.batch_no, i.stock_num, l.name AS location_name, " +
            "i.location_id, i.batch_id, b.drug_id, " +
            "b.expiry_date, b.purchase_price, b.retail_price, i.update_time " +
            "FROM inventory i " +
            "JOIN drug_batch b ON i.batch_id = b.id " +
            "JOIN drug d ON b.drug_id = d.id " +
            "JOIN location l ON i.location_id = l.id " +
            "WHERE i.stock_num > 0 " +
            "<if test='locationId != null'> AND i.location_id = #{locationId} </if>" +
            "ORDER BY b.expiry_date ASC" +
            "</script>")
    List<InventoryVO> listInventoryDetail(@Param("locationId") Integer locationId);

    /**
     * 查询指定库位下某药品的可用批次库存（收银台用）
     */
    @Select("SELECT i.id, d.name AS drug_name, d.code AS drug_code, " +
            "b.batch_no, i.stock_num, l.name AS location_name, " +
            "i.location_id, i.batch_id, b.drug_id, " +
            "b.expiry_date, b.purchase_price, b.retail_price, i.update_time " +
            "FROM inventory i " +
            "JOIN drug_batch b ON i.batch_id = b.id " +
            "JOIN drug d ON b.drug_id = d.id " +
            "JOIN location l ON i.location_id = l.id " +
            "WHERE i.stock_num > 0 AND i.location_id = #{locationId} " +
            "AND d.name LIKE CONCAT('%', #{keyword}, '%') " +
            "ORDER BY b.expiry_date ASC")
    List<InventoryVO> searchByDrugName(@Param("locationId") Integer locationId, @Param("keyword") String keyword);
}
