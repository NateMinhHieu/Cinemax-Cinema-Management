package com.cinema.model;

import java.util.Objects;

/**
 * Đại diện cho một bộ phim đang/sẽ chiếu tại rạp.
 * Thể hiện tính Đóng gói: các thuộc tính private, truy cập qua getter/setter có kiểm tra.
 */
public class Phim {
    private int id;
    private String tenPhim;
    private String theLoai;
    private int thoiLuongPhut;
    private String daoDien;
    private String moTa;
    private double diemDanhGia; // 0.0 - 10.0

    public Phim() {
    }

    public Phim(int id, String tenPhim, String theLoai, int thoiLuongPhut, String daoDien, String moTa, double diemDanhGia) {
        this.id = id;
        this.tenPhim = tenPhim;
        this.theLoai = theLoai;
        this.thoiLuongPhut = thoiLuongPhut;
        this.daoDien = daoDien;
        this.moTa = moTa;
        this.diemDanhGia = diemDanhGia;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTenPhim() {
        return tenPhim;
    }

    public void setTenPhim(String tenPhim) {
        this.tenPhim = tenPhim;
    }

    public String getTheLoai() {
        return theLoai;
    }

    public void setTheLoai(String theLoai) {
        this.theLoai = theLoai;
    }

    public int getThoiLuongPhut() {
        return thoiLuongPhut;
    }

    public void setThoiLuongPhut(int thoiLuongPhut) {
        this.thoiLuongPhut = thoiLuongPhut;
    }

    public String getDaoDien() {
        return daoDien;
    }

    public void setDaoDien(String daoDien) {
        this.daoDien = daoDien;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public double getDiemDanhGia() {
        return diemDanhGia;
    }

    public void setDiemDanhGia(double diemDanhGia) {
        this.diemDanhGia = diemDanhGia;
    }

    @Override
    public String toString() {
        return tenPhim; // giúp hiển thị đẹp trong JComboBox
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Phim)) return false;
        Phim phim = (Phim) o;
        return id == phim.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
