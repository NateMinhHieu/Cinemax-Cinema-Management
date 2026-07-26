package com.cinema.service.impl;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.Phim;
import com.cinema.repository.PhimRepository;
import com.cinema.service.PhimService;

import java.util.List;

public class PhimServiceImpl implements PhimService {

    private final PhimRepository phimRepository;

    public PhimServiceImpl(PhimRepository phimRepository) {
        this.phimRepository = phimRepository;
    }

    @Override
    public Phim themPhim(Phim phim) throws ValidationException {
        validate(phim);
        return phimRepository.save(phim);
    }

    @Override
    public void suaPhim(Phim phim) throws ValidationException, NotFoundException {
        validate(phim);
        phimRepository.update(phim);
    }

    @Override
    public void xoaPhim(int id) throws NotFoundException {
        phimRepository.deleteById(id);
    }

    @Override
    public Phim timTheoId(int id) throws NotFoundException {
        return phimRepository.findById(id);
    }

    @Override
    public List<Phim> danhSachTatCa() {
        return phimRepository.findAll();
    }

    @Override
    public List<Phim> timTheoTen(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
            return phimRepository.findAll();
        }
        return phimRepository.timTheoTen(tuKhoa.trim());
    }

    private void validate(Phim phim) throws ValidationException {
        if (phim.getTenPhim() == null || phim.getTenPhim().trim().isEmpty()) {
            throw new ValidationException("Tên phim không được để trống");
        }
        if (phim.getTenPhim().trim().length() > 150) {
            throw new ValidationException("Tên phim quá dài (tối đa 150 ký tự)");
        }
        if (phim.getThoiLuongPhut() <= 0) {
            throw new ValidationException("Thời lượng phim phải lớn hơn 0 phút");
        }
        if (phim.getThoiLuongPhut() > 600) {
            throw new ValidationException("Thời lượng phim không hợp lệ (tối đa 600 phút = 10 giờ)");
        }
        if (phim.getDiemDanhGia() < 0 || phim.getDiemDanhGia() > 10) {
            throw new ValidationException("Điểm đánh giá phải trong khoảng 0 - 10");
        }
        if (phim.getMoTa() != null && phim.getMoTa().length() > 2000) {
            throw new ValidationException("Mô tả quá dài (tối đa 2000 ký tự)");
        }
    }
}
