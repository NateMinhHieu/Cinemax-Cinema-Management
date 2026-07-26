package com.cinema.controller;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.PhongChieu;
import com.cinema.service.PhongChieuService;

import java.util.List;

public class PhongChieuController {

    private final PhongChieuService phongChieuService;

    public PhongChieuController(PhongChieuService phongChieuService) {
        this.phongChieuService = phongChieuService;
    }

    public PhongChieu themPhong(PhongChieu phong) throws ValidationException {
        return phongChieuService.themPhong(phong);
    }

    public void suaPhong(PhongChieu phong) throws ValidationException, NotFoundException {
        phongChieuService.suaPhong(phong);
    }

    public void xoaPhong(int id) throws NotFoundException {
        phongChieuService.xoaPhong(id);
    }

    public List<PhongChieu> danhSach() {
        return phongChieuService.danhSachTatCa();
    }
}
