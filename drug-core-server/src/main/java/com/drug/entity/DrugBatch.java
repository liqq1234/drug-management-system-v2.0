package com.drug.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("drug_batch")
public class DrugBatch {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer drugId;
    
    private String batchNo;
    
    private LocalDate expiryDate;
    
    private BigDecimal purchasePrice;
    
    private BigDecimal retailPrice;
    
    private Integer supplierId;
    
    private LocalDateTime createTime;
}
