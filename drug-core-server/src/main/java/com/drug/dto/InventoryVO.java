package com.drug.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class InventoryVO {
    private Integer id;
    private String drugName;
    private String drugCode;
    private String batchNo;
    private Integer stockNum;
    private String locationName;
    private Integer locationId;
    private Integer batchId;
    private Integer drugId;
    private String expiryDate;
    private BigDecimal purchasePrice;
    private BigDecimal retailPrice;
    private String updateTime;
}
