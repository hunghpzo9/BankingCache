# Banking Cache Sidecar

Lightweight Spring Boot 3 + Redis demo cho luận văn.
Startup time mục tiêu: **< 3 giây** (bare metal), **< 5 giây** (Docker).

## Kiến trúc

```
Client → [L1 Caffeine ~0.5µs] → [L2 Redis ~0.6ms] → [Core Banking DB ~8ms]
                    ↑ coalescing       ↑ Lua CIC          ↑ version-guarded write
                    ↑ circuit breaker          ↑ CDC invalidate
```

## Chạy nhanh

```bash
# Cách 1: Docker Compose (tự khởi Redis + App)
docker-compose up

# Cách 2: Maven local (cần Redis đang chạy ở localhost:6379)
./mvnw spring-boot:run

# Cách 3: JVM tối ưu startup
java -XX:+UseZGC -XX:TieredStopAtLevel=1 -jar target/banking-cache.jar
```

## API

### 3-tier read
```bash
curl http://localhost:8080/cache/balance/ACC001
# Response:
# { "key": "balance:ACC001", "value": {...}, "source": "L1_HIT|L2_HIT|DB_HIT", "latencyMs": 8 }
```

### Compute-in-Cache (Lua script, 1 round-trip)
```bash
curl http://localhost:8080/cache/balance/ACC001/cic
```

### Version-guarded write
```bash
curl -X PUT http://localhost:8080/cache/balance/ACC001 \
  -H "Content-Type: application/json" \
  -d '{"posted": "9800.00", "pending": "200.00", "available": "9600.00", "version": 1}'
# 200 OK nếu version đúng, 409 nếu conflict
```

### Invalidate (CDC trigger)
```bash
curl -X DELETE http://localhost:8080/cache/balance/ACC001
```

### Xem stats thí nghiệm
```bash
curl http://localhost:8080/cache/stats
curl http://localhost:8080/actuator/metrics/cache.gets   # L1 hit/miss
curl http://localhost:8080/actuator/prometheus           # Prometheus metrics
```

## Tối ưu startup time

| Tối ưu | Tiết kiệm |
|--------|-----------|
| Undertow thay Tomcat | ~150ms |
| `lazy-initialization: true` | ~300ms |
| `banner-mode: off` | ~50ms |
| `-XX:TieredStopAtLevel=1` | ~300ms (mất throughput lâu dài) |
| `-XX:+UseZGC` | GC pause < 1ms |
| Virtual threads (Java 21) | Throughput cao hơn |

> Lưu ý: `-XX:TieredStopAtLevel=1` chỉ dùng khi cần startup cực nhanh (dev/test).
> Production nên bỏ flag này để JIT optimize đầy đủ.

## Chạy scenario thí nghiệm (Chapter 4)

```bash
# Reset counter
curl -X POST http://localhost:8080/cache/stats/reset

# Gửi 100 request → xem bao nhiêu hit DB
for i in $(seq 1 100); do curl -s http://localhost:8080/cache/balance/ACC001 > /dev/null; done
curl http://localhost:8080/cache/stats
```

## Cấu trúc project

```
src/main/java/com/banking/cache/
├── BankingCacheApplication.java   # Entry point
├── config/
│   └── CacheConfig.java           # Caffeine L1 + RedisTemplate
├── controller/
│   └── CacheController.java       # REST API
├── model/
│   ├── AccountBalance.java
│   └── CacheEntry.java            # Decision record (audit log)
└── service/
    ├── CacheService.java           # 3-tier access, coalescing, Lua CIC
    └── CoreBankingStub.java        # Giả lập DB (thay bằng JPA thật)
```

---

## Phần thử nghiệm (Chương 4) — `benchmark/`

Tái lập 6 kịch bản thử nghiệm (exp1–exp6) ứng với các cơ chế đã hiện thực trong dự án
(`CacheService`, `CicScript`, `VERSION_GUARD_SCRIPT`, circuit breaker + `RedisRoutingService`).
Chạy ở chế độ **mô phỏng thuần** (không cần Redis cluster), `seed = 42` nên kết quả tái lập được.

> Bộ đếm thuật toán (số DB query, stale state, miss) là **chính xác**, độc lập mô hình latency.
> Chỉ latency tuyệt đối phụ thuộc mô hình tầng (L1 ≈ 0.5µs, Redis ≈ 0.6ms, DB ≈ 8ms ± 2ms) — Mục 4.1.

### 1) Chạy thử nghiệm (sinh CSV) — chỉ cần JDK 21, không cần Redis
```bash
mvn -q compile
java -cp target/classes com.banking.cache.service.BenchmarkTest
# hoặc: Run method main của BenchmarkTest trong IntelliJ
# => benchmark/results/exp1..exp6.csv
```

### 2) Vẽ hình (Hình 17–23)
```bash
pip install -r benchmark/requirements.txt
python3 benchmark/plots.py          # đọc benchmark/results/*.csv -> benchmark/figures/*.png
# (tuỳ chọn) sinh lại CSV bằng Python thay vì Java:
python3 benchmark/gen_results.py
```

### Ánh xạ kịch bản ↔ cơ chế ↔ hình

| Kịch bản | Cơ chế (lớp trong dự án) | CSV | Hình |
|---|---|---|---|
| Exp1 | Multi-layer L1→Redis→DB (`CacheService.getBalance`, `L1CacheService`) | exp1.csv | 17, 18 |
| Exp2 | DCL + single-flight (`getFromRedisCoalesced`, `DistributedLockService`) | exp2.csv | 19 |
| Exp3 | Compute-in-Cache (`computeInCache`, `CicScript`) | exp3.csv | 20 |
| Exp4 | Version-guarded update (`VERSION_GUARD_SCRIPT`) | exp4.csv | 23 |
| Exp5 | Predictive warm-up vs reactive | exp5.csv | 21 |
| Exp6 | Circuit breaker + Gutter (`@CircuitBreaker`, `RedisRoutingService`) | exp6.csv | 22 |

### Kết quả mẫu (seed=42) vs luận văn

| Chỉ số | Kết quả | Luận văn |
|---|---|---|
| Redis hit / dbq (Exp1) | 83.9% / 967 | 84.1% / 955 |
| Stampede C=500 (Exp2) | 500 → 1 | 500 → 1 |
| Available-balance (Exp3) | 1.431ms → 0.715ms | 1.432 → 0.716 |
| Stale states (Exp4) | 400 → 0 | 400 → 0 |
| Cold-start miss (Exp5) | 257 → 0 | 258 → 0 |
| DB load khi outage (Exp6) | 600 → 71 | 600 → 71 |

> Muốn đo trên **Redis thật**: `docker compose up -d redis` rồi chạy app bình thường; benchmark
> latency thực được `BenchmarkLogger` ghi vào `benchmark.csv` (p50/p95/p99 qua `printReport()`).
