package zw.co.nseremwe.model;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerMsisdn;
    private Double amount;
    private String currency;
    private String reason;
    private String sourceReference;
    private String ecocashReference;
    private String status;

    private LocalDateTime transactionDateTime;
}