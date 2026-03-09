package com.drug.dto;

import lombok.Data;
import java.util.List;

@Data
public class CustomerOrderRequest {
    private String address;
    private String phone;
    private String remark;
    private List<OrderItemDTO> items;

    @Data
    public static class OrderItemDTO {
        private Integer drugId;
        private Integer num;
    }
}
