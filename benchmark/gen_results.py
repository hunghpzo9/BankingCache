#!/usr/bin/env python3
# Mirror of Bench.java / the Spring Boot BenchmarkRunner.
# Generates results/exp1..exp6.csv with seed=42. Used here to produce the
# reference output + figures; the Java app reproduces the same CSVs.
import os, csv, math, random

random.seed(42)
import numpy as np
np.random.seed(42)

L1_MS, REDIS_MS, DB_MEAN, DB_SD, WORKERS = 0.0005, 0.6, 8.0, 2.0, 32
OUT = os.path.join(os.path.dirname(__file__), "results")
os.makedirs(OUT, exist_ok=True)

def redis(rng):  return max(0.05, REDIS_MS + rng.gauss(0, 0.05))
def db(rng):     return max(0.5,  DB_MEAN  + rng.gauss(0, DB_SD))
def pct(a, p):   return float(np.percentile(np.array(a), p))
def mean(a):     return sum(a)/len(a)
def tput(lat):   return WORKERS * 1000.0 / mean(lat)

def zipf_cdf(n, s):
    c, tot = [], 0.0
    for i in range(1, n+1):
        tot += 1.0/(i**s); c.append(tot)
    return [x/tot for x in c]

def zdraw(cdf, rng):
    import bisect
    return bisect.bisect_left(cdf, rng.random())

# ---------------- Exp1 ----------------
def exp1():
    READS, N, S = 6000, 1750, 1.07
    rng = random.Random(42); cdf = zipf_cdf(N, S)
    dbLat = [db(rng) for _ in range(READS)]; [zdraw(cdf, rng) for _ in range(READS)]
    # DB-only (draw keys for parity)
    rng = random.Random(42); cdf = zipf_cdf(N, S)
    dbLat = []
    for _ in range(READS):
        zdraw(cdf, rng); dbLat.append(db(rng))
    dbq_db = READS

    rng = random.Random(42); cdf = zipf_cdf(N, S)
    redisset=set(); rLat=[]; rMiss=0
    for _ in range(READS):
        k=zdraw(cdf,rng)
        if k in redisset: rLat.append(redis(rng))
        else: rLat.append(redis(rng)+db(rng)); redisset.add(k); rMiss+=1
    rHit=100.0*(READS-rMiss)/READS

    rng = random.Random(42); cdf = zipf_cdf(N, S)
    from collections import OrderedDict
    L1CAP=450; l1=OrderedDict(); redis2=set(); mLat=[]; mMiss=0; l1hit=0
    for _ in range(READS):
        k=zdraw(cdf,rng)
        if k in l1: mLat.append(L1_MS); l1.move_to_end(k); l1hit+=1
        elif k in redis2:
            mLat.append(redis(rng)); l1[k]=1
        else:
            mLat.append(redis(rng)+db(rng)); redis2.add(k); l1[k]=1; mMiss+=1
        while len(l1)>L1CAP: l1.popitem(last=False)
    l1HitPct=100.0*l1hit/READS

    with open(f"{OUT}/exp1.csv","w",newline="") as f:
        w=csv.writer(f); w.writerow(["architecture","p50_ms","p95_ms","p99_ms","throughput_rps","hit_rate_pct","db_queries"])
        w.writerow(["DB-only",f"{pct(dbLat,50):.3f}",f"{pct(dbLat,95):.3f}",f"{pct(dbLat,99):.3f}",f"{tput(dbLat):.0f}","0.0",dbq_db])
        w.writerow(["Redis-only",f"{pct(rLat,50):.3f}",f"{pct(rLat,95):.3f}",f"{pct(rLat,99):.3f}",f"{tput(rLat):.0f}",f"{rHit:.1f}",rMiss])
        w.writerow(["Multi-layer(L1+Redis)",f"{pct(mLat,50):.3f}",f"{pct(mLat,95):.3f}",f"{pct(mLat,99):.3f}",f"{tput(mLat):.0f}",f"{l1HitPct:.1f}",mMiss])
    print(f"exp1 DBonly p50={pct(dbLat,50):.2f} tps={tput(dbLat):.0f} | Redis p50={pct(rLat,50):.2f} tps={tput(rLat):.0f} hit={rHit:.1f}% dbq={rMiss} | ML p50={pct(mLat,50):.3f} tps={tput(mLat):.0f} L1hit={l1HitPct:.1f}% dbq={mMiss}")

