package com.banking.cache.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Account balance - ví dụ minh hoạ cho luận văn.
 * posted   = số dư thực tế đã hạch toán
 * pending  = tổng hold đang chờ xử lý
 * available = posted - pending  (tính bằng CIC / Lua script)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccountBalance {

    private String     accountId;
    private BigDecimal posted;
    private BigDecimal pending;
    private BigDecimal available;   // computed by CIC
    private BigDecimal dailySpent;   // computed by CIC
    private BigDecimal dailyLimit;   // computed by CIC
    private BigDecimal txnLimit;   // computed by CIC
    private String status;   // computed by CIC
    private long       version;     // optimistic locking (version-guarded update)
    private Instant    updatedAt;
}
