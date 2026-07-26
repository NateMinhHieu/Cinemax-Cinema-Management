package com.cinema.model;

import java.time.LocalDateTime;

/**
 * Vé VIP: ghế ở vị trí đẹp (thường là hàng giữa), phụ thu thêm 30% so với giá gốc.
 */
public class VeVip extends Ve {
    private static final double PHU_THU = 0.30; // phụ thu 30%

    public VeVip(int id, int suatChieuId, int khachHangId, String tenKhachHang,
                 String maGhe, LocalDateTime thoiGianDat, double giaVeGoc) {
        super(id, suatChieuId, khachHangId, tenKhachHang, maGhe, thoiGianDat, giaVeGoc);
    }

    @Override
    public double tinhGiaVe() {
        return giaVeGoc * (1 + PHU_THU);
    }

    @Override
    public String moTaLoaiVe() {
        return "Vé VIP";
    }
}
