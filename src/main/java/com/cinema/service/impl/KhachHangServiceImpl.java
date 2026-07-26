package com.cinema.service.impl;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.KhachHang;
import com.cinema.repository.KhachHangRepository;
import com.cinema.service.KhachHangService;

import java.util.List;
import java.util.regex.Pattern;

public class KhachHangServiceImpl implements KhachHangService {

    private static final Pattern SDT_PATTERN = Pattern.compile("^0\\d{9}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");

    private final KhachHangRepository khachHangRepository;

    public KhachHangServiceImpl(KhachHangRepository khachHangRepository) {
        this.khachHangRepository = khachHangRepository;
    }

    @Override
    public KhachHang themKhachHang(KhachHang kh) throws ValidationException {
        validate(kh);
        kiemTraTrungSoDienThoai(kh, null);
        return khachHangRepository.save(kh);
    }

    @Override
    public void suaKhachHang(KhachHang kh) throws ValidationException, NotFoundException {
        validate(kh);
        kiemTraTrungSoDienThoai(kh, kh.getId());
        khachHangRepository.update(kh);
    }

    @Override
    public void xoaKhachHang(int id) throws NotFoundException {
        khachHangRepository.deleteById(id);
    }

    @Override
    public KhachHang timTheoId(int id) throws NotFoundException {
        return khachHangRepository.findById(id);
    }

    @Override
    public List<KhachHang> danhSachTatCa() {
        return khachHangRepository.findAll();
    }

    @Override
    public List<KhachHang> timTheoTen(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
            return khachHangRepository.findAll();
        }
        return khachHangRepository.timTheoTen(tuKhoa.trim());
    }

    private void validate(KhachHang kh) throws ValidationException {
        if (kh.getHoTen() == null || kh.getHoTen().trim().isEmpty()) {
            throw new ValidationException("Họ tên khách hàng không được để trống");
        }
        if (kh.getHoTen().trim().length() > 100) {
            throw new ValidationException("Họ tên quá dài (tối đa 100 ký tự)");
        }
        if (kh.getSoDienThoai() != null && !kh.getSoDienThoai().isEmpty()
                && !SDT_PATTERN.matcher(kh.getSoDienThoai()).matches()) {
            throw new ValidationException("Số điện thoại không hợp lệ (phải có 10 số, bắt đầu bằng 0)");
        }
        if (kh.getEmail() != null && !kh.getEmail().isEmpty()
                && !EMAIL_PATTERN.matcher(kh.getEmail()).matches()) {
            throw new ValidationException("Email không đúng định dạng");
        }
    }

    /**
     * Kiểm tra số điện thoại không bị trùng với khách hàng khác đã tồn tại
     * (idBoQua: id của chính khách hàng đang sửa, để không tự so trùng với chính mình).
     */
    private void kiemTraTrungSoDienThoai(KhachHang kh, Integer idBoQua) throws ValidationException {
        if (kh.getSoDienThoai() == null || kh.getSoDienThoai().trim().isEmpty()) {
            return;
        }
        for (KhachHang k : khachHangRepository.findAll()) {
            boolean laChinhMinh = idBoQua != null && k.getId() == idBoQua;
            if (!laChinhMinh && kh.getSoDienThoai().equals(k.getSoDienThoai())) {
                throw new ValidationException("Số điện thoại này đã được đăng ký cho khách hàng \"" + k.getHoTen() + "\"");
            }
        }
    }
}
