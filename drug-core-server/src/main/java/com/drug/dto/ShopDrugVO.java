package com.drug.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ShopDrugVO {
    private Integer id;
    private String name;
    private String code;
    private String typeName;
    private Integer typeId;
    private String unit;
    private String specification;
    private String description;
    private BigDecimal price;
    private Integer totalStock;
}
