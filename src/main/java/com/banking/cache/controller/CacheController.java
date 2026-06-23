package com.banking.cache.controller;

import com.banking.cache.model.AccountBalance;
import com.banking.cache.model.BusinessDecision;
import com.banking.cache.model.CacheEntry;
import com.banking.cache.service.BenchmarkLogger;
import com.banking.cache.service.CacheService;
import com.banking.cache.service.CoreBankingStub;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST API của Banking Cache Sidecar.
 *
 * Endpoints:
 *  GET  /cache/balance/{accountId}          - 3-tier read (L1→L2→DB)
 *  GET  /cache/balance/{accountId}/cic      - Compute-in-Cache (Lua)
 *  PUT  /cache/balance/{accountId}          - Version-guarded write
 *  DELETE /cache/balance/{accountId}        - Invalidate
 *  GET  /cache/stats                        - DB query count + cache info
 *  POST /cache/stats/reset                  - Reset experiment counters
 */
@RestController
@RequestMapping("/cache")
@RequiredArgsConstructor
public class CacheController {

    private final CacheService      cacheService;
    private final CoreBankingStub   coreBanking;
    private final BenchmarkLogger  benchmarkLogger;


    // ── Read (3-tier) ─────────────────────────────────────────────────────────

    @GetMapping("/balance/{accountId}")
    public ResponseEntity<CacheEntry<AccountBalance>> getBalance(
            @PathVariable String accountId) throws InterruptedException {
        return ResponseEntity.ok(cacheService.getBalance(accountId));
    }

    // ── Compute-in-Cache ──────────────────────────────────────────────────────

    @GetMapping("/balance/{accountId}/{amount}/cic")
    public ResponseEntity<BusinessDecision> computeInCache(
            @PathVariable String accountId,
            @PathVariable String amount) throws JsonProcessingException, InterruptedException {
        return ResponseEntity.ok(cacheService.computeInCache(accountId,amount));
    }

    // ── Version-guarded write ─────────────────────────────────────────────────

    @PutMapping("/balance/{accountId}")
    public ResponseEntity<Map<String, Object>> updateBalance(
            @PathVariable String accountId,
            @RequestBody AccountBalance payload) {
        payload.setAccountId(accountId);
        boolean success = cacheService.updateBalance(accountId, payload);
        return success
                ? ResponseEntity.ok(Map.of("result", "updated", "accountId", accountId))
                : ResponseEntity.status(409).body(Map.of(
                        "result", "version_conflict",
                        "accountId", accountId,
                        "hint", "Re-fetch the latest version and retry"));
    }

    // ── Invalidate ────────────────────────────────────────────────────────────

    @DeleteMapping("/balance/{accountId}")
    public ResponseEntity<Map<String, String>> invalidate(
            @PathVariable String accountId) {
        cacheService.invalidate(accountId);
        return ResponseEntity.ok(Map.of("result", "invalidated", "accountId", accountId));
    }

    // ── Experiment stats ──────────────────────────────────────────────────────

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        return ResponseEntity.ok(Map.of(
                "dbQueryCount", coreBanking.getDbQueryCount(),
                "info", "Xem chi tiết cache hit/miss tại /actuator/metrics/cache.gets"
        ));
    }

    @PostMapping("/stats/reset")
    public ResponseEntity<Map<String, String>> resetStats() {
        coreBanking.resetQueryCount();
        return ResponseEntity.ok(Map.of("result", "reset"));
    }
    @PostMapping("/report")
    public void report(){
        benchmarkLogger.printReport();
    }
}
