package com.banking.cache.controller;

import com.banking.cache.model.AccountBalance;
import com.banking.cache.model.BusinessDecision;
import com.banking.cache.model.CacheEntry;
import com.banking.cache.service.BenchmarkLogger;
import com.banking.cache.service.CacheService;
import com.banking.cache.service.OriginBankingClient;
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
 *  PUT  /cache/balance/{accountId}          - Version-guarded write (cache-only)
 *  POST /cache/balance/{accountId}/write    - Write-through (DB-first + version-guard)
 *  DELETE /cache/balance/{accountId}        - Invalidate
 *  GET  /cache/stats                        - DB query count + cache info
 *  POST /cache/stats/reset                  - Reset experiment counters
 */
@RestController
@RequestMapping("/cache")
@RequiredArgsConstructor
public class CacheController {

    private final CacheService      cacheService;
    private final OriginBankingClient coreBanking;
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

    // ── Write operation (cache-aside + version-guard, theo luận văn) ───────────

    /**
     * Thao tác GHI theo phương pháp trong luận văn ("Các thao tác ghi"):
     * ghi DB trước (cache-aside) rồi đồng bộ cache bằng cập nhật nguyên tử có
     * bảo vệ phiên bản đơn điệu (monotonic). Dùng để cập nhật số dư của tài khoản
     * theo {@code accountId}.
     *
     * @param expectedVersion (tuỳ chọn) version client đã đọc, để optimistic concurrency.
     *                        Bỏ trống / -1 = ghi không điều kiện (upsert).
     *
     * <pre>POST /cache/balance/&lt;accountId&gt;/write?expectedVersion=3</pre>
     */
    @PostMapping("/balance/{accountId}/write")
    public ResponseEntity<Map<String, Object>> writeBalance(
            @PathVariable String accountId,
            @RequestParam(name = "expectedVersion", defaultValue = "-1") long expectedVersion,
            @RequestBody AccountBalance payload) {
        payload.setAccountId(accountId);
        CacheService.WriteOutcome outcome =
                cacheService.writeThroughUpdate(accountId, payload, expectedVersion);

        if (outcome.dbConflict()) {
            return ResponseEntity.status(409).body(Map.of(
                    "result", "version_conflict",
                    "accountId", accountId,
                    "currentVersion", outcome.balance().getVersion(),
                    "hint", "Re-fetch the latest version and retry"));
        }

        AccountBalance b = outcome.balance();
        return ResponseEntity.ok(Map.of(
                "result", "written",
                "accountId", accountId,
                "version", b.getVersion(),
                "posted", b.getPosted(),
                "pending", b.getPending(),
                "available", b.getAvailable(),
                "cacheApplied", outcome.cacheApplied()));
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
