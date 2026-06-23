package com.banking.cache.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class BusinessDecision {


    private boolean allowed;


    private String reason;


    private BigDecimal remainingBalance;



    public static BusinessDecision allow(
            BigDecimal remaining
    ){

        return BusinessDecision.builder()
                .allowed(true)
                .reason("OK")
                .remainingBalance(remaining)
                .build();
    }



    public static BusinessDecision reject(
            String reason
    ){

        return BusinessDecision.builder()
                .allowed(false)
                .reason(reason)
                .build();
    }
}