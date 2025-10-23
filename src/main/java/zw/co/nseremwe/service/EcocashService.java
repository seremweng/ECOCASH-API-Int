package zw.co.nseremwe.service;

import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.beans.factory.annotation.Value;
import zw.co.nseremwe.dto.*;
import zw.co.nseremwe.model.Transaction;
import zw.co.nseremwe.repository.TransactionRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EcocashService {

    private final TransactionRepository transactionRepository;
    private final WebClient webClient = WebClient.create();

    @Value("${ecocash.base-url}")
    private String baseUrl;

    @Value("${ecocash.api-key}")
    private String apiKey;

    public Transaction createPayment(CreatePaymentDto dto) {
        String sourceReference = UUID.randomUUID().toString();

        // 1️⃣ Call Ecocash sandbox API
        PaymentResponse response = webClient.post()
                .uri(baseUrl + "/api/v2/payment/instant/c2b/sandbox")
                .header("X-API-KEY", apiKey)
                .header("Content-Type", "application/json")
                .bodyValue(new PaymentRequest(dto.getCustomerMsisdn(),
                        dto.getAmount(),
                        dto.getCurrency(),
                        dto.getReason(),
                        sourceReference))
                .retrieve()
                .bodyToMono(PaymentResponse.class)
                .block();

        // 2️⃣ Extract transaction date safely
        LocalDateTime transactionDateTime = null;
        if (response != null && response.getTransactionDateTime() != null) {
            transactionDateTime = LocalDateTime.parse(response.getTransactionDateTime());
        }

        // 3️⃣ Save transaction in Postgres
        Transaction transaction = Transaction.builder()
                .customerMsisdn(dto.getCustomerMsisdn())
                .amount(dto.getAmount())
                .currency(dto.getCurrency())
                .reason(dto.getReason())
                .sourceReference(sourceReference)
                .ecocashReference(response != null ? response.getEcocashReference() : null)
                .status(response != null ? response.getStatus() : null)
                .transactionDateTime(response != null ? LocalDateTime.parse(response.getTransactionDateTime()) : null)
                .build();

        return transactionRepository.save(transaction);
    }

    public Map<String, Boolean> handleCallback(EcocashCallbackDto payload) {
        String clientReference = payload.getClientReference();
        String status = payload.getTransactionOperationStatus();
        String ecocashReference = payload.getEcocashReference();

        System.out.println("Callback received: " + payload);

        // Update transaction(s) with matching sourceReference
        transactionRepository.findBySourceReference(clientReference)
                .ifPresent(transaction -> {
                    transaction.setStatus(status);
                    transaction.setEcocashReference(ecocashReference);
                    transactionRepository.save(transaction);
                });

        System.out.println("Callback processed for " + clientReference);

        Map<String, Boolean> response = new HashMap<>();
        response.put("success", true);
        return response;
    }

    // DTOs for Ecocash API
    record PaymentRequest(String customerMsisdn, Double amount, String currency, String reason, String sourceReference) {}

    public TransactionLookupResponse lookupTransaction(TransactionLookupDto dto) {
        String url = "/api/v1/transaction/c2b/status/sandbox";

        TransactionLookupResponse response = webClient.post()
                .uri(baseUrl + url)
                .header("Content-Type", "application/json")
                .header("X-API-KEY", apiKey)
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(TransactionLookupResponse.class)
                .block();

        if (response != null) {
            Optional<Transaction> optionalTx = transactionRepository.findBySourceReference(dto.getSourceReference());
            log.info("Transaction found: " + response.getTransactionDateTime());
            if (optionalTx.isPresent()) {
                Transaction tx = optionalTx.get();
                tx.setStatus(response.getStatus());
                tx.setEcocashReference(response.getEcocashReference());
                if (response.getTransactionDateTime() != null) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    tx.setTransactionDateTime(LocalDateTime.parse(response.getTransactionDateTime(), formatter));
                }
                transactionRepository.save(tx);
            }

        }

        return response;
    }
}