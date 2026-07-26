package com.cinema.service.impl;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.SeatAlreadyBookedException;
import com.cinema.exception.ValidationException;
import com.cinema.model.*;
import com.cinema.repository.KhachHangRepository;
import com.cinema.repository.PhongChieuRepository;
import com.cinema.repository.SuatChieuRepository;
import com.cinema.repository.VeRepository;
import com.cinema.service.VeService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VeServiceImpl implements VeService {

    private static final Pattern MA_GHE_PATTERN = Pattern.compile("^([A-Za-z])(\\d+)$");

    private final VeRepository veRepository;
    private final SuatChieuRepository suatChieuRepository;
    private final PhongChieuRepository phongChieuRepository;
    private final KhachHangRepository khachHangRepository;

    public VeServiceImpl(VeRepository veRepository, SuatChieuRepository suatChieuRepository,
                          PhongChieuRepository phongChieuRepository, KhachHangRepository khachHangRepository) {
        this.veRepository = veRepository;
        this.suatChieuRepository = suatChieuRepository;
        this.phongChieuRepository = phongChieuRepository;
        this.khachHangRepository = khachHangRepository;
    }

    @Override
    public Ve datVe(int suatChieuId, int khachHangId, String maGhe, LoaiVe loaiVe)
            throws ValidationException, NotFoundException, SeatAlreadyBookedException {

        if (maGhe == null || maGhe.trim().isEmpty()) {
            throw new ValidationException("Vui lòng chọn mã ghế");
        }
        maGhe = maGhe.trim().toUpperCase();

        SuatChieu suatChieu = suatChieuRepository.findById(suatChieuId); // ném NotFoundException nếu sai
        PhongChieu phong = phongChieuRepository.findById(suatChieu.getPhongId());
        KhachHang khachHang = khachHangRepository.findById(khachHangId);

        if (suatChieu.getThoiGianBatDau().isBefore(LocalDateTime.now())) {
            throw new ValidationException("Suất chiếu này đã kết thúc, không thể đặt vé");
        }

        kiemTraMaGheHopLe(maGhe, phong);

        if (veRepository.daDatGhe(suatChieuId, maGhe)) {
            throw new SeatAlreadyBookedException("Ghế " + maGhe + " đã được đặt cho suất chiếu này");
        }

        Ve ve = VeFactory.taoVe(loaiVe, 0, suatChieuId, khachHangId, khachHang.getHoTen(),
                maGhe, LocalDateTime.now(), suatChieu.getGiaVeGoc());

        return veRepository.save(ve);
    }

    @Override
    public void huyVe(int veId) throws NotFoundException {
        veRepository.deleteById(veId);
    }

    @Override
    public List<Ve> danhSachTheoSuatChieu(int suatChieuId) {
        return veRepository.findBySuatChieuId(suatChieuId);
    }

    @Override
    public List<Ve> danhSachTatCa() {
        return veRepository.findAll();
    }

    @Override
    public double tongDoanhThu() {
        return veRepository.tongDoanhThu();
    }

    @Override
    public double doanhThuTheoPhim(int phimId) {
        return veRepository.doanhThuTheoPhim(phimId);
    }

    @Override
    public double doanhThuTheoPhimTrongKhoang(int phimId, LocalDate tuNgay, LocalDate denNgay) {
        return veRepository.doanhThuTheoPhimTrongKhoang(phimId, tuNgay, denNgay);
    }

    @Override
    public double tongDoanhThuTrongKhoang(LocalDate tuNgay, LocalDate denNgay) {
        return veRepository.tongDoanhThuTrongKhoang(tuNgay, denNgay);
    }

    @Override
    public int demVeTrongKhoang(LocalDate tuNgay, LocalDate denNgay) {
        return veRepository.demVeTrongKhoang(tuNgay, denNgay);
    }

    /**
     * Kiểm tra mã ghế đúng định dạng (VD: A1, B10) và nằm trong phạm vi hàng/cột của phòng chiếu.
     */
    private void kiemTraMaGheHopLe(String maGhe, PhongChieu phong) throws ValidationException {
        Matcher m = MA_GHE_PATTERN.matcher(maGhe);
        if (!m.matches()) {
            throw new ValidationException("Mã ghế không đúng định dạng (VD: A1, B10)");
        }
        char hangChar = Character.toUpperCase(m.group(1).charAt(0));
        int hangIndex = hangChar - 'A' + 1;
        int cot = Integer.parseInt(m.group(2));

        if (hangIndex > phong.getSoHang() || cot < 1 || cot > phong.getSoCot()) {
            throw new ValidationException(String.format(
                    "Ghế %s không tồn tại trong phòng %s (tối đa hàng %c, cột %d)",
                    maGhe, phong.getTenPhong(), (char) ('A' + phong.getSoHang() - 1), phong.getSoCot()));
        }
    }
}
