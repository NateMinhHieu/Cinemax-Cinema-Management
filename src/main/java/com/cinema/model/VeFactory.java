package com.cinema.model;

import java.time.LocalDateTime;

/**
 * FACTORY PATTERN: tập trung logic khởi tạo các loại Ve khác nhau vào một nơi duy nhất.
 * Phần còn lại của chương trình (service, controller) chỉ cần gọi VeFactory.taoVe(...)
 * mà không cần biết chi tiết lớp con nào đang được tạo ra -> giảm sự phụ thuộc,
 * dễ mở rộng thêm loại vé mới sau này (chỉ cần sửa trong Factory).
 */
public class VeFactory {

    private VeFactory() {
        // utility class, không cho phép khởi tạo
    }

    public static Ve taoVe(LoaiVe loaiVe, int id, int suatChieuId, int khachHangId,
                            String tenKhachHang, String maGhe, LocalDateTime thoiGianDat, double giaVeGoc) {
        switch (loaiVe) {
            case VIP:
                return new VeVip(id, suatChieuId, khachHangId, tenKhachHang, maGhe, thoiGianDat, giaVeGoc);
            case DOI:
                return new VeDoi(id, suatChieuId, khachHangId, tenKhachHang, maGhe, thoiGianDat, giaVeGoc);
            case THUONG:
            default:
                return new VeThuong(id, suatChieuId, khachHangId, tenKhachHang, maGhe, thoiGianDat, giaVeGoc);
        }
    }

    /**
     * Xác định loại vé (enum) từ một đối tượng Ve đã có, dùng khi đọc dữ liệu từ DB
     * (DB lưu tên lớp dạng String, cần map ngược lại về LoaiVe để hiển thị/lọc).
     */
    public static LoaiVe xacDinhLoai(Ve ve) {
        if (ve instanceof VeVip) return LoaiVe.VIP;
        if (ve instanceof VeDoi) return LoaiVe.DOI;
        return LoaiVe.THUONG;
    }
}
