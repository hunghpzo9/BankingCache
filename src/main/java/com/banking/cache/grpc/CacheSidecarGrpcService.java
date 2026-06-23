package com.banking.cache.grpc;

import com.banking.cache.grpc.proto.*;
import com.banking.cache.model.AccountBalance;
import com.banking.cache.model.CacheEntry;
import com.banking.cache.model.grpc.AccountBalanceGRPC;
import com.banking.cache.service.CacheService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

/**
 * gRPC Server chạy trong Sidecar.
 *
 * Mặc định lắng nghe port 9090 (cấu hình trong application.yml).
 * Banking Service gọi vào đây qua localhost:9090 (trong cùng pod/host).
 */
@Slf4j
@GrpcService
@RequiredArgsConstructor
public class CacheSidecarGrpcService extends CacheSidecarGrpc.CacheSidecarImplBase {

    private final CacheService cacheService;

    // ── GetBalance: 3-tier read ───────────────────────────────────────────────

    private com.banking.cache.grpc.proto.AccountBalance toProto(AccountBalance b) {
        return com.banking.cache.grpc.proto.AccountBalance.newBuilder()
                .setAccountId(b.getAccountId() != null ? b.getAccountId() : "")
                .setPosted  (b.getPosted()    != null ? b.getPosted().toPlainString()    : "0")
                .setPending (b.getPending()   != null ? b.getPending().toPlainString()   : "0")
                .setAvailable(b.getAvailable() != null ? b.getAvailable().toPlainString() : "0")
                .setVersion (b.getVersion())
                .setUpdatedAt(b.getUpdatedAt() != null ? b.getUpdatedAt().toString() : "")
                .build();
    }

    @Override
    public void getBalance(GetBalanceRequest request,
                           StreamObserver<GetBalanceResponse> responseObserver) {
        try {
            CacheEntry<AccountBalance> entry = cacheService.getBalance(request.getAccountId());

            GetBalanceResponse response = GetBalanceResponse.newBuilder()
                    .setBalance(toProto(entry.getValue()))
                    .setSource(entry.getSource())
                    .setLatencyMs(entry.getLatencyMs())
                    .setCacheKey(entry.getKey())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("gRPC getBalance error for accountId={}: {}", request.getAccountId(), e.getMessage());
            responseObserver.onError(
                    io.grpc.Status.INTERNAL
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
        }
    }

    // ── ComputeBalance: CIC Lua script ────────────────────────────────────────

//    @Override
//    public void computeBalance(ComputeBalanceRequest request,
//                               StreamObserver<ComputeBalanceResponse> responseObserver) {
//        try {
//            long start = System.currentTimeMillis();
//            AccountBalance balance = cacheService.computeInCache(request.getAccountId());
//
//            ComputeBalanceResponse response = ComputeBalanceResponse.newBuilder()
//                    .setBalance(toProto(balance))
//                    .setLatencyMs(System.currentTimeMillis() - start)
//                    .build();
//
//            responseObserver.onNext(response);
//            responseObserver.onCompleted();
//
//        } catch (Exception e) {
//            log.error("gRPC computeBalance error: {}", e.getMessage());
//            responseObserver.onError(
//                    io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException()
//            );
//        }
//    }
//
//    // ── UpdateBalance: version-guarded write ──────────────────────────────────
//
//    @Override
//    public void updateBalance(UpdateBalanceRequest request,
//                              StreamObserver<UpdateBalanceResponse> responseObserver) {
//        try {
//            AccountBalance payload = AccountBalance.builder()
//                    .accountId(request.getAccountId())
//                    .posted(new java.math.BigDecimal(request.getPosted()))
//                    .pending(new java.math.BigDecimal(request.getPending()))
//                    .version(request.getVersion())
//                    .build();
//
//            boolean success = cacheService.updateBalance(request.getAccountId(), payload);
//
//            UpdateBalanceResponse response = UpdateBalanceResponse.newBuilder()
//                    .setSuccess(success)
//                    .setMessage(success ? "updated" : "version_conflict")
//                    .setVersion(request.getVersion() + (success ? 1 : 0))
//                    .build();
//
//            responseObserver.onNext(response);
//            responseObserver.onCompleted();
//
//        } catch (Exception e) {
//            log.error("gRPC updateBalance error: {}", e.getMessage());
//            responseObserver.onError(
//                    io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException()
//            );
//        }
//    }
//
//    // ── Invalidate ────────────────────────────────────────────────────────────
//
//    @Override
//    public void invalidate(InvalidateRequest request,
//                           StreamObserver<InvalidateResponse> responseObserver) {
//        try {
//            cacheService.invalidate(request.getAccountId());
//            responseObserver.onNext(InvalidateResponse.newBuilder().setSuccess(true).build());
//            responseObserver.onCompleted();
//        } catch (Exception e) {
//            log.error("gRPC invalidate error: {}", e.getMessage());
//            responseObserver.onError(
//                    io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException()
//            );
//        }
//    }
//
//    // ── BatchGetBalance: pipeline nhiều account ───────────────────────────────
//
//    @Override
//    public void batchGetBalance(BatchGetBalanceRequest request,
//                                StreamObserver<BatchGetBalanceResponse> responseObserver) {
//        try {
//            List<GetBalanceResponse> results = new ArrayList<>();
//
//            // Virtual threads → mỗi account ID chạy song song
//            request.getAccountIdsList().parallelStream().forEach(accountId -> {
//                CacheEntry<AccountBalance> entry = cacheService.getBalance(accountId);
//                synchronized (results) {
//                    results.add(GetBalanceResponse.newBuilder()
//                            .setBalance(toProto(entry.getValue()))
//                            .setSource(entry.getSource())
//                            .setLatencyMs(entry.getLatencyMs())
//                            .build());
//                }
//            });
//
//            responseObserver.onNext(
//                    BatchGetBalanceResponse.newBuilder().addAllResults(results).build()
//            );
//            responseObserver.onCompleted();
//
//        } catch (Exception e) {
//            log.error("gRPC batchGetBalance error: {}", e.getMessage());
//            responseObserver.onError(
//                    io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException()
//            );
//        }
//    }
}
