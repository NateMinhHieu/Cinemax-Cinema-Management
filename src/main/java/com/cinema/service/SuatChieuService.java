package com.cinema.service;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.SuatChieu;

import java.util.List;

public interface SuatChieuService {
    SuatChieu themSuatChieu(SuatChieu suatChieu) throws ValidationException;

    void suaSuatChieu(SuatChieu suatChieu) throws ValidationException, NotFoundException;

    void xoaSuatChieu(int id) throws NotFoundException;

    SuatChieu timTheoId(int id) throws NotFoundException;

    List<SuatChieu> danhSachTatCa();

    List<SuatChieu> theoPhim(int phimId);
}
