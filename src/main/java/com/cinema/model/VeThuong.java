package com.cinema.model;

import java.time.LocalDateTime;

/**
 * Vé thường: không phụ thu, giá bằng đúng giá gốc của suất chiếu.
 */
public class VeThuong extends Ve {

    public VeThuong(int id, int suatChieuId, int khachHangId, String tenKhachHang,
                     String maGhe, LocalDateTime thoiGianDat, double giaVeGoc) {
        super(id, suatChieuId, khachHangId, tenKhachHang, maGhe, thoiGianDat, giaVeGoc);
    }

    @Override
    public double tinhGiaVe() {
        return giaVeGoc;
    }

    @Override
    public String moTaLoaiVe() {
        return "Vé Thường";
    }
}
