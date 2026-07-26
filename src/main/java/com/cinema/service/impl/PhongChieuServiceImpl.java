package com.cinema.service.impl;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.PhongChieu;
import com.cinema.repository.PhongChieuRepository;
import com.cinema.service.PhongChieuService;

import java.util.List;

public class PhongChieuServiceImpl implements PhongChieuService {

    private final PhongChieuRepository phongChieuRepository;

    public PhongChieuServiceImpl(PhongChieuRepository phongChieuRepository) {
        this.phongChieuRepository = phongChieuRepository;
    }

    @Override
    public PhongChieu themPhong(PhongChieu phong) throws ValidationException {
        validate(phong);
        return phongChieuRepository.save(phong);
    }

    @Override
    public void suaPhong(PhongChieu phong) throws ValidationException, NotFoundException {
        validate(phong);
        phongChieuRepository.update(phong);
    }

    @Override
    public void xoaPhong(int id) throws NotFoundException {
        phongChieuRepository.deleteById(id);
    }

    @Override
    public PhongChieu timTheoId(int id) throws NotFoundException {
        return phongChieuRepository.findById(id);
    }

    @Override
    public List<PhongChieu> danhSachTatCa() {
        return phongChieuRepository.findAll();
    }

    private void validate(PhongChieu phong) throws ValidationException {
        if (phong.getTenPhong() == null || phong.getTenPhong().trim().isEmpty()) {
            throw new ValidationException("Tên phòng chiếu không được để trống");
        }
        if (phong.getTenPhong().trim().length() > 100) {
            throw new ValidationException("Tên phòng chiếu quá dài (tối đa 100 ký tự)");
        }
        if (phong.getSoHang() <= 0 || phong.getSoCot() <= 0) {
            throw new ValidationException("Số hàng và số cột ghế phải lớn hơn 0");
        }
        if (phong.getSoHang() > 26) {
            throw new ValidationException("Số hàng tối đa là 26 (tương ứng ký tự A-Z)");
        }
        if (phong.getSoCot() > 40) {
            throw new ValidationException("Số cột tối đa là 40 ghế/hàng (giới hạn hợp lý cho một phòng chiếu)");
        }
        if (phong.getTongSoGhe() > 600) {
            throw new ValidationException("Tổng số ghế trong phòng không được vượt quá 600 ghế");
        }
        if (phong.getSoHangThuong() < 0 || phong.getSoHangVip() < 0 || phong.getSoHangDoi() < 0) {
            throw new ValidationException("Số hàng của mỗi loại ghế không được âm");
        }
        int tongHangDaPhanLoai = phong.getSoHangThuong() + phong.getSoHangVip() + phong.getSoHangDoi();
        if (tongHangDaPhanLoai != phong.getSoHang()) {
            throw new ValidationException(String.format(
                    "Tổng số hàng đã phân loại (Thường %d + VIP %d + Đôi %d = %d hàng) phải khớp đúng với tổng số hàng của phòng (%d hàng)",
                    phong.getSoHangThuong(), phong.getSoHangVip(), phong.getSoHangDoi(), tongHangDaPhanLoai, phong.getSoHang()));
        }
    }
}
