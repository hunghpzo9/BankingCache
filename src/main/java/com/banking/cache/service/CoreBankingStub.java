package com.banking.cache.service;

/**
 * @deprecated KHÔNG còn sử dụng.
 *
 * Trước đây lớp này giả lập Core Banking DB (in-memory) ngay trong sidecar.
 * Theo kiến trúc mới, SIDECAR CHỈ LÀM CACHE và không chạm DB: mọi truy cập nguồn
 * sự thật được chuyển sang {@link OriginBankingClient} (gọi REST tới banking-service
 * /origin/*, nơi DUY NHẤT nối MariaDB).
 *
 * File được giữ lại (rỗng, không còn là Spring bean) để tránh phá vỡ tham chiếu cũ;
 * có thể xoá an toàn trong IDE.
 */
@Deprecated
public final class CoreBankingStub {
    private CoreBankingStub() { }
}
