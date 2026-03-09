package com.drug.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("transfer_item")
public class TransferItem {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private Integer orderId;
    
    private Integer batchId;
    
    private Integer num;
}
