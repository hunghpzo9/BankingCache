package com.banking.cache.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Generic cache entry với metadata cho audit log.
 * Đây là "decision record" mô tả trong luận văn (section 3.5.2).
 */
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class CacheEntry<T> {

    private String   key;
    private T        value;

    /** L1_HIT | L2_HIT | DB_HIT | GUTTER_HIT */
    private String   source;

    /** STRONG | BOUNDED_STALE | EVENTUAL */
    private String   consistencyTier;

    private Instant  fetchedAt;
    private long     latencyMs;
}
