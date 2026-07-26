package com.cinema.controller;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.KhachHang;
import com.cinema.service.KhachHangService;

import java.util.List;

public class KhachHangController {

    private final KhachHangService khachHangService;

    public KhachHangController(KhachHangService khachHangService) {
        this.khachHangService = khachHangService;
    }

    public KhachHang themKhachHang(KhachHang kh) throws ValidationException {
        return khachHangService.themKhachHang(kh);
    }

    public void suaKhachHang(KhachHang kh) throws ValidationException, NotFoundException {
        khachHangService.suaKhachHang(kh);
    }

    public void xoaKhachHang(int id) throws NotFoundException {
        khachHangService.xoaKhachHang(id);
    }

    public List<KhachHang> danhSach() {
        return khachHangService.danhSachTatCa();
    }

    public List<KhachHang> tim(String tuKhoa) {
        return khachHangService.timTheoTen(tuKhoa);
    }
}
