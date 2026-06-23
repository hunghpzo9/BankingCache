#!/usr/bin/env python3
"""Render Figures 17-23 from results/exp*.csv into figures/*.png."""
import os, csv
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np

BASE = os.path.dirname(__file__)
RES  = os.path.join(BASE, "results")
FIG  = os.path.join(BASE, "figures")
os.makedirs(FIG, exist_ok=True)

def rows(name):
    with open(os.path.join(RES, name)) as f:
        return list(csv.DictReader(f))

C1, C2, C3 = "#2563eb", "#dc2626", "#16a34a"

# ---- Fig 17: read latency percentiles (log scale) ----
r = rows("exp1.csv")
arch = [x["architecture"] for x in r]
p50 = [float(x["p50_ms"]) for x in r]; p95 = [float(x["p95_ms"]) for x in r]; p99 = [float(x["p99_ms"]) for x in r]
x = np.arange(len(arch)); w = 0.26
fig, ax = plt.subplots(figsize=(8,4.5))
ax.bar(x-w, p50, w, label="p50", color=C1)
ax.bar(x,   p95, w, label="p95", color=C2)
ax.bar(x+w, p99, w, label="p99", color=C3)
ax.set_yscale("log"); ax.set_ylabel("Latency (ms, log scale)")
ax.set_xticks(x); ax.set_xticklabels(arch, fontsize=8); ax.legend()
ax.set_title("Figure 17: Read latency by architecture")
for i,v in enumerate(p50): ax.text(i-w, v, f"{v:.3f}", ha="center", va="bottom", fontsize=7)
fig.tight_layout(); fig.savefig(f"{FIG}/fig17_read_latency.png", dpi=130); plt.close(fig)

# ---- Fig 18: throughput ----
tp = [float(x["throughput_rps"]) for x in r]
fig, ax = plt.subplots(figsize=(8,4.5))
b = ax.bar(arch, tp, color=[C1,C2,C3])
ax.set_ylabel("Throughput (req/s)"); ax.set_title("Figure 18: Sustained read throughput by architecture")
ax.set_xticklabels(arch, fontsize=8)
for rect,v in zip(b,tp): ax.text(rect.get_x()+rect.get_width()/2, v, f"{v:,.0f}", ha="center", va="bottom", fontsize=8)
fig.tight_layout(); fig.savefig(f"{FIG}/fig18_throughput.png", dpi=130); plt.close(fig)

# ---- Fig 19: stampede DB load ----
r = rows("exp2.csv")
conc = [int(x["concurrency"]) for x in r]
un = [int(x["db_queries_unprotected"]) for x in r]; pr = [int(x["db_queries_protected"]) for x in r]
fig, ax = plt.subplots(figsize=(8,4.5))
ax.plot(conc, un, "o-", color=C2, label="No protection")
ax.plot(conc, pr, "s-", color=C3, label="DCL + single-flight")
ax.set_xlabel("Concurrent requests"); ax.set_ylabel("DB queries (hot-key expiry)")
ax.set_title("Figure 19: Database load during a hot-key cache stampede"); ax.legend()
for xi,yi in zip(conc,un): ax.text(xi, yi, f"{yi}", ha="center", va="bottom", fontsize=8)
fig.tight_layout(); fig.savefig(f"{FIG}/fig19_stampede.png", dpi=130); plt.close(fig)

# ---- Fig 20: available-balance latency app vs CIC ----
r = rows("exp3.csv")
m = [x["method"] for x in r]; mn = [float(x["mean_ms"]) for x in r]
fig, ax = plt.subplots(figsize=(7,4.5))
b = ax.bar(m, mn, color=[C2,C3])
ax.set_ylabel("Mean latency (ms)"); ax.set_title("Figure 20: Available-balance latency")
for rect,v in zip(b,mn): ax.text(rect.get_x()+rect.get_width()/2, v, f"{v:.3f} ms", ha="center", va="bottom", fontsize=9)
fig.tight_layout(); fig.savefig(f"{FIG}/fig20_cic.png", dpi=130); plt.close(fig)

# ---- Fig 21: cold-start misses reactive vs predictive ----
r = rows("exp5.csv")
st = [x["strategy"] for x in r]; mis = [int(x["misses"]) for x in r]; p95 = [float(x["p95_ms"]) for x in r]
fig, ax = plt.subplots(figsize=(8,4.5))
b = ax.bar(st, mis, color=[C2,C3])
ax.set_ylabel("Cache misses / DB queries (first 1,500 reqs)")
ax.set_title("Figure 21: Cold-start behaviour: reactive vs predictive warm-up")
for rect,v,q in zip(b,mis,p95): ax.text(rect.get_x()+rect.get_width()/2, v, f"{v} misses\np95={q:.2f}ms", ha="center", va="bottom", fontsize=8)
ax.set_ylim(0, max(mis)*1.25+1)
fig.tight_layout(); fig.savefig(f"{FIG}/fig21_warmup.png", dpi=130); plt.close(fig)

# ---- Fig 22: outage backend load ----
r = rows("exp6.csv")
md = [x["mode"] for x in r]; dq = [int(x["db_queries"]) for x in r]
fig, ax = plt.subplots(figsize=(7.5,4.5))
b = ax.bar(md, dq, color=[C2,C3])
ax.set_ylabel("DB queries during outage (600 reqs)"); ax.set_title("Figure 22: Backend load during a Redis outage")
for rect,v in zip(b,dq): ax.text(rect.get_x()+rect.get_width()/2, v, f"{v}", ha="center", va="bottom", fontsize=9)
fig.tight_layout(); fig.savefig(f"{FIG}/fig22_resilience.png", dpi=130); plt.close(fig)

# ---- Fig 23: stale states naive vs version-guarded ----
r = rows("exp4.csv")
sc = [x["scheme"] for x in r]; ss = [int(x["stale_states"]) for x in r]
fig, ax = plt.subplots(figsize=(7.5,4.5))
b = ax.bar(sc, ss, color=[C2,C3])
ax.set_ylabel("Stale cache states (400 races)"); ax.set_title("Figure 23: Stale states: naive vs version-guarded atomic update")
for rect,v in zip(b,ss): ax.text(rect.get_x()+rect.get_width()/2, v, f"{v}", ha="center", va="bottom", fontsize=9)
ax.set_xticklabels(sc, fontsize=8)
fig.tight_layout(); fig.savefig(f"{FIG}/fig23_consistency.png", dpi=130); plt.close(fig)

print("Figures written to figures/:", sorted(os.listdir(FIG)))
