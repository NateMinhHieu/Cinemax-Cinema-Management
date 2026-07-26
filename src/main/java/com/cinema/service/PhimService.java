package com.cinema.service;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.Phim;

import java.util.List;

public interface PhimService {
    Phim themPhim(Phim phim) throws ValidationException;

    void suaPhim(Phim phim) throws ValidationException, NotFoundException;

    void xoaPhim(int id) throws NotFoundException;

    Phim timTheoId(int id) throws NotFoundException;

    List<Phim> danhSachTatCa();

    List<Phim> timTheoTen(String tuKhoa);
}
