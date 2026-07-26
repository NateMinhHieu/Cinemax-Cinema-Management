package com.cinema;

import com.cinema.model.*;
import com.cinema.repository.*;
import com.cinema.repository.impl.*;
import com.cinema.service.*;
import com.cinema.service.impl.*;
import com.cinema.util.DatabaseConnection;

import java.time.LocalDateTime;

/**
 * Chương trình phụ: tự động sinh dữ liệu mẫu (phim, phòng, suất chiếu, khách hàng, vé)
 * để chạy demo/báo cáo nhanh, không cần tự tay nhập từng dòng qua giao diện.
 * <p>
 * Chạy độc lập với Main, KHÔNG mở giao diện Swing.
 * Cách chạy: java -cp "out:lib/sqlite-jdbc.jar" com.cinema.SeedData
 */
public class SeedData {

    public static void main(String[] args) throws Exception {
        DatabaseConnection.initSchema();

        PhimRepository phimRepo = new PhimRepositoryImpl();
        PhongChieuRepository phongRepo = new PhongChieuRepositoryImpl();
        SuatChieuRepository suatRepo = new SuatChieuRepositoryImpl();
        KhachHangRepository khRepo = new KhachHangRepositoryImpl();
        VeRepository veRepo = new VeRepositoryImpl();

        PhimService phimService = new PhimServiceImpl(phimRepo);
        PhongChieuService phongService = new PhongChieuServiceImpl(phongRepo);
        SuatChieuService suatService = new SuatChieuServiceImpl(suatRepo);
        KhachHangService khService = new KhachHangServiceImpl(khRepo);
        VeService veService = new VeServiceImpl(veRepo, suatRepo, phongRepo, khRepo);

        System.out.println("=== Bắt đầu sinh dữ liệu mẫu ===");

        // ---------- 1. PHIM (10 phim) ----------
        Phim[] phims = new Phim[]{
                phimMoi("Avengers: Endgame", "Hành động", 181, "Anthony Russo, Joe Russo",
                        "Cuộc chiến cuối cùng của các Avengers chống lại Thanos.", 8.9),
                phimMoi("Nhà Bà Nữ", "Tâm lý - Gia đình", 105, "Trấn Thành",
                        "Câu chuyện về mâu thuẫn mẹ chồng nàng dâu đầy cảm xúc.", 7.5),
                phimMoi("Spider-Man: No Way Home", "Hành động - Viễn tưởng", 148, "Jon Watts",
                        "Peter Parker đối mặt với đa vũ trụ khi danh tính bị lộ.", 9.0),
                phimMoi("Mai", "Tâm lý - Tình cảm", 131, "Trấn Thành",
                        "Câu chuyện tình yêu đầy trắc trở của cô gái tên Mai.", 7.8),
                phimMoi("Oppenheimer", "Lịch sử - Tiểu sử", 180, "Christopher Nolan",
                        "Câu chuyện về cha đẻ của bom nguyên tử.", 8.6),
                phimMoi("Lật Mặt 7", "Hài - Gia đình", 130, "Lý Hải",
                        "Phần mới nhất trong loạt phim ăn khách Lật Mặt.", 7.2),
                phimMoi("Kung Fu Panda 4", "Hoạt hình", 94, "Mike Mitchell",
                        "Po tiếp tục hành trình bảo vệ Thung lũng Hòa Bình.", 7.0),
                phimMoi("Dune: Part Two", "Viễn tưởng", 166, "Denis Villeneuve",
                        "Paul Atreides hợp lực với người Fremen để trả thù.", 8.7),
                phimMoi("Godzilla x Kong", "Hành động - Quái vật", 115, "Adam Wingard",
                        "Hai quái vật huyền thoại hợp sức chống lại mối đe dọa mới.", 7.3),
                phimMoi("Inside Out 2", "Hoạt hình", 96, "Kelsey Mann",
                        "Riley bước vào tuổi dậy thì với nhiều cảm xúc mới xuất hiện.", 8.2)
        };
        for (Phim p : phims) {
            phimService.themPhim(p);
        }
        System.out.println("Đã thêm " + phims.length + " phim.");

        // ---------- 2. PHÒNG CHIẾU (4 phòng, có phân loại ghế theo hàng) ----------
        PhongChieu[] phongs = new PhongChieu[]{
                // 8 hàng: 5 hàng Thường (A-E) + 3 hàng VIP (F-H)
                phongMoi("Phòng 1 - Standard", 8, 10, 5, 3, 0),
                phongMoi("Phòng 2 - Standard", 8, 10, 5, 3, 0),
                // Phòng VIP: toàn bộ 6 hàng đều là VIP
                phongMoi("Phòng 3 - VIP", 6, 8, 0, 6, 0),
                // Phòng IMAX: 6 hàng Thường + 3 hàng VIP + 1 hàng Đôi (hàng cuối, ghế sweetbox)
                phongMoi("Phòng 4 - IMAX", 10, 12, 6, 3, 1)
        };
        for (PhongChieu p : phongs) {
            phongService.themPhong(p);
        }
        System.out.println("Đã thêm " + phongs.length + " phòng chiếu.");

        // ---------- 3. SUẤT CHIẾU ----------
        // Mỗi phim có 2-3 suất chiếu, rải trong 3 ngày tới, ở các phòng khác nhau
        LocalDateTime baseTime = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
        int[] gioBatDau = {9, 13, 16, 19, 21};
        int demSuat = 0;
        for (int i = 0; i < phims.length; i++) {
            int soSuatChoPhimNay = 2 + (i % 2); // xen kẽ 2 hoặc 3 suất mỗi phim
            for (int j = 0; j < soSuatChoPhimNay; j++) {
                int ngay = j % 3;
                int gio = gioBatDau[(i + j) % gioBatDau.length];
                int phongIndex = (i + j) % phongs.length;
                double giaGoc = 60000 + (phongIndex == 2 ? 30000 : 0) + (phongIndex == 3 ? 50000 : 0); // VIP/IMAX đắt hơn

                SuatChieu s = new SuatChieu();
                s.setPhimId(phims[i].getId());
                s.setPhongId(phongs[phongIndex].getId());
                s.setThoiGianBatDau(baseTime.plusDays(ngay).withHour(gio).withMinute(0));
                s.setGiaVeGoc(giaGoc);
                suatService.themSuatChieu(s);
                demSuat++;
            }
        }
        System.out.println("Đã thêm " + demSuat + " suất chiếu.");

        // ---------- 4. KHÁCH HÀNG (12 khách) ----------
        String[][] khachHangData = {
                {"Nguyễn Văn An", "0901234567", "an.nguyen@email.com", "true"},
                {"Trần Thị Bích", "0912345678", "bich.tran@email.com", "true"},
                {"Lê Hoàng Cường", "0923456789", "cuong.le@email.com", "false"},
                {"Phạm Thị Dung", "0934567890", "dung.pham@email.com", "true"},
                {"Hoàng Văn Em", "0945678901", "em.hoang@email.com", "false"},
                {"Vũ Thị Phương", "0956789012", "phuong.vu@email.com", "false"},
                {"Đặng Văn Giang", "0967890123", "giang.dang@email.com", "true"},
                {"Bùi Thị Hoa", "0978901234", "hoa.bui@email.com", "false"},
                {"Đỗ Văn Inh", "0989012345", "inh.do@email.com", "false"},
                {"Ngô Thị Kim", "0990123456", "kim.ngo@email.com", "true"},
                {"Trịnh Văn Long", "0901122334", "long.trinh@email.com", "false"},
                {"Lý Thị Mai", "0912233445", "mai.ly@email.com", "true"}
        };
        KhachHang[] khachHangs = new KhachHang[khachHangData.length];
        for (int i = 0; i < khachHangData.length; i++) {
            KhachHang k = new KhachHang();
            k.setHoTen(khachHangData[i][0]);
            k.setSoDienThoai(khachHangData[i][1]);
            k.setEmail(khachHangData[i][2]);
            k.setThanhVien(Boolean.parseBoolean(khachHangData[i][3]));
            khachHangs[i] = khService.themKhachHang(k);
        }
        System.out.println("Đã thêm " + khachHangs.length + " khách hàng.");

        // ---------- 5. ĐẶT VÉ MẪU (đặt sẵn một số ghế cho vài suất chiếu đầu) ----------
        // Loại vé của mỗi ghế được XÁC ĐỊNH TỰ ĐỘNG theo vị trí (hàng) trong phòng chiếu,
        // đúng với quy tắc nghiệp vụ mới — không tự ý gán loại vé bất kỳ cho ghế bất kỳ.
        var danhSachSuat = suatService.danhSachTatCa();
        var danhSachPhong = phongService.danhSachTatCa();
        String[] gheDatSan = {"A1", "A2", "B3", "B4", "C5", "D1", "D2"};

        int demVe = 0;
        int soSuatDatVe = Math.min(5, danhSachSuat.size()); // đặt vé sẵn cho 5 suất chiếu đầu tiên
        for (int i = 0; i < soSuatDatVe; i++) {
            SuatChieu suat = danhSachSuat.get(i);
            PhongChieu phongCuaSuat = danhSachPhong.stream()
                    .filter(p -> p.getId() == suat.getPhongId())
                    .findFirst().orElse(null);
            if (phongCuaSuat == null) continue;

            int soVeDatChoSuatNay = 3 + (i % 3); // 3-5 vé mỗi suất
            for (int j = 0; j < soVeDatChoSuatNay && j < gheDatSan.length; j++) {
                String maGhe = gheDatSan[j];
                int chiSoHang = maGhe.charAt(0) - 'A';
                if (chiSoHang >= phongCuaSuat.getSoHang()) continue; // bỏ qua nếu phòng không đủ hàng

                try {
                    KhachHang kh = khachHangs[(i + j) % khachHangs.length];
                    LoaiVe loaiDungTheoGhe = phongCuaSuat.xacDinhLoaiVeTheoHang(chiSoHang);
                    veService.datVe(suat.getId(), kh.getId(), maGhe, loaiDungTheoGhe);
                    demVe++;
                } catch (Exception e) {
                    // bỏ qua nếu trùng ghế (không nên xảy ra vì dữ liệu sạch từ đầu)
                }
            }
        }
        System.out.println("Đã đặt " + demVe + " vé mẫu.");

        System.out.println("=== HOÀN TẤT SINH DỮ LIỆU MẪU ===");
        System.out.println("Tổng doanh thu ban đầu: " + String.format("%,.0f VNĐ", veService.tongDoanhThu()));
        System.out.println("Bây giờ bạn có thể chạy Main.java để mở giao diện và xem dữ liệu.");
    }

    private static Phim phimMoi(String ten, String theLoai, int thoiLuong, String daoDien, String moTa, double diem) {
        Phim p = new Phim();
        p.setTenPhim(ten);
        p.setTheLoai(theLoai);
        p.setThoiLuongPhut(thoiLuong);
        p.setDaoDien(daoDien);
        p.setMoTa(moTa);
        p.setDiemDanhGia(diem);
        return p;
    }

    private static PhongChieu phongMoi(String ten, int soHang, int soCot,
                                        int soHangThuong, int soHangVip, int soHangDoi) {
        PhongChieu p = new PhongChieu();
        p.setTenPhong(ten);
        p.setSoHang(soHang);
        p.setSoCot(soCot);
        p.setSoHangThuong(soHangThuong);
        p.setSoHangVip(soHangVip);
        p.setSoHangDoi(soHangDoi);
        return p;
    }
}
