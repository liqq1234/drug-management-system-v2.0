package com.drug.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;

@Data
@TableName("sales_item")
public class SalesItem {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer orderId;
    
    private Integer batchId;
    
    private Integer num;
    
    private BigDecimal unitPrice;
    
    private BigDecimal costPrice;
}
