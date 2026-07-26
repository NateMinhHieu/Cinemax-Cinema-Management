package com.cinema.model;

import java.time.LocalDateTime;

/**
 * Vé đôi (Sweetbox): tính giá gấp đôi vé thường nhưng có ưu đãi 10% cho cặp đôi.
 * Ví dụ khác cho tính đa hình: công thức tính giá hoàn toàn khác VeThuong/VeVip.
 */
public class VeDoi extends Ve {
    private static final double HE_SO_DOI = 2.0;
    private static final double GIAM_GIA = 0.10; // giảm 10%

    public VeDoi(int id, int suatChieuId, int khachHangId, String tenKhachHang,
                 String maGhe, LocalDateTime thoiGianDat, double giaVeGoc) {
        super(id, suatChieuId, khachHangId, tenKhachHang, maGhe, thoiGianDat, giaVeGoc);
    }

    @Override
    public double tinhGiaVe() {
        return giaVeGoc * HE_SO_DOI * (1 - GIAM_GIA);
    }

    @Override
    public String moTaLoaiVe() {
        return "Vé Đôi (Sweetbox)";
    }
}
