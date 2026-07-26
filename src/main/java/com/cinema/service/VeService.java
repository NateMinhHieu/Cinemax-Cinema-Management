package com.cinema.service;

import com.cinema.exception.NotFoundException;
import com.cinema.exception.SeatAlreadyBookedException;
import com.cinema.exception.ValidationException;
import com.cinema.model.LoaiVe;
import com.cinema.model.Ve;

import java.time.LocalDate;
import java.util.List;

public interface VeService {
    /**
     * Đặt vé mới. Kiểm tra ghế hợp lệ (nằm trong phòng chiếu) và chưa bị đặt trước khi lưu.
     */
    Ve datVe(int suatChieuId, int khachHangId, String maGhe, LoaiVe loaiVe)
            throws ValidationException, NotFoundException, SeatAlreadyBookedException;

    void huyVe(int veId) throws NotFoundException;

    List<Ve> danhSachTheoSuatChieu(int suatChieuId);

    List<Ve> danhSachTatCa();

    double tongDoanhThu();

    double doanhThuTheoPhim(int phimId);

    double doanhThuTheoPhimTrongKhoang(int phimId, LocalDate tuNgay, LocalDate denNgay);

    double tongDoanhThuTrongKhoang(LocalDate tuNgay, LocalDate denNgay);

    int demVeTrongKhoang(LocalDate tuNgay, LocalDate denNgay);
}
