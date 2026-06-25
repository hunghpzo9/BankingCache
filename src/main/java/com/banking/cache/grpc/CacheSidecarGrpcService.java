package com.banking.cache.grpc;

import com.banking.cache.grpc.proto.*;
import com.banking.cache.model.BusinessDecision;
import com.banking.cache.model.CacheEntry;
import com.banking.cache.service.CacheService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.math.BigDecimal;

/**
 * gRPC Server của Cache Sidecar (mặc định port 9090).
 *
 * banking-service gọi vào đây cho đường khách hàng: get / cic / write-through / invalidate.
 * Mọi thao tác chỉ chạm CACHE; khi miss/write, CacheService gọi Origin Banking (gRPC)
 * để chạm DB ở banking-service.
 */
@Slf4j
@GrpcService
@RequiredArgsConstructor
public class CacheSidecarGrpcService extends CacheSidecarGrpc.CacheSidecarImplBase {

    private final CacheService cacheService;

    // ── GetBalance: 3-tier read ───────────────────────────────────────────────
    @Override
    public void getBalance(GetBalanceRequest request, StreamObserver<GetBalanceResponse> obs) {
        try {
            CacheEntry<com.banking.cache.model.AccountBalance> entry =
                    cacheService.getBalance(request.getAccountId());
            obs.onNext(GetBalanceResponse.newBuilder()
                    .setBalance(toProto(entry.getValue()))
                    .setSource(nz(entry.getSource()))
                    .setLatencyMs(entry.getLatencyMs())
                    .setCacheKey(nz(entry.getKey()))
                    .build());
            obs.onCompleted();
        } catch (Exception e) {
            fail(obs, "getBalance", request.getAccountId(), e);
        }
    }

    // ── ComputeInCache: CIC quyết định ALLOW/REJECT ───────────────────────────
    @Override
    public void computeInCache(ComputeInCacheRequest request, StreamObserver<ComputeInCacheResponse> obs) {
        try {
            BusinessDecision d = cacheService.computeInCache(request.getAccountId(), request.getAmount());
            obs.onNext(ComputeInCacheResponse.newBuilder()
                    .setAllowed(d.isAllowed())
                    .setReason(nz(d.getReason()))
                    .setRemainingBalance(d.getRemainingBalance() != null
                            ? d.getRemainingBalance().toPlainString() : "")
                    .build());
            obs.onCompleted();
        } catch (Exception e) {
            fail(obs, "computeInCache", request.getAccountId(), e);
        }
    }

    // ── WriteThrough: DB-first + version-guard ────────────────────────────────
    @Override
    public void writeThrough(WriteThroughRequest request, StreamObserver<WriteThroughResponse> obs) {
        try {
            com.banking.cache.model.AccountBalance update = com.banking.cache.model.AccountBalance.builder()
                    .accountId(request.getAccountId())
                    .posted(dec(request.getPosted()))
                    .pending(dec(request.getPending()))
                    .build();

            CacheService.WriteOutcome out = cacheService.writeThroughUpdate(
                    request.getAccountId(), update, request.getExpectedVersion());

            obs.onNext(WriteThroughResponse.newBuilder()
                    .setSuccess(!out.dbConflict())
                    .setResult(out.dbConflict() ? "version_conflict" : "written")
                    .setVersion(out.balance() != null ? out.balance().getVersion() : 0)
                    .setAvailable(out.balance() != null && out.balance().getAvailable() != null
                            ? out.balance().getAvailable().toPlainString() : "")
                    .setCacheApplied(out.cacheApplied())
                    .build());
            obs.onCompleted();
        } catch (Exception e) {
            fail(obs, "writeThrough", request.getAccountId(), e);
        }
    }

    // ── Invalidate ────────────────────────────────────────────────────────────
    @Override
    public void invalidate(InvalidateRequest request, StreamObserver<InvalidateResponse> obs) {
        try {
            cacheService.invalidate(request.getAccountId());
            obs.onNext(InvalidateResponse.newBuilder().setSuccess(true).build());
            obs.onCompleted();
        } catch (Exception e) {
            fail(obs, "invalidate", request.getAccountId(), e);
        }
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private AccountBalance toProto(com.banking.cache.model.AccountBalance b) {
        return AccountBalance.newBuilder()
                .setAccountId(nz(b.getAccountId()))
                .setPosted(plain(b.getPosted()))
                .setPending(plain(b.getPending()))
                .setAvailable(plain(b.getAvailable()))
                .setDailySpent(plain(b.getDailySpent()))
                .setDailyLimit(plain(b.getDailyLimit()))
                .setTxnLimit(plain(b.getTxnLimit()))
                .setStatus(nz(b.getStatus()))
                .setVersion(b.getVersion())
                .setUpdatedAt(b.getUpdatedAt() != null ? b.getUpdatedAt().toString() : "")
                .build();
    }

    private void fail(StreamObserver<?> obs, String op, String accountId, Exception e) {
        log.error("gRPC {} error accountId={}: {}", op, accountId, e.getMessage());
        obs.onError(io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
    }

    private static String nz(String s)        { return s != null ? s : ""; }
    private static String plain(BigDecimal v) { return v != null ? v.toPlainString() : ""; }
    private static BigDecimal dec(String s)   { return (s == null || s.isEmpty()) ? null : new BigDecimal(s); }
}
