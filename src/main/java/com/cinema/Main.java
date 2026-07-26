package com.cinema;

import com.cinema.controller.*;
import com.cinema.repository.*;
import com.cinema.repository.impl.*;
import com.cinema.service.*;
import com.cinema.service.impl.*;
import com.cinema.util.DatabaseConnection;
import com.cinema.view.MainFrame;

import javax.swing.*;

/**
 * Điểm khởi động chương trình.
 * Khởi tạo cơ sở dữ liệu, "wiring" các tầng Repository -> Service -> Controller,
 * rồi hiển thị giao diện chính (MainFrame).
 */
public class Main {
    public static void main(String[] args) {
        // Khởi tạo schema cơ sở dữ liệu SQLite (tạo bảng nếu chưa có)
        DatabaseConnection.initSchema();

        // Tầng Repository (JDBC/SQLite)
        PhimRepository phimRepository = new PhimRepositoryImpl();
        PhongChieuRepository phongChieuRepository = new PhongChieuRepositoryImpl();
        SuatChieuRepository suatChieuRepository = new SuatChieuRepositoryImpl();
        KhachHangRepository khachHangRepository = new KhachHangRepositoryImpl();
        VeRepository veRepository = new VeRepositoryImpl();

        // Tầng Service (nghiệp vụ + validate)
        PhimService phimService = new PhimServiceImpl(phimRepository);
        PhongChieuService phongChieuService = new PhongChieuServiceImpl(phongChieuRepository);
        SuatChieuService suatChieuService = new SuatChieuServiceImpl(suatChieuRepository);
        KhachHangService khachHangService = new KhachHangServiceImpl(khachHangRepository);
        VeService veService = new VeServiceImpl(veRepository, suatChieuRepository, phongChieuRepository, khachHangRepository);

        // Tầng Controller (cầu nối View <-> Service)
        PhimController phimController = new PhimController(phimService);
        PhongChieuController phongChieuController = new PhongChieuController(phongChieuService);
        SuatChieuController suatChieuController = new SuatChieuController(suatChieuService);
        KhachHangController khachHangController = new KhachHangController(khachHangService);
        VeController veController = new VeController(veService);

        // Giao diện Swing phải chạy trên Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            // CHỦ ĐỘNG KHÔNG dùng Look and Feel của hệ điều hành (Windows/macOS).
            // Lý do: L&F hệ thống (đặc biệt khi Windows bật Dark Mode) có thể trả về
            // nền tối cho JTextField/JComboBox trong khi Swing vẫn vẽ chữ màu mặc định,
            // gây ra hiện tượng "chữ trắng trên nền trắng" hoặc ngược lại, không kiểm soát được.
            // Dùng Metal (L&F gốc của Java) để đảm bảo màu sắc nhất quán trên mọi máy.
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.metal.MetalLookAndFeel");
            } catch (Exception ignored) {
                // Nếu vì lý do nào đó không set được thì dùng L&F mặc định của JVM
            }
            com.cinema.view.AppTheme.apDungMauMacDinhToanCuc();

            MainFrame frame = new MainFrame(phimController, phongChieuController,
                    suatChieuController, khachHangController, veController);
            frame.setVisible(true);
        });
    }
}
