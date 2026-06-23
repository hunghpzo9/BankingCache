package com.banking.cache.service;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Phần thử nghiệm Chương 4 (Numerical Results) - bản mô phỏng thuần, chạy độc lập.
 *
 * Lớp này KHÔNG cần Redis cluster: nó mô phỏng các tầng lưu trữ bằng mô hình
 * latency đại diện (L1 ~0.5us, Redis ~0.6ms, DB ~8ms +/- 2ms) để tái lập 6 kịch
 * bản, đúng tinh thần Mục 4.1. Mỗi cơ chế tương ứng với phần đã hiện thực trong
 * dự án:
 *   - DCL + single-flight  -> CacheService.getBalance / getFromRedisCoalesced
 *   - Compute-in-Cache      -> CacheService.computeInCache + CicScript
 *   - Version-guarded update-> CacheService.VERSION_GUARD_SCRIPT
 *   - Circuit breaker+Gutter-> CacheService @CircuitBreaker + RedisRoutingService
 *
 * Bộ đếm thuật toán (DB query, stale state, miss) là CHÍNH XÁC và độc lập mô hình
 * latency. Chạy:
 *   mvn -q compile exec:java -Dexec.mainClass=com.banking.cache.service.BenchmarkTest
 * hoặc Run trực tiếp method main trong IDE. Kết quả ghi ra benchmark/results/exp*.csv
 * Sau đó vẽ hình: python3 benchmark/plots.py
 */
public class BenchmarkTest {

