package com.cinema.service.impl;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.SuatChieu;
import com.cinema.repository.SuatChieuRepository;
import com.cinema.service.SuatChieuService;

import java.util.List;

public class SuatChieuServiceImpl implements SuatChieuService {

    private final SuatChieuRepository suatChieuRepository;

    public SuatChieuServiceImpl(SuatChieuRepository suatChieuRepository) {
        this.suatChieuRepository = suatChieuRepository;
    }

    @Override
    public SuatChieu themSuatChieu(SuatChieu s) throws ValidationException {
        validate(s);
        return suatChieuRepository.save(s);
    }

    @Override
    public void suaSuatChieu(SuatChieu s) throws ValidationException, NotFoundException {
        validate(s);
        suatChieuRepository.update(s);
    }

    @Override
    public void xoaSuatChieu(int id) throws NotFoundException {
        suatChieuRepository.deleteById(id);
    }

    @Override
    public SuatChieu timTheoId(int id) throws NotFoundException {
        return suatChieuRepository.findById(id);
    }

    @Override
    public List<SuatChieu> danhSachTatCa() {
        return suatChieuRepository.findAll();
    }

    @Override
    public List<SuatChieu> theoPhim(int phimId) {
        return suatChieuRepository.findByPhimId(phimId);
    }

    private void validate(SuatChieu s) throws ValidationException {
        if (s.getThoiGianBatDau() == null) {
            throw new ValidationException("Vui lòng chọn thời gian bắt đầu suất chiếu");
        }
        if (s.getGiaVeGoc() <= 0) {
            throw new ValidationException("Giá vé gốc phải lớn hơn 0");
        }
        if (s.getGiaVeGoc() > 5_000_000) {
            throw new ValidationException("Giá vé gốc không hợp lý (tối đa 5.000.000 đ)");
        }
        if (s.getThoiGianBatDau().isBefore(java.time.LocalDateTime.now().minusMinutes(1))) {
            throw new ValidationException("Không thể tạo suất chiếu ở thời điểm đã qua trong quá khứ");
        }
    }
}
