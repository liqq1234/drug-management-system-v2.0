package com.drug.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("transfer_order")
public class TransferOrder {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private String orderNo;
    
    private Integer fromLocationId;
    
    private Integer toLocationId;
    
    private String status; // PENDING, COMPLETED, REJECTED
    
    private Integer operatorId;
    
    private Integer receiverId;
    
    private LocalDateTime createTime;
    
    private LocalDateTime receiveTime;
}
