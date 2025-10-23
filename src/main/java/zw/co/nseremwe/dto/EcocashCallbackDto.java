package zw.co.nseremwe.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EcocashCallbackDto {
    @JsonProperty("clientReference")
    private String clientReference;

    @JsonProperty("transactionOperationStatus")
    private String transactionOperationStatus;

    @JsonProperty("ecocashReference")
    private String ecocashReference;
}
