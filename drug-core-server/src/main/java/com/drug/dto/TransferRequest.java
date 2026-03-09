package com.drug.dto;

import lombok.Data;
import java.util.List;

@Data
public class TransferRequest {
    private Integer fromLocationId;
    private Integer toLocationId;
    private List<TransferItemDTO> items;

    @Data
    public static class TransferItemDTO {
        private Integer batchId;
        private Integer num;
    }
}
