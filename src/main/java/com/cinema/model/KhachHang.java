package com.cinema.model;

public class KhachHang {
    private int id;
    private String hoTen;
    private String soDienThoai;
    private String email;
    private boolean thanhVien; // là thành viên -> được giảm giá

    public KhachHang() {
    }

    public KhachHang(int id, String hoTen, String soDienThoai, String email, boolean thanhVien) {
        this.id = id;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.thanhVien = thanhVien;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isThanhVien() {
        return thanhVien;
    }

    public void setThanhVien(boolean thanhVien) {
        this.thanhVien = thanhVien;
    }

    @Override
    public String toString() {
        return hoTen + (thanhVien ? " (Thành viên)" : "");
    }
}
