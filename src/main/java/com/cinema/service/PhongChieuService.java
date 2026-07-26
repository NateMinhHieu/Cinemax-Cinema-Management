package com.cinema.service;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.PhongChieu;

import java.util.List;

public interface PhongChieuService {
    PhongChieu themPhong(PhongChieu phong) throws ValidationException;

    void suaPhong(PhongChieu phong) throws ValidationException, NotFoundException;

    void xoaPhong(int id) throws NotFoundException;

    PhongChieu timTheoId(int id) throws NotFoundException;

    List<PhongChieu> danhSachTatCa();
}
