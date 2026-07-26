package com.cinema.model;

/**
 * Đại diện cho một phòng chiếu trong rạp.
 * <p>
 * Mỗi phòng quy định RÕ loại ghế theo từng hàng (giống rạp thật: hàng đầu là ghế Thường,
 * hàng giữa là ghế VIP vị trí đẹp, hàng cuối là ghế Đôi/Sweetbox). Nhờ đó loại vé của
 * một ghế được XÁC ĐỊNH TỰ ĐỘNG theo vị trí, người dùng không thể tự ý gán sai loại vé
 * cho một ghế (ví dụ chọn ghế hàng A nhưng lại tính tiền theo giá VIP).
 */
public class PhongChieu {
    private int id;
    private String tenPhong;
    private int soHang;   // số hàng ghế, ví dụ 8 (hàng A -> hàng thứ soHang)
    private int soCot;    // số cột ghế, ví dụ 10

    // Số hàng ĐẦU TIÊN (tính từ hàng A) thuộc từng loại ghế. Ví dụ soHangThuong=5 nghĩa là
    // hàng A,B,C,D,E là ghế Thường. Các hàng tiếp theo (nếu có) sẽ là VIP, rồi Đôi.
    private int soHangThuong;
    private int soHangVip;
    private int soHangDoi;

    public PhongChieu() {
    }

    public PhongChieu(int id, String tenPhong, int soHang, int soCot) {
        this.id = id;
        this.tenPhong = tenPhong;
        this.soHang = soHang;
        this.soCot = soCot;
        this.soHangThuong = soHang; // mặc định: toàn bộ là ghế Thường nếu chưa cấu hình
        this.soHangVip = 0;
        this.soHangDoi = 0;
    }

    public PhongChieu(int id, String tenPhong, int soHang, int soCot,
                       int soHangThuong, int soHangVip, int soHangDoi) {
        this.id = id;
        this.tenPhong = tenPhong;
        this.soHang = soHang;
        this.soCot = soCot;
        this.soHangThuong = soHangThuong;
        this.soHangVip = soHangVip;
        this.soHangDoi = soHangDoi;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTenPhong() {
        return tenPhong;
    }

    public void setTenPhong(String tenPhong) {
        this.tenPhong = tenPhong;
    }

    public int getSoHang() {
        return soHang;
    }

    public void setSoHang(int soHang) {
        this.soHang = soHang;
    }

    public int getSoCot() {
        return soCot;
    }

    public void setSoCot(int soCot) {
        this.soCot = soCot;
    }

    public int getSoHangThuong() {
        return soHangThuong;
    }

    public void setSoHangThuong(int soHangThuong) {
        this.soHangThuong = soHangThuong;
    }

    public int getSoHangVip() {
        return soHangVip;
    }

    public void setSoHangVip(int soHangVip) {
        this.soHangVip = soHangVip;
    }

    public int getSoHangDoi() {
        return soHangDoi;
    }

    public void setSoHangDoi(int soHangDoi) {
        this.soHangDoi = soHangDoi;
    }

    public int getTongSoGhe() {
        return soHang * soCot;
    }

    /**
     * Xác định loại vé (Thường/VIP/Đôi) của một hàng ghế dựa vào cấu hình phòng chiếu.
     * Đây là nơi DUY NHẤT quyết định loại ghế theo vị trí — đảm bảo tính nhất quán:
     * ghế ở đâu thì luôn thuộc loại đó, không thể chọn sai.
     *
     * @param chiSoHang chỉ số hàng, tính từ 0 (hàng A = 0, hàng B = 1, ...)
     */
    public LoaiVe xacDinhLoaiVeTheoHang(int chiSoHang) {
        if (chiSoHang < soHangThuong) {
            return LoaiVe.THUONG;
        } else if (chiSoHang < soHangThuong + soHangVip) {
            return LoaiVe.VIP;
        } else {
            return LoaiVe.DOI;
        }
    }

    @Override
    public String toString() {
        return tenPhong;
    }
}
