package com.example.newMock.controller;

import com.example.newMock.model.RequestDTO;
import com.example.newMock.model.ResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Random;

@RestController
public class MainController {

    private static final Logger log = LoggerFactory.getLogger(MainController.class);
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final Random random = new Random();

    @PostMapping(
            value = "/info/postBalances",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public Object postBalances(@RequestBody RequestDTO requestDTO) {
        try {
            String clientId = requestDTO.getClientId();

            if (clientId == null || clientId.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("ClientId is required");
            }

            char firstDigit = clientId.charAt(0);
            String currency;
            BigDecimal maxLimit;

            if (firstDigit == '8') {
                currency = "US";
                maxLimit = new BigDecimal("2000.00");
            } else if (firstDigit == '9') {
                currency = "EU";
                maxLimit = new BigDecimal("1000.00");
            } else {
                currency = "RUB";
                maxLimit = new BigDecimal("10000.00");
            }

            BigDecimal balance = generateRandomBalance(maxLimit);

            ResponseDTO responseDTO = new ResponseDTO();
            responseDTO.setRqUID(requestDTO.getRqUID());
            responseDTO.setClientId(clientId);
            responseDTO.setAccount(requestDTO.getAccount());
            responseDTO.setCurrency(currency);
            responseDTO.setBalance(balance);
            responseDTO.setMaxLimit(maxLimit);

            log.info("********** Запрос/RequestDTO **********" +
                    mapper.writerWithDefaultPrettyPrinter().writeValueAsString(requestDTO));
            log.info("********** Ответ/ResponseDTO **********" +
                    mapper.writerWithDefaultPrettyPrinter().writeValueAsString(responseDTO));

            addRandomDelay(1000, 2000);

            return responseDTO;
        } catch (Exception e) {
            log.error("Error processing request", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    private BigDecimal generateRandomBalance(BigDecimal maxLimit) {
        double randomValue = random.nextDouble() * maxLimit.doubleValue();
        BigDecimal balance = BigDecimal.valueOf(randomValue);
        return balance.setScale(2, RoundingMode.HALF_UP);
    }

    private void addRandomDelay(int minDelayMillis, int maxDelayMillis) {
            try {
                int delay = minDelayMillis + random.nextInt(maxDelayMillis - minDelayMillis + 1);
                Thread.sleep(delay);
                log.debug("Задержка: {} мс", delay);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Задержка была прервана", e);
            }
    }
}