package com.cinema.repository;

import com.cinema.model.Ve;

import java.time.LocalDate;
import java.util.List;

public interface VeRepository extends Repository<Ve, Integer> {
    List<Ve> findBySuatChieuId(int suatChieuId);

    /**
     * Kiểm tra một ghế trong một suất chiếu đã được đặt hay chưa.
     */
    boolean daDatGhe(int suatChieuId, String maGhe);

    /**
     * Thống kê doanh thu: tổng tiền của tất cả vé đã bán, có thể lọc theo phim.
     */
    double tongDoanhThu();

    double doanhThuTheoPhim(int phimId);

    /**
     * Doanh thu theo phim, chỉ tính các vé thuộc suất chiếu có ngày chiếu (không phải
     * ngày đặt vé) nằm trong khoảng [tuNgay, denNgay] (bao gồm cả 2 đầu mút).
     */
    double doanhThuTheoPhimTrongKhoang(int phimId, LocalDate tuNgay, LocalDate denNgay);

    /**
     * Tổng doanh thu trong khoảng ngày chiếu [tuNgay, denNgay] (bao gồm cả 2 đầu mút).
     */
    double tongDoanhThuTrongKhoang(LocalDate tuNgay, LocalDate denNgay);

    /**
     * Số lượng vé đã bán trong khoảng ngày chiếu [tuNgay, denNgay] (bao gồm cả 2 đầu mút).
     */
    int demVeTrongKhoang(LocalDate tuNgay, LocalDate denNgay);
}
