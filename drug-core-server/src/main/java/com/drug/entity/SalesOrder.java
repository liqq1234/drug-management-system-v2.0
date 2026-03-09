package com.drug.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sales_order")
public class SalesOrder {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private String orderNo;
    
    private BigDecimal totalAmount;
    
    private BigDecimal profitAmount;
    
    private String customerInfo;
    
    private String status; // DRAFT, PAID, CANCELLED
    
    private Integer operatorId;
    
    private LocalDateTime createTime;
}
