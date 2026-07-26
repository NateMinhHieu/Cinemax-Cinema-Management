package com.cinema.controller;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.SeatAlreadyBookedException;
import com.cinema.exception.ValidationException;
import com.cinema.model.LoaiVe;
import com.cinema.model.Ve;
import com.cinema.service.VeService;

import java.time.LocalDate;
import java.util.List;

public class VeController {

    private final VeService veService;

    public VeController(VeService veService) {
        this.veService = veService;
    }

    public Ve datVe(int suatChieuId, int khachHangId, String maGhe, LoaiVe loaiVe)
            throws ValidationException, NotFoundException, SeatAlreadyBookedException {
        return veService.datVe(suatChieuId, khachHangId, maGhe, loaiVe);
    }

    public void huyVe(int veId) throws NotFoundException {
        veService.huyVe(veId);
    }

    public List<Ve> danhSachTheoSuatChieu(int suatChieuId) {
        return veService.danhSachTheoSuatChieu(suatChieuId);
    }

    public List<Ve> danhSachTatCa() {
        return veService.danhSachTatCa();
    }

    public double tongDoanhThu() {
        return veService.tongDoanhThu();
    }

    public double doanhThuTheoPhim(int phimId) {
        return veService.doanhThuTheoPhim(phimId);
    }

    public double doanhThuTheoPhimTrongKhoang(int phimId, LocalDate tuNgay, LocalDate denNgay) {
        return veService.doanhThuTheoPhimTrongKhoang(phimId, tuNgay, denNgay);
    }

    public double tongDoanhThuTrongKhoang(LocalDate tuNgay, LocalDate denNgay) {
        return veService.tongDoanhThuTrongKhoang(tuNgay, denNgay);
    }

    public int demVeTrongKhoang(LocalDate tuNgay, LocalDate denNgay) {
        return veService.demVeTrongKhoang(tuNgay, denNgay);
    }
}
