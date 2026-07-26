package com.cinema.model;

import java.time.LocalDateTime;

/**
 * Lớp trừu tượng đại diện cho một vé xem phim.
 * <p>
 * Đây là nơi thể hiện:
 * - TRỪU TƯỢNG: không thể tạo trực tiếp đối tượng Ve, phải tạo qua lớp con cụ thể
 *   (VeThuong, VeVip, VeVIPPlus...).
 * - ĐA HÌNH: phương thức tinhGiaVe() và moTaLoaiVe() được mỗi lớp con override
 *   theo cách riêng, khi gọi thông qua tham chiếu Ve, Java sẽ tự chọn đúng
 *   phiên bản của lớp con thực sự tại runtime.
 */
public abstract class Ve {
    protected int id;
    protected int suatChieuId;
    protected int khachHangId;
    protected String tenKhachHang; // denormalized để hiển thị
    protected String maGhe;        // ví dụ "A1", "B5"
    protected LocalDateTime thoiGianDat;
    protected double giaVeGoc;     // giá gốc của suất chiếu, dùng để tính giá cuối

    protected Ve(int id, int suatChieuId, int khachHangId, String tenKhachHang,
                 String maGhe, LocalDateTime thoiGianDat, double giaVeGoc) {
        this.id = id;
        this.suatChieuId = suatChieuId;
        this.khachHangId = khachHangId;
        this.tenKhachHang = tenKhachHang;
        this.maGhe = maGhe;
        this.thoiGianDat = thoiGianDat;
        this.giaVeGoc = giaVeGoc;
    }

    /**
     * Tính giá vé cuối cùng sau khi áp dụng phụ phí/giảm giá theo từng loại vé.
     * Mỗi loại vé cụ thể (VeThuong, VeVip...) sẽ override phương thức này.
     */
    public abstract double tinhGiaVe();

    /**
     * Mô tả loại vé, dùng để hiển thị lên bảng (JTable) hoặc hóa đơn.
     */
    public abstract String moTaLoaiVe();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSuatChieuId() {
        return suatChieuId;
    }

    public void setSuatChieuId(int suatChieuId) {
        this.suatChieuId = suatChieuId;
    }

    public int getKhachHangId() {
        return khachHangId;
    }

    public void setKhachHangId(int khachHangId) {
        this.khachHangId = khachHangId;
    }

    public String getTenKhachHang() {
        return tenKhachHang;
    }

    public void setTenKhachHang(String tenKhachHang) {
        this.tenKhachHang = tenKhachHang;
    }

    public String getMaGhe() {
        return maGhe;
    }

    public void setMaGhe(String maGhe) {
        this.maGhe = maGhe;
    }

    public LocalDateTime getThoiGianDat() {
        return thoiGianDat;
    }

    public void setThoiGianDat(LocalDateTime thoiGianDat) {
        this.thoiGianDat = thoiGianDat;
    }

    public double getGiaVeGoc() {
        return giaVeGoc;
    }

    public void setGiaVeGoc(double giaVeGoc) {
        this.giaVeGoc = giaVeGoc;
    }
}
