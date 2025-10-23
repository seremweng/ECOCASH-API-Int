package zw.co.nseremwe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionLookupDto {
    private String sourceReference;
    private String sourceMobileNumber;
}
