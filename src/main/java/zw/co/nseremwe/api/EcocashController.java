package zw.co.nseremwe.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zw.co.nseremwe.dto.CreatePaymentDto;
import zw.co.nseremwe.dto.EcocashCallbackDto;
import zw.co.nseremwe.dto.TransactionLookupDto;
import zw.co.nseremwe.dto.TransactionLookupResponse;
import zw.co.nseremwe.model.Transaction;
import zw.co.nseremwe.service.EcocashService;

import java.util.Map;

@RestController
@RequestMapping("/ecocash")
@RequiredArgsConstructor
@Tag(name = "Ecocash", description = "Endpoints for Ecocash payments and transaction lookup")
public class EcocashController {

    private final EcocashService ecocashService;

    @PostMapping("/payment")
    @Operation(
            summary = "Create Ecocash payment",
            description = "Creates a C2B payment in Ecocash sandbox and saves transaction in Postgres",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Payment created", content = @Content),
                    @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content)
            }
    )
    public Transaction createPayment(@RequestBody CreatePaymentDto dto) {
        return ecocashService.createPayment(dto);
    }
    @PostMapping("/callback")
    public Map<String, Boolean> handleCallback(@RequestBody EcocashCallbackDto payload) {
        return ecocashService.handleCallback(payload);
    }

    @PostMapping("/lookup")
    @Operation(summary = "Lookup an Ecocash transaction by source reference")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transaction retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Transaction not found")
    })
    public TransactionLookupResponse lookupTransaction(@RequestBody TransactionLookupDto dto) {
        return ecocashService.lookupTransaction(dto);
    }
}