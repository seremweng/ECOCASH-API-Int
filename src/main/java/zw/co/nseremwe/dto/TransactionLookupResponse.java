package zw.co.nseremwe.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionLookupResponse {
    private String status;
    private String ecocashReference;
    private String transactionDateTime;
}
