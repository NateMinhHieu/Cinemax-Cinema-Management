package com.cinema.repository;

import com.cinema.model.KhachHang;

import java.util.List;

public interface KhachHangRepository extends Repository<KhachHang, Integer> {
    List<KhachHang> timTheoTen(String tuKhoa);
}
