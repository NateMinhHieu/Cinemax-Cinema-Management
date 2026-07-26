package com.cinema.view;

import com.cinema.controller.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;

/**
 * Cửa sổ chính của ứng dụng: header thương hiệu, JMenuBar, JTabbedPane với các tab
 * quản lý Phim, Phòng chiếu, Suất chiếu, Khách hàng, Đặt vé, Thống kê, và thanh trạng thái.
 */
public class MainFrame extends JFrame {

    private final JLabel lblTrangThai = new JLabel();
    private final JLabel lblDongHo = new JLabel();
    private final VeController veController;
    private final PhimController phimController;

    public MainFrame(PhimController phimController, PhongChieuController phongChieuController,
                      SuatChieuController suatChieuController, KhachHangController khachHangController,
                      VeController veController) {
        super("CineMax — Hệ thống Quản lý Rạp Chiếu Phim");
        this.veController = veController;
        this.phimController = phimController;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 650));

        setJMenuBar(taoMenuBar());
        setLayout(new BorderLayout());

        add(taoHeader(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(AppTheme.FONT_NUT);
        tabbedPane.setBackground(AppTheme.MAU_NEN_NHE);

        PhimPanel phimPanel = new PhimPanel(phimController);
        PhongChieuPanel phongChieuPanel = new PhongChieuPanel(phongChieuController);
        SuatChieuPanel suatChieuPanel = new SuatChieuPanel(suatChieuController, phimController, phongChieuController);
        KhachHangPanel khachHangPanel = new KhachHangPanel(khachHangController);
        DatVePanel datVePanel = new DatVePanel(veController, suatChieuController, phongChieuController, khachHangController);
        ThongKePanel thongKePanel = new ThongKePanel(veController, phimController);

        tabbedPane.addTab("🎬  Phim", phimPanel);
        tabbedPane.addTab("🏠  Phòng chiếu", phongChieuPanel);
        tabbedPane.addTab("🕐  Suất chiếu", suatChieuPanel);
        tabbedPane.addTab("👤  Khách hàng", khachHangPanel);
        tabbedPane.addTab("🎟  Đặt vé", datVePanel);
        tabbedPane.addTab("📊  Thống kê", thongKePanel);

        // QUAN TRỌNG: nối callback để các panel phụ thuộc (SuatChieuPanel, DatVePanel) tự làm mới
        // NGAY LẬP TỨC khi dữ liệu gốc (Phim/Phòng chiếu/Khách hàng/Suất chiếu) thay đổi —
        // không phụ thuộc vào việc người dùng có chuyển tab hay không. Đây là cơ chế
        // "realtime update" thực sự, khác với addChangeListener bên dưới (vốn chỉ chạy
        // khi người dùng CHUYỂN SANG tab đó, không chạy nếu họ đang đứng yên ở tab đó).
        phimPanel.setOnDuLieuThayDoi(() -> {
            suatChieuPanel.lamMoiComboBox();
            datVePanel.lamMoiComboBox();
            capNhatThanhTrangThai();
        });
        phongChieuPanel.setOnDuLieuThayDoi(() -> {
            suatChieuPanel.lamMoiComboBox();
            datVePanel.lamMoiComboBox();
        });
        suatChieuPanel.setOnDuLieuThayDoi(() -> {
            datVePanel.lamMoiComboBox();
            capNhatThanhTrangThai();
        });
        khachHangPanel.setOnDuLieuThayDoi(datVePanel::lamMoiComboBox);

        // Khi chuyển tab: tự động tải lại dữ liệu liên quan + cập nhật thanh trạng thái
        // (vẫn giữ lại như một lớp bảo hiểm bổ sung, phòng trường hợp dữ liệu bị thay đổi
        // từ nguồn khác ngoài các panel này, ví dụ import dữ liệu trong tương lai)
        tabbedPane.addChangeListener(e -> {
            Component selected = tabbedPane.getSelectedComponent();
            if (selected == suatChieuPanel) {
                suatChieuPanel.lamMoiComboBox();
            } else if (selected == datVePanel) {
                datVePanel.lamMoiComboBox();
            } else if (selected == thongKePanel) {
                thongKePanel.taiDuLieu();
            }
            capNhatThanhTrangThai();
        });

        add(tabbedPane, BorderLayout.CENTER);
        add(taoThanhTrangThai(), BorderLayout.SOUTH);

        capNhatThanhTrangThai();
        capNhatDongHo();

        // Tự động cập nhật đồng hồ trên thanh trạng thái mỗi giây, giống phần mềm quản lý thực tế
        Timer dongHo = new Timer(1000, e -> capNhatDongHo());
        dongHo.start();
    }

    /** Thanh header trên cùng: logo/tên rạp + khẩu hiệu, tạo cảm giác thương hiệu chuyên nghiệp. */
    private JPanel taoHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.MAU_CHINH);
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel lblLogo = new JLabel("🎬 CineMax");
        lblLogo.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblLogo.setForeground(Color.WHITE);
        header.add(lblLogo, BorderLayout.WEST);

        JLabel lblKhauHieu = new JLabel("Hệ thống Quản lý Rạp Chiếu Phim");
        lblKhauHieu.setFont(AppTheme.FONT_THUONG);
        lblKhauHieu.setForeground(new Color(210, 225, 245));
        header.add(lblKhauHieu, BorderLayout.EAST);

        return header;
    }

    /** Thanh trạng thái dưới cùng: đồng hồ thời gian thực + số liệu tổng quan nhanh. */
    private JPanel taoThanhTrangThai() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(238, 238, 238));
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)),
                new EmptyBorder(6, 16, 6, 16)));

        lblTrangThai.setFont(AppTheme.FONT_THUONG);
        lblTrangThai.setForeground(new Color(90, 90, 90));
        statusBar.add(lblTrangThai, BorderLayout.WEST);

        lblDongHo.setFont(AppTheme.FONT_THUONG);
        lblDongHo.setForeground(new Color(90, 90, 90));
        statusBar.add(lblDongHo, BorderLayout.EAST);

        return statusBar;
    }

    private void capNhatThanhTrangThai() {
        try {
            int soPhim = phimController.danhSach().size();
            int soVe = veController.danhSachTatCa().size();
            double doanhThu = veController.tongDoanhThu();
            lblTrangThai.setText(String.format("📁 %d phim đang quản lý   •   🎟 %d vé đã bán   •   💰 Doanh thu: %s",
                    soPhim, soVe, AppTheme.dinhDangTien(doanhThu)));
        } catch (Exception e) {
            lblTrangThai.setText("Sẵn sàng.");
        }
    }

    private void capNhatDongHo() {
        lblDongHo.setText(java.time.LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy  -  HH:mm:ss")) + "  🕐");
    }

    private JMenuBar taoMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuHeThong = new JMenu("Hệ thống");
        JMenuItem itemThoat = new JMenuItem("Thoát");
        itemThoat.addActionListener(e -> System.exit(0));
        menuHeThong.add(itemThoat);

        JMenu menuTroGiup = new JMenu("Trợ giúp");
        JMenuItem itemGioiThieu = new JMenuItem("Giới thiệu");
        itemGioiThieu.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "🎬 CineMax — Hệ thống Quản lý Rạp Chiếu Phim\n\n" +
                        "Bài tập lớn môn Lập trình Hướng đối tượng (Java)\n" +
                        "Công nghệ: Java Swing + SQLite (JDBC)\n" +
                        "Kiến trúc: MVC (Model - View - Controller)",
                "Giới thiệu", JOptionPane.INFORMATION_MESSAGE));
        menuTroGiup.add(itemGioiThieu);

        menuBar.add(menuHeThong);
        menuBar.add(menuTroGiup);
        return menuBar;
    }
}
