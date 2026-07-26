package com.cinema.service;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.KhachHang;

import java.util.List;

public interface KhachHangService {
    KhachHang themKhachHang(KhachHang kh) throws ValidationException;

    void suaKhachHang(KhachHang kh) throws ValidationException, NotFoundException;

    void xoaKhachHang(int id) throws NotFoundException;

    KhachHang timTheoId(int id) throws NotFoundException;

    List<KhachHang> danhSachTatCa();

    List<KhachHang> timTheoTen(String tuKhoa);
}
