package zw.co.nseremwe.dto;

import lombok.Data;

@Data
public class CreatePaymentDto {
    private String customerMsisdn;
    private Double amount;
    private String currency;
    private String reason;
}