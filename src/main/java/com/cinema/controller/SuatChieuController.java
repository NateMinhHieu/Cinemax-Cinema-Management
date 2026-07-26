package com.cinema.controller;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.SuatChieu;
import com.cinema.service.SuatChieuService;

import java.util.List;

public class SuatChieuController {

    private final SuatChieuService suatChieuService;

    public SuatChieuController(SuatChieuService suatChieuService) {
        this.suatChieuService = suatChieuService;
    }

    public SuatChieu themSuatChieu(SuatChieu s) throws ValidationException {
        return suatChieuService.themSuatChieu(s);
    }

    public void suaSuatChieu(SuatChieu s) throws ValidationException, NotFoundException {
        suatChieuService.suaSuatChieu(s);
    }

    public void xoaSuatChieu(int id) throws NotFoundException {
        suatChieuService.xoaSuatChieu(id);
    }

    public List<SuatChieu> danhSach() {
        return suatChieuService.danhSachTatCa();
    }

    public List<SuatChieu> theoPhim(int phimId) {
        return suatChieuService.theoPhim(phimId);
    }
}
