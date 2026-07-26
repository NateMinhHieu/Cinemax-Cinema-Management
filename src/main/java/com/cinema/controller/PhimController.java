package com.cinema.controller;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.Phim;
import com.cinema.service.PhimService;

import java.util.List;

/**
 * Controller đứng giữa View và Service: nhận yêu cầu từ giao diện,
 * gọi service xử lý nghiệp vụ, trả kết quả lại cho View.
 * Giúp lớp View (JFrame/JPanel) không gọi trực tiếp Service/Repository.
 */
public class PhimController {

    private final PhimService phimService;

    public PhimController(PhimService phimService) {
        this.phimService = phimService;
    }

    public Phim themPhim(Phim phim) throws ValidationException {
        return phimService.themPhim(phim);
    }

    public void suaPhim(Phim phim) throws ValidationException, NotFoundException {
        phimService.suaPhim(phim);
    }

    public void xoaPhim(int id) throws NotFoundException {
        phimService.xoaPhim(id);
    }

    public List<Phim> danhSach() {
        return phimService.danhSachTatCa();
    }

    public List<Phim> tim(String tuKhoa) {
        return phimService.timTheoTen(tuKhoa);
    }
}
