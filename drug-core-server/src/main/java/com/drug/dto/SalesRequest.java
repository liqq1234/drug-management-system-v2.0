package com.drug.dto;

import lombok.Data;
import java.util.List;

@Data
public class SalesRequest {
    private String customerInfo;
    private Integer locationId; // 销售发生的库位（通常为药房）
    private List<SaleItemDTO> items;

    @Data
    public static class SaleItemDTO {
        private Integer drugId;
        private Integer num;
    }
}
