package com.cinema.view;

import com.cinema.controller.KhachHangController;
import com.cinema.controller.PhongChieuController;
import com.cinema.controller.SuatChieuController;
import com.cinema.controller.VeController;
import com.cinema.exception.NotFoundException;
import com.cinema.exception.SeatAlreadyBookedException;
import com.cinema.exception.ValidationException;
import com.cinema.model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Panel đặt vé: chọn suất chiếu -> xem thông tin phim + sơ đồ ghế trực quan
 * -> chọn khách hàng -> chọn GHẾ (loại vé được XÁC ĐỊNH TỰ ĐỘNG theo vị trí ghế,
 * không cho người dùng tự ý chọn sai loại) -> đặt vé.
 * <p>
 * Màu ghế phân biệt theo LOẠI (không phải trạng thái): xanh lá = Thường, vàng gold = VIP,
 * hồng = Đôi. Ghế đã đặt sẽ hiển thị xám và bị khóa. Ghế đang chọn viền xanh dương đậm.
 */
public class DatVePanel extends JPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy 'lúc' HH:mm");

    // Màu theo LOẠI GHẾ (không đổi theo trạng thái chọn/không chọn)
    private static final Color MAU_THUONG = new Color(76, 175, 80);   // xanh lá
    private static final Color MAU_VIP = new Color(255, 179, 0);       // vàng gold
    private static final Color MAU_DOI = new Color(233, 30, 99);       // hồng
    private static final Color MAU_DA_DAT = new Color(189, 189, 189);  // xám
    private static final Color VIEN_DANG_CHON = new Color(25, 55, 109); // viền xanh navy đậm khi đang chọn
    private static final Color MAU_MAN_HINH = new Color(33, 33, 33);

    private final VeController veController;
    private final SuatChieuController suatChieuController;
    private final PhongChieuController phongChieuController;
    private final KhachHangController khachHangController;

    private final JComboBox<SuatChieu> cbSuatChieu = new JComboBox<>();
    private final JComboBox<KhachHang> cbKhachHang = new JComboBox<>();
    private final JPanel panelSoDoGhe = new JPanel();

    private final JLabel lblTenPhimLon = new JLabel();
    private final JLabel lblChiTietSuat = new JLabel();

    private final JLabel lblGheDaChon = new JLabel("Chưa chọn ghế nào");
    private final JLabel lblLoaiVeDaChon = new JLabel("—");
    private final JLabel lblTongTien = new JLabel("0 đ");

    private DefaultTableModel tableModelVeThuc;
    private JTable tableVeThuc;
    private final JButton btnDatVe = AppTheme.nutChinh("✔  XÁC NHẬN ĐẶT VÉ");

    private String gheDangChon = null;
    private LoaiVe loaiVeDangChon = null;
    private JButton nutGheDangChon = null;
    private PhongChieu phongHienTai = null;

    private java.awt.event.ActionListener suatChieuListener;

    public DatVePanel(VeController veController, SuatChieuController suatChieuController,
                       PhongChieuController phongChieuController, KhachHangController khachHangController) {
        this.veController = veController;
        this.suatChieuController = suatChieuController;
        this.phongChieuController = phongChieuController;
        this.khachHangController = khachHangController;

        setLayout(new BorderLayout(0, 0));
        setBackground(AppTheme.MAU_NEN_NHE);

        add(taoThanhChonSuat(), BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setBorder(null);
        splitPane.setDividerSize(6);
        splitPane.setLeftComponent(taoKhuVucGheNgoi());
        splitPane.setRightComponent(taoKhuVucThongTinDatVe());
        splitPane.setResizeWeight(0.68);

        add(splitPane, BorderLayout.CENTER);

        lamMoiComboBox();
    }

    private JPanel taoThanhChonSuat() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(AppTheme.MAU_CHINH);
        outer.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel chonSuat = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        chonSuat.setOpaque(false);

        JLabel lblChon = new JLabel("Chọn suất chiếu:");
        lblChon.setForeground(Color.WHITE);
        lblChon.setFont(AppTheme.FONT_NUT);
        chonSuat.add(lblChon);

        cbSuatChieu.setPreferredSize(new Dimension(420, 30));
        chonSuat.add(cbSuatChieu);

        JButton btnLamMoi = AppTheme.nutPhu("⟳ Tải lại");
        btnLamMoi.addActionListener(e -> lamMoiComboBox());
        chonSuat.add(btnLamMoi);

        outer.add(chonSuat, BorderLayout.WEST);

        JPanel banner = new JPanel();
        banner.setOpaque(false);
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));

        lblTenPhimLon.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTenPhimLon.setForeground(Color.WHITE);
        lblTenPhimLon.setAlignmentX(Component.RIGHT_ALIGNMENT);

        lblChiTietSuat.setFont(AppTheme.FONT_THUONG);
        lblChiTietSuat.setForeground(new Color(220, 230, 245));
        lblChiTietSuat.setAlignmentX(Component.RIGHT_ALIGNMENT);

        banner.add(lblTenPhimLon);
        banner.add(lblChiTietSuat);
        outer.add(banner, BorderLayout.EAST);

        return outer;
    }

    private JPanel taoKhuVucGheNgoi() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setBackground(Color.WHITE);
        wrapper.setBorder(new EmptyBorder(20, 20, 20, 20));

        panelSoDoGhe.setLayout(new GridBagLayout());
        panelSoDoGhe.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(panelSoDoGhe);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        wrapper.add(scroll, BorderLayout.CENTER);

        wrapper.add(taoChuThichMau(), BorderLayout.SOUTH);

        return wrapper;
    }

    /** Chú thích màu theo LOẠI GHẾ, không phải theo trạng thái — vì giờ màu thể hiện loại vé. */
    private JPanel taoChuThichMau() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 8));
        legend.setBackground(Color.WHITE);
        legend.add(taoMucChuThich(MAU_THUONG, "Ghế Thường"));
        legend.add(taoMucChuThich(MAU_VIP, "Ghế VIP"));
        legend.add(taoMucChuThich(MAU_DOI, "Ghế Đôi"));
        legend.add(taoMucChuThich(MAU_DA_DAT, "Đã có người đặt"));
        return legend;
    }

    private JPanel taoMucChuThich(Color mau, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        item.setBackground(Color.WHITE);
        JPanel oMau = new JPanel();
        oMau.setPreferredSize(new Dimension(18, 18));
        oMau.setBackground(mau);
        oMau.setBorder(BorderFactory.createLineBorder(mau.darker()));
        item.add(oMau);
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppTheme.FONT_THUONG);
        item.add(lbl);
        return item;
    }

    private JPanel taoKhuVucThongTinDatVe() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(AppTheme.MAU_NEN_NHE);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        panel.add(taoTheThongTinDon());
        panel.add(Box.createVerticalStrut(16));
        panel.add(taoTheDanhSachVe());

        return panel;
    }

    private JPanel taoTheThongTinDon() {
        JPanel the = new JPanel();
        the.setLayout(new BoxLayout(the, BoxLayout.Y_AXIS));
        the.setBackground(Color.WHITE);
        the.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 224, 224)),
                new EmptyBorder(16, 16, 16, 16)));
        the.setAlignmentX(Component.LEFT_ALIGNMENT);

        the.add(AppTheme.taoTieuDe("🎟 Thông tin đặt vé"));

        the.add(taoDongForm("Khách hàng:", cbKhachHang));

        the.add(Box.createVerticalStrut(16));
        JSeparator sep = new JSeparator();
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        the.add(sep);
        the.add(Box.createVerticalStrut(12));

        lblGheDaChon.setFont(AppTheme.FONT_THUONG);
        lblGheDaChon.setAlignmentX(Component.LEFT_ALIGNMENT);
        the.add(lblGheDaChon);

        the.add(Box.createVerticalStrut(4));

        JPanel dongLoaiVe = new JPanel(new BorderLayout());
        dongLoaiVe.setBackground(Color.WHITE);
        dongLoaiVe.setAlignmentX(Component.LEFT_ALIGNMENT);
        dongLoaiVe.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JLabel lblNhanLoai = new JLabel("Loại vé (tự động theo ghế):");
        lblNhanLoai.setFont(AppTheme.FONT_THUONG);
        dongLoaiVe.add(lblNhanLoai, BorderLayout.WEST);
        lblLoaiVeDaChon.setFont(AppTheme.FONT_NUT);
        dongLoaiVe.add(lblLoaiVeDaChon, BorderLayout.EAST);
        the.add(dongLoaiVe);

        the.add(Box.createVerticalStrut(10));

        JPanel dongTong = new JPanel(new BorderLayout());
        dongTong.setBackground(Color.WHITE);
        dongTong.setAlignmentX(Component.LEFT_ALIGNMENT);
        dongTong.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        JLabel lblNhanTong = new JLabel("Tổng tiền:");
        lblNhanTong.setFont(AppTheme.FONT_NUT);
        dongTong.add(lblNhanTong, BorderLayout.WEST);
        lblTongTien.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTongTien.setForeground(AppTheme.MAU_THANH_CONG);
        dongTong.add(lblTongTien, BorderLayout.EAST);
        the.add(dongTong);

        the.add(Box.createVerticalStrut(14));

        btnDatVe.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDatVe.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnDatVe.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnDatVe.addActionListener(e -> {
            btnDatVe.setEnabled(false);
            try {
                datVe();
            } finally {
                btnDatVe.setEnabled(true);
            }
        });
        the.add(btnDatVe);

        return the;
    }

    private JPanel taoDongForm(String nhan, JComponent field) {
        JPanel dong = new JPanel(new BorderLayout(0, 4));
        dong.setBackground(Color.WHITE);
        dong.setAlignmentX(Component.LEFT_ALIGNMENT);
        dong.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        JLabel lbl = new JLabel(nhan);
        lbl.setFont(AppTheme.FONT_THUONG);
        dong.add(lbl, BorderLayout.NORTH);
        dong.add(field, BorderLayout.CENTER);
        return dong;
    }

    private JPanel taoTheDanhSachVe() {
        JPanel the = new JPanel(new BorderLayout(0, 8));
        the.setBackground(Color.WHITE);
        the.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 224, 224)),
                new EmptyBorder(16, 16, 16, 16)));
        the.setAlignmentX(Component.LEFT_ALIGNMENT);

        the.add(AppTheme.taoTieuDe("📋 Vé đã đặt cho suất này"), BorderLayout.NORTH);
        the.add(new JScrollPane(taoBangVe()), BorderLayout.CENTER);

        JButton btnHuyVe = AppTheme.nutXoa("Hủy vé đã chọn");
        btnHuyVe.addActionListener(e -> huyVe());
        the.add(btnHuyVe, BorderLayout.SOUTH);

        return the;
    }

    private JTable taoBangVe() {
        tableModelVeThuc = new DefaultTableModel(new Object[]{"Ghế", "Loại vé", "Khách hàng", "Giá vé"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tableVeThuc = new JTable(tableModelVeThuc);
        AppTheme.apDungStyleBang(tableVeThuc);
        return tableVeThuc;
    }

    public void lamMoiComboBox() {
        if (suatChieuListener != null) {
            cbSuatChieu.removeActionListener(suatChieuListener);
        }

        Object dangChonTruoc = cbSuatChieu.getSelectedItem();
        cbSuatChieu.removeAllItems();

        java.time.LocalDateTime bayGio = java.time.LocalDateTime.now();
        List<SuatChieu> danhSachMoi = suatChieuController.danhSach();
        for (SuatChieu s : danhSachMoi) {
            if (s.getThoiGianBatDau().isAfter(bayGio)) {
                cbSuatChieu.addItem(s);
            }
        }

        if (dangChonTruoc instanceof SuatChieu) {
            int idCu = ((SuatChieu) dangChonTruoc).getId();
            for (int i = 0; i < cbSuatChieu.getItemCount(); i++) {
                if (cbSuatChieu.getItemAt(i).getId() == idCu) {
                    cbSuatChieu.setSelectedIndex(i);
                    break;
                }
            }
        }

        cbKhachHang.removeAllItems();
        for (KhachHang k : khachHangController.danhSach()) cbKhachHang.addItem(k);

        if (suatChieuListener == null) {
            suatChieuListener = e -> veSoDoGhe();
        }
        cbSuatChieu.addActionListener(suatChieuListener);

        veSoDoGhe();
    }

    private void veSoDoGhe() {
        panelSoDoGhe.removeAll();
        gheDangChon = null;
        loaiVeDangChon = null;
        nutGheDangChon = null;
        capNhatNhanGheDaChon();

        SuatChieu suatChieu = (SuatChieu) cbSuatChieu.getSelectedItem();

        if (suatChieu == null) {
            lblTenPhimLon.setText("Chưa có suất chiếu nào sắp tới");
            lblChiTietSuat.setText("Vui lòng thêm suất chiếu ở tab \"Suất chiếu\" trước");
            JLabel thongBao = new JLabel("Không có suất chiếu nào để hiển thị sơ đồ ghế.");
            thongBao.setFont(AppTheme.FONT_THUONG);
            panelSoDoGhe.add(thongBao);
            panelSoDoGhe.revalidate();
            panelSoDoGhe.repaint();
            taiDanhSachVe(null);
            btnDatVe.setEnabled(false);
            return;
        }
        btnDatVe.setEnabled(true);

        lblTenPhimLon.setText(suatChieu.getTenPhim());
        lblChiTietSuat.setText(suatChieu.getTenPhong() + "  •  " + suatChieu.getThoiGianBatDau().format(FMT));

        PhongChieu phong;
        try {
            phong = phongChieuController.danhSach().stream()
                    .filter(p -> p.getId() == suatChieu.getPhongId())
                    .findFirst().orElse(null);
        } catch (Exception e) {
            phong = null;
        }
        phongHienTai = phong;
        if (phong == null) {
            JLabel loi = new JLabel("Không tìm thấy thông tin phòng chiếu.");
            loi.setForeground(AppTheme.MAU_NGUY_HIEM);
            panelSoDoGhe.add(loi);
            panelSoDoGhe.revalidate();
            panelSoDoGhe.repaint();
            return;
        }

        List<Ve> veDaDat = veController.danhSachTheoSuatChieu(suatChieu.getId());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = phong.getSoCot() + 1;
        JLabel manHinh = new JLabel("M À N   H Ì N H", SwingConstants.CENTER);
        manHinh.setOpaque(true);
        manHinh.setBackground(MAU_MAN_HINH);
        manHinh.setForeground(Color.WHITE);
        manHinh.setFont(new Font("SansSerif", Font.BOLD, 12));
        manHinh.setPreferredSize(new Dimension(phong.getSoCot() * 38, 26));
        panelSoDoGhe.add(manHinh, gbc);
        gbc.gridwidth = 1;

        for (int hang = 0; hang < phong.getSoHang(); hang++) {
            char hangChar = (char) ('A' + hang);
            LoaiVe loaiCuaHang = phong.xacDinhLoaiVeTheoHang(hang);

            gbc.gridx = 0;
            gbc.gridy = hang + 2;
            JLabel nhanHang = new JLabel(String.valueOf(hangChar), SwingConstants.CENTER);
            nhanHang.setFont(AppTheme.FONT_NUT);
            nhanHang.setPreferredSize(new Dimension(20, 30));
            panelSoDoGhe.add(nhanHang, gbc);

            for (int cot = 1; cot <= phong.getSoCot(); cot++) {
                String maGhe = "" + hangChar + cot;
                boolean daDat = veDaDat.stream().anyMatch(v -> v.getMaGhe().equalsIgnoreCase(maGhe));

                JButton btnGhe = taoNutGhe(maGhe, loaiCuaHang, daDat);

                gbc.gridx = cot;
                gbc.gridy = hang + 2;
                panelSoDoGhe.add(btnGhe, gbc);
            }
        }

        panelSoDoGhe.revalidate();
        panelSoDoGhe.repaint();

        taiDanhSachVe(suatChieu.getId());
        capNhatTongTien();
    }

    /** Tạo một nút ghế với màu thể hiện LOẠI ghế (Thường/VIP/Đôi), không phải trạng thái. */
    private JButton taoNutGhe(String maGhe, LoaiVe loaiVe, boolean daDat) {
        Color mauLoai = layMauTheoLoai(loaiVe);

        JButton btnGhe = new JButton(maGhe);
        btnGhe.setMargin(new Insets(1, 1, 1, 1));
        btnGhe.setPreferredSize(new Dimension(36, 30));
        btnGhe.setFont(new Font("SansSerif", Font.PLAIN, 10));
        btnGhe.setFocusPainted(false);
        btnGhe.setOpaque(true);
        btnGhe.setBackground(daDat ? MAU_DA_DAT : mauLoai);
        btnGhe.setForeground(daDat ? new Color(117, 117, 117) : Color.WHITE);
        btnGhe.setEnabled(!daDat);
        btnGhe.setBorder(BorderFactory.createLineBorder(daDat ? MAU_DA_DAT.darker() : mauLoai.darker(), 1));
        btnGhe.setToolTipText(daDat
                ? "Ghế " + maGhe + " (" + loaiVe.getNhan() + ") — đã có người đặt"
                : "Ghế " + maGhe + " (" + loaiVe.getNhan() + ") — bấm để chọn");

        if (!daDat) {
            btnGhe.addActionListener(e -> chonGhe(maGhe, loaiVe, btnGhe));
            btnGhe.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (btnGhe != nutGheDangChon) {
                        btnGhe.setBackground(mauLoai.darker());
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (btnGhe != nutGheDangChon) {
                        btnGhe.setBackground(mauLoai);
                    }
                }
            });
        }
        return btnGhe;
    }

    private Color layMauTheoLoai(LoaiVe loaiVe) {
        switch (loaiVe) {
            case VIP:
                return MAU_VIP;
            case DOI:
                return MAU_DOI;
            case THUONG:
            default:
                return MAU_THUONG;
        }
    }

    private void chonGhe(String maGhe, LoaiVe loaiVe, JButton btnGhe) {
        // Bỏ viền chọn của ghế trước đó (nếu có), trả về màu gốc theo loại của nó
        if (nutGheDangChon != null && loaiVeDangChon != null) {
            Color mauCu = layMauTheoLoai(loaiVeDangChon);
            nutGheDangChon.setBackground(mauCu);
            nutGheDangChon.setBorder(BorderFactory.createLineBorder(mauCu.darker(), 1));
        }

        gheDangChon = maGhe;
        loaiVeDangChon = loaiVe;
        nutGheDangChon = btnGhe;

        // Ghế đang chọn: giữ nguyên màu loại ghế nhưng thêm viền đậm để phân biệt rõ đang được chọn
        btnGhe.setBorder(BorderFactory.createLineBorder(VIEN_DANG_CHON, 3));

        capNhatNhanGheDaChon();
        capNhatTongTien();
    }

    private void capNhatNhanGheDaChon() {
        lblGheDaChon.setText(gheDangChon == null ? "Chưa chọn ghế nào" : "Ghế đã chọn: " + gheDangChon);
        lblLoaiVeDaChon.setText(loaiVeDangChon == null ? "—" : loaiVeDangChon.getNhan());
        lblLoaiVeDaChon.setForeground(loaiVeDangChon == null ? Color.BLACK : layMauTheoLoai(loaiVeDangChon).darker());
    }

    private void capNhatTongTien() {
        SuatChieu suatChieu = (SuatChieu) cbSuatChieu.getSelectedItem();
        if (suatChieu != null && loaiVeDangChon != null && gheDangChon != null) {
            Ve veTam = VeFactory.taoVe(loaiVeDangChon, 0, 0, 0, "", "TAM", java.time.LocalDateTime.now(), suatChieu.getGiaVeGoc());
            lblTongTien.setText(AppTheme.dinhDangTien(veTam.tinhGiaVe()));
        } else {
            lblTongTien.setText("0 đ");
        }
    }

    private void taiDanhSachVe(Integer suatChieuId) {
        if (tableModelVeThuc == null) return;
        tableModelVeThuc.setRowCount(0);
        if (suatChieuId == null) return;
        for (Ve v : veController.danhSachTheoSuatChieu(suatChieuId)) {
            tableModelVeThuc.addRow(new Object[]{v.getMaGhe(), v.moTaLoaiVe(),
                    v.getTenKhachHang(), AppTheme.dinhDangTien(v.tinhGiaVe())});
        }
    }

    private void datVe() {
        SuatChieu suatChieu = (SuatChieu) cbSuatChieu.getSelectedItem();
        KhachHang khachHang = (KhachHang) cbKhachHang.getSelectedItem();

        if (suatChieu == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn suất chiếu", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (khachHang == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn khách hàng (thêm khách hàng ở tab Khách hàng trước nếu chưa có)",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (gheDangChon == null || loaiVeDangChon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một ghế trên sơ đồ", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Loại vé được truyền vào ĐÚNG BẰNG loại đã xác định tự động theo vị trí ghế
            // (loaiVeDangChon), không phải do người dùng tự chọn tùy tiện — đảm bảo
            // dữ liệu ghế và loại vé luôn nhất quán với nhau.
            Ve ve = veController.datVe(suatChieu.getId(), khachHang.getId(), gheDangChon, loaiVeDangChon);
            hienThiHoaDon(ve, suatChieu);
            gheDangChon = null;
            loaiVeDangChon = null;
            nutGheDangChon = null;
            veSoDoGhe();
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
        } catch (SeatAlreadyBookedException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage() + "\n\nSơ đồ ghế sẽ được làm mới.",
                    "Ghế vừa được đặt bởi người khác", JOptionPane.ERROR_MESSAGE);
            veSoDoGhe();
        } catch (NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không tìm thấy", JOptionPane.ERROR_MESSAGE);
            lamMoiComboBox();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi không xác định: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hienThiHoaDon(Ve ve, SuatChieu suatChieu) {
        String noiDung = "╔══════════════════════════╗\n"
                + "         VÉ XEM PHIM\n"
                + "╚══════════════════════════╝\n\n"
                + "Mã vé:        #" + ve.getId() + "\n"
                + "Phim:         " + suatChieu.getTenPhim() + "\n"
                + "Phòng chiếu:  " + suatChieu.getTenPhong() + "\n"
                + "Suất chiếu:   " + suatChieu.getThoiGianBatDau().format(FMT) + "\n"
                + "Ghế:          " + ve.getMaGhe() + "\n"
                + "Loại vé:      " + ve.moTaLoaiVe() + "\n"
                + "Khách hàng:   " + ve.getTenKhachHang() + "\n"
                + "Giá vé:       " + AppTheme.dinhDangTien(ve.tinhGiaVe()) + "\n\n"
                + "Cảm ơn quý khách và chúc xem phim vui vẻ!";

        JTextArea txtHoaDon = new JTextArea(noiDung);
        txtHoaDon.setEditable(false);
        txtHoaDon.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtHoaDon.setBackground(AppTheme.MAU_NEN_NHE);
        txtHoaDon.setForeground(Color.BLACK);
        txtHoaDon.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JOptionPane.showMessageDialog(this, new JScrollPane(txtHoaDon),
                "🎉 Đặt vé thành công", JOptionPane.INFORMATION_MESSAGE);
    }

    private void huyVe() {
        if (tableVeThuc == null) return;
        int row = tableVeThuc.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một vé trong bảng để hủy");
            return;
        }
        SuatChieu suatChieu = (SuatChieu) cbSuatChieu.getSelectedItem();
        if (suatChieu == null) return;

        String maGhe = (String) tableModelVeThuc.getValueAt(row, 0);
        List<Ve> danhSach = veController.danhSachTheoSuatChieu(suatChieu.getId());
        Ve veCanHuy = danhSach.stream().filter(v -> v.getMaGhe().equals(maGhe)).findFirst().orElse(null);
        if (veCanHuy == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy vé tương ứng, danh sách có thể đã thay đổi. Đang làm mới...");
            veSoDoGhe();
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn hủy vé ghế " + maGhe + " không?",
                "Xác nhận hủy vé", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            veController.huyVe(veCanHuy.getId());
            JOptionPane.showMessageDialog(this, "Đã hủy vé ghế " + maGhe + " thành công!");
            veSoDoGhe();
        } catch (NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không tìm thấy", JOptionPane.ERROR_MESSAGE);
            veSoDoGhe();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi không xác định: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
