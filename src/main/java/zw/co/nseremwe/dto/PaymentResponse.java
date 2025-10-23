package zw.co.nseremwe.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PaymentResponse {

    @JsonProperty("ecocashReference")
    private String ecocashReference;

    @JsonProperty("status")
    private String status;

    @JsonProperty("transactionDateTime")
    private String transactionDateTime;

    // Getters and Setters
    public String getEcocashReference() {
        return ecocashReference;
    }

    public void setEcocashReference(String ecocashReference) {
        this.ecocashReference = ecocashReference;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTransactionDateTime() {
        return transactionDateTime;
    }

    public void setTransactionDateTime(String transactionDateTime) {
        this.transactionDateTime = transactionDateTime;
    }
}