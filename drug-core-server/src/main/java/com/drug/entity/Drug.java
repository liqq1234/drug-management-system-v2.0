package com.drug.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("drug")
public class Drug {
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    private String name;
    
    private String code;
    
    private Integer typeId;
    
    private String unit;
    
    private String specification;
    
    private String description;
    
    private Integer status; // 1正常, 0禁用
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}