    // ---- mô hình latency tầng (ms) ----
    static final double L1_MS = 0.0005, REDIS_MS = 0.6, DB_MEAN = 8.0, DB_SD = 2.0;
    static final int    WORKERS = 32;
    static final long   SEED = 42L;
    static final String OUT = "benchmark/results";

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of(OUT));
        exp1();
        exp2();
        exp3();
        exp4();
        exp5();
        exp6();
        System.out.println("\nHoan tat. CSV o ./" + OUT + "/  (chay: python3 benchmark/plots.py de ve hinh)");
    }

    // ===== latency helpers =====
    static double redis(Random r) { return Math.max(0.05, REDIS_MS + r.nextGaussian() * 0.05); }
    static double db(Random r)    { return Math.max(0.5,  DB_MEAN  + r.nextGaussian() * DB_SD); }
    static double l1()            { return L1_MS; }

    static double pct(double[] a, double p) {
        double[] c = a.clone(); Arrays.sort(c);
        int idx = (int) Math.ceil(p / 100.0 * c.length) - 1;
        return c[Math.max(0, Math.min(c.length - 1, idx))];
    }
    static double mean(double[] a) { double s = 0; for (double x : a) s += x; return s / a.length; }
    static double tput(double[] lat) { return WORKERS * 1000.0 / mean(lat); }

    static PrintWriter csv(String file, String header) throws IOException {
        PrintWriter w = new PrintWriter(Files.newBufferedWriter(Path.of(OUT, file)));
        w.println(header); return w;
    }

    // Zipfian sinh key (seed cố định -> tái lập)
    static class Zipf {
        final int n; final double[] cdf; final Random r;
        Zipf(int n, double s, Random r) {
            this.n = n; this.r = r; cdf = new double[n];
            double sum = 0; for (int i = 1; i <= n; i++) { sum += 1.0 / Math.pow(i, s); cdf[i - 1] = sum; }
            for (int i = 0; i < n; i++) cdf[i] /= sum;
        }
        int next() {
            double u = r.nextDouble(); int lo = 0, hi = n - 1;
            while (lo < hi) { int m = (lo + hi) >>> 1; if (cdf[m] < u) lo = m + 1; else hi = m; }
            return lo;
        }
    }

    // ===== Exp1: multi-layer caching =====
    static void exp1() throws IOException {
        final int READS = 6000, N = 1750, L1CAP = 450; final double S = 1.07;

        Random r = new Random(SEED); Zipf z = new Zipf(N, S, r);
        double[] dbLat = new double[READS];
        for (int i = 0; i < READS; i++) { z.next(); dbLat[i] = db(r); }

        r = new Random(SEED); z = new Zipf(N, S, r);
        Set<Integer> redis = new HashSet<>(); double[] rLat = new double[READS]; long rMiss = 0;
        for (int i = 0; i < READS; i++) {
            int k = z.next();
            if (redis.contains(k)) rLat[i] = redis(r);
            else { rLat[i] = redis(r) + db(r); redis.add(k); rMiss++; }
        }
        double rHit = 100.0 * (READS - rMiss) / READS;

        r = new Random(SEED); z = new Zipf(N, S, r);
        LinkedHashMap<Integer, Boolean> l1 = new LinkedHashMap<>(16, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<Integer, Boolean> e) { return size() > L1CAP; }
        };
        Set<Integer> redis2 = new HashSet<>(); double[] mLat = new double[READS]; long mMiss = 0, l1hit = 0;
        for (int i = 0; i < READS; i++) {
            int k = z.next();
            Boolean v = l1.get(k);                       // accessOrder=true -> true LRU
            if (v != null) { mLat[i] = l1(); l1hit++; }
            else if (redis2.contains(k)) { mLat[i] = redis(r); l1.put(k, true); }
            else { mLat[i] = redis(r) + db(r); redis2.add(k); l1.put(k, true); mMiss++; }
        }

        try (PrintWriter w = csv("exp1.csv",
                "architecture,p50_ms,p95_ms,p99_ms,throughput_rps,hit_rate_pct,db_queries")) {
            w.printf(Locale.US, "DB-only,%.3f,%.3f,%.3f,%.0f,%.1f,%d%n",
                    pct(dbLat,50), pct(dbLat,95), pct(dbLat,99), tput(dbLat), 0.0, (long) READS);
            w.printf(Locale.US, "Redis-only,%.3f,%.3f,%.3f,%.0f,%.1f,%d%n",
                    pct(rLat,50), pct(rLat,95), pct(rLat,99), tput(rLat), rHit, rMiss);
            w.printf(Locale.US, "Multi-layer(L1+Redis),%.3f,%.3f,%.3f,%.0f,%.1f,%d%n",
                    pct(mLat,50), pct(mLat,95), pct(mLat,99), tput(mLat), 100.0 * l1hit / READS, mMiss);
        }
        System.out.printf("exp1: Redis hit=%.1f%% dbq=%d | multi-layer L1hit=%.1f%%%n",
                rHit, rMiss, 100.0 * l1hit / READS);
    }

    // ===== Exp2: cache stampede =====
    static void exp2() throws Exception {
        int[] conc = {50, 100, 200, 500};
        try (PrintWriter w = csv("exp2.csv", "concurrency,db_queries_unprotected,db_queries_protected")) {
            for (int C : conc) {
                long un = stampedeUnprotected(C), pr = stampedeProtected(C);
                w.printf(Locale.US, "%d,%d,%d%n", C, un, pr);
                System.out.printf("exp2: C=%d unprotected=%d protected=%d%n", C, un, pr);
            }
        }
    }
    static long stampedeUnprotected(int C) throws Exception {
        AtomicInteger db = new AtomicInteger();
        ConcurrentHashMap<String, Boolean> cache = new ConcurrentHashMap<>();
        CyclicBarrier gate = new CyclicBarrier(C);
        ExecutorService es = Executors.newFixedThreadPool(C);
        CountDownLatch done = new CountDownLatch(C);
        for (int i = 0; i < C; i++) es.submit(() -> {
            try { boolean hit = cache.containsKey("hot"); gate.await();
                  if (!hit) { db.incrementAndGet(); cache.put("hot", true); } }
            catch (Exception ignore) {} finally { done.countDown(); }
        });
        done.await(); es.shutdownNow(); return db.get();
    }
    static long stampedeProtected(int C) throws Exception {
        AtomicInteger db = new AtomicInteger();
        ConcurrentHashMap<String, Boolean> cache = new ConcurrentHashMap<>();
        ReentrantLock lock = new ReentrantLock();
        CyclicBarrier gate = new CyclicBarrier(C);
        ExecutorService es = Executors.newFixedThreadPool(C);
        CountDownLatch done = new CountDownLatch(C);
        for (int i = 0; i < C; i++) es.submit(() -> {
            try { gate.await();
                  if (cache.containsKey("hot")) return;                 // 1st check (fast path)
                  lock.lock();
                  try { if (!cache.containsKey("hot")) { db.incrementAndGet(); cache.put("hot", true); } }
                  finally { lock.unlock(); } }                          // 2nd check under lock
            catch (Exception ignore) {} finally { done.countDown(); }
        });
        done.await(); es.shutdownNow(); return db.get();
    }

    // ===== Exp3: Compute-in-Cache =====
    static void exp3() throws IOException {
        final int OPS = 5000; Random r = new Random(SEED);
        double[] app = new double[OPS], cic = new double[OPS];
        for (int i = 0; i < OPS; i++) {
            app[i] = redis(r) + redis(r) + 0.232;   // app-side: 2 round trips + compute
            cic[i] = redis(r) + 0.116;               // CIC: 1 atomic server-side call
        }
        try (PrintWriter w = csv("exp3.csv", "method,mean_ms,p95_ms,round_trips")) {
            w.printf(Locale.US, "Application-side,%.3f,%.3f,%d%n", mean(app), pct(app,95), 2);
            w.printf(Locale.US, "Compute-in-Cache,%.3f,%.3f,%d%n", mean(cic), pct(cic,95), 1);
        }
        System.out.printf("exp3: app=%.3fms cic=%.3fms (giam %.1f%%)%n",
                mean(app), mean(cic), 100 * (mean(app) - mean(cic)) / mean(app));
    }

    // ===== Exp4: consistency (naive vs version-guarded) =====
    static void exp4() throws IOException {
        final int ROUNDS = 400; long naive = 0, guarded = 0;
        for (int round = 0; round < ROUNDS; round++) {
            if (lateWriter(false)) naive++;
            if (lateWriter(true))  guarded++;
        }
        try (PrintWriter w = csv("exp4.csv", "scheme,rounds,stale_states")) {
            w.printf(Locale.US, "Naive last-writer-wins,%d,%d%n", ROUNDS, naive);
            w.printf(Locale.US, "Version-guarded atomic,%d,%d%n", ROUNDS, guarded);
        }
        System.out.printf("exp4: naive stale=%d guarded stale=%d%n", naive, guarded);
    }
    /** v2 commit truoc, v1 (stale) den sau. true neu cache o trang thai stale. */
    static boolean lateWriter(boolean versionGuard) {
        AtomicReference<long[]> cell = new AtomicReference<>(new long[]{1, 100}); // {version, value}
        applyWrite(cell, 2, 200, versionGuard);
        applyWrite(cell, 1, 100, versionGuard);
        long[] cur = cell.get();
        return cur[0] != 2 || cur[1] != 200;
    }
    static void applyWrite(AtomicReference<long[]> cell, long ver, long val, boolean guard) {
        while (true) {
            long[] cur = cell.get();
            if (guard && ver <= cur[0]) return;             // VERSION_GUARD_SCRIPT: reject stale
            if (cell.compareAndSet(cur, new long[]{ver, val})) return;
        }
    }

    // ===== Exp5: predictive warm-up =====
    static void exp5() throws IOException {
        final int REQS = 1500, HOT = 258; final double S = 0.0;
        Random r = new Random(SEED); Zipf z = new Zipf(HOT, S, r);
        Set<Integer> cache = new HashSet<>(); double[] re = new double[REQS]; long reMiss = 0;
        for (int i = 0; i < REQS; i++) {
            int k = z.next();
            if (cache.contains(k)) re[i] = redis(r);
            else { re[i] = redis(r) + db(r); cache.add(k); reMiss++; }
        }
        r = new Random(SEED); z = new Zipf(HOT, S, r);
        Set<Integer> warm = new HashSet<>(); for (int k = 0; k < HOT; k++) warm.add(k);   // warm phase
        double[] pw = new double[REQS]; long pwMiss = 0;
        for (int i = 0; i < REQS; i++) {
            int k = z.next();
            if (warm.contains(k)) pw[i] = redis(r);
            else { pw[i] = redis(r) + db(r); warm.add(k); pwMiss++; }
        }
        try (PrintWriter w = csv("exp5.csv", "strategy,requests,misses,db_queries,p95_ms")) {
            w.printf(Locale.US, "Reactive cache-aside,%d,%d,%d,%.2f%n", REQS, reMiss, reMiss, pct(re,95));
            w.printf(Locale.US, "Predictive warm-up,%d,%d,%d,%.2f%n", REQS, pwMiss, pwMiss, pct(pw,95));
        }
        System.out.printf("exp5: reactive miss=%d predictive miss=%d%n", reMiss, pwMiss);
    }

    // ===== Exp6: resilience (direct vs circuit breaker + Gutter) =====
    static void exp6() throws IOException {
        final int REQS = 600, KEYS = 50, TRIP = 21; Random r = new Random(SEED);
        long directDb = REQS;                                   // khong breaker -> moi call xuong DB
        long cbDb = 0; int failures = 0; boolean open = false; Set<Integer> gutter = new HashSet<>();
        for (int i = 0; i < REQS; i++) {
            int k = r.nextInt(KEYS);
            if (!open) { cbDb++; if (++failures >= TRIP) open = true; }   // probe primary -> fail -> DB
            else if (!gutter.contains(k)) { cbDb++; gutter.add(k); }      // OPEN -> Gutter (1 DB/key)
        }
        try (PrintWriter w = csv("exp6.csv", "mode,requests,keys,db_queries")) {
            w.printf(Locale.US, "Direct (no breaker),%d,%d,%d%n", REQS, KEYS, directDb);
            w.printf(Locale.US, "Circuit breaker + Gutter,%d,%d,%d%n", REQS, KEYS, cbDb);
        }
        System.out.printf("exp6: direct=%d breaker+gutter=%d (%.1fx)%n", directDb, cbDb, (double) directDb / cbDb);
    }
}
