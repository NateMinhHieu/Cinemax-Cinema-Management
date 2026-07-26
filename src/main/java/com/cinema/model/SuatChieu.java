package com.cinema.model;

import java.time.LocalDateTime;

/**
 * Đại diện cho một suất chiếu cụ thể: phim nào, chiếu ở phòng nào, vào lúc nào, giá vé gốc bao nhiêu.
 */
public class SuatChieu {
    private int id;
    private int phimId;
    private String tenPhim;      // denormalized để hiển thị nhanh lên bảng, không cần join
    private int phongId;
    private String tenPhong;
    private LocalDateTime thoiGianBatDau;
    private double giaVeGoc;

    public SuatChieu() {
    }

    public SuatChieu(int id, int phimId, String tenPhim, int phongId, String tenPhong,
                      LocalDateTime thoiGianBatDau, double giaVeGoc) {
        this.id = id;
        this.phimId = phimId;
        this.tenPhim = tenPhim;
        this.phongId = phongId;
        this.tenPhong = tenPhong;
        this.thoiGianBatDau = thoiGianBatDau;
        this.giaVeGoc = giaVeGoc;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPhimId() {
        return phimId;
    }

    public void setPhimId(int phimId) {
        this.phimId = phimId;
    }

    public String getTenPhim() {
        return tenPhim;
    }

    public void setTenPhim(String tenPhim) {
        this.tenPhim = tenPhim;
    }

    public int getPhongId() {
        return phongId;
    }

    public void setPhongId(int phongId) {
        this.phongId = phongId;
    }

    public String getTenPhong() {
        return tenPhong;
    }

    public void setTenPhong(String tenPhong) {
        this.tenPhong = tenPhong;
    }

    public LocalDateTime getThoiGianBatDau() {
        return thoiGianBatDau;
    }

    public void setThoiGianBatDau(LocalDateTime thoiGianBatDau) {
        this.thoiGianBatDau = thoiGianBatDau;
    }

    public double getGiaVeGoc() {
        return giaVeGoc;
    }

    public void setGiaVeGoc(double giaVeGoc) {
        this.giaVeGoc = giaVeGoc;
    }

    @Override
    public String toString() {
        return tenPhim + " - " + tenPhong + " - " + thoiGianBatDau;
    }
}