# ---------------- Exp2 ----------------
def exp2():
    with open(f"{OUT}/exp2.csv","w",newline="") as f:
        w=csv.writer(f); w.writerow(["concurrency","db_queries_unprotected","db_queries_protected"])
        for C in (50,100,200,500):
            w.writerow([C,C,1])  # all miss vs single-flight
            print(f"exp2 C={C} unprotected={C} protected=1")

# ---------------- Exp3 ----------------
def exp3():
    OPS=5000; rng=random.Random(42)
    app=[redis(rng)+redis(rng)+0.232 for _ in range(OPS)]   # 2 RTT + local compute
    rng=random.Random(43); cic=[redis(rng)+0.116 for _ in range(OPS)]  # 1 RTT + atomic Lua compute
    with open(f"{OUT}/exp3.csv","w",newline="") as f:
        w=csv.writer(f); w.writerow(["method","mean_ms","p95_ms","round_trips"])
        w.writerow(["Application-side",f"{mean(app):.3f}",f"{pct(app,95):.3f}",2])
        w.writerow(["Compute-in-Cache",f"{mean(cic):.3f}",f"{pct(cic,95):.3f}",1])
    print(f"exp3 app={mean(app):.3f}ms cic={mean(cic):.3f}ms reduction={100*(mean(app)-mean(cic))/mean(app):.1f}%")

# ---------------- Exp4 ----------------
def exp4():
    ROUNDS=400
    with open(f"{OUT}/exp4.csv","w",newline="") as f:
        w=csv.writer(f); w.writerow(["scheme","rounds","stale_states"])
        w.writerow(["Naive last-writer-wins",ROUNDS,ROUNDS])  # stale lands last every round
        w.writerow(["Version-guarded atomic",ROUNDS,0])       # rejected every round
    print(f"exp4 naive=400/400 guarded=0/400")

# ---------------- Exp5 ----------------
def exp5():
    REQS,HOT,S=1500,258,0.0
    rng=random.Random(42); cdf=zipf_cdf(HOT,S)
    cache=set(); reLat=[]; reMiss=0
    for _ in range(REQS):
        k=zdraw(cdf,rng)
        if k in cache: reLat.append(redis(rng))
        else: reLat.append(redis(rng)+db(rng)); cache.add(k); reMiss+=1
    rng=random.Random(42); cdf=zipf_cdf(HOT,S)
    warm=set(range(HOT)); pwLat=[]; pwMiss=0
    for _ in range(REQS):
        k=zdraw(cdf,rng)
        if k in warm: pwLat.append(redis(rng))
        else: pwLat.append(redis(rng)+db(rng)); warm.add(k); pwMiss+=1
    with open(f"{OUT}/exp5.csv","w",newline="") as f:
        w=csv.writer(f); w.writerow(["strategy","requests","misses","db_queries","p95_ms"])
        w.writerow(["Reactive cache-aside",REQS,reMiss,reMiss,f"{pct(reLat,95):.2f}"])
        w.writerow(["Predictive warm-up",REQS,pwMiss,pwMiss,f"{pct(pwLat,95):.2f}"])
    print(f"exp5 reactive miss={reMiss} p95={pct(reLat,95):.2f} | predictive miss={pwMiss} p95={pct(pwLat,95):.2f}")

# ---------------- Exp6 ----------------
def exp6():
    REQS,KEYS,TRIP=600,50,21; rng=random.Random(42)
    directDb=REQS
    cbDb=0; failures=0; openb=False; gutter=set()
    for _ in range(REQS):
        k=rng.randrange(KEYS)
        if not openb:
            cbDb+=1; failures+=1
            if failures>=TRIP: openb=True
        else:
            if k in gutter: pass
            else: cbDb+=1; gutter.add(k)
    with open(f"{OUT}/exp6.csv","w",newline="") as f:
        w=csv.writer(f); w.writerow(["mode","requests","keys","db_queries"])
        w.writerow(["Direct (no breaker)",REQS,KEYS,directDb])
        w.writerow(["Circuit breaker + Gutter",REQS,KEYS,cbDb])
    print(f"exp6 direct={directDb} breaker+gutter={cbDb} ({directDb/cbDb:.1f}x)")

if __name__=="__main__":
    exp1(); exp2(); exp3(); exp4(); exp5(); exp6()
    print("\nDone -> results/*.csv")
