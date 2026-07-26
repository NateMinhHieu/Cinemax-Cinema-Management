package com.cinema.view;

import com.cinema.controller.PhimController;
import com.cinema.controller.VeController;
import com.cinema.model.Phim;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Panel thống kê doanh thu, có bộ lọc theo khoảng ngày CHIẾU PHIM (không phải ngày đặt vé)
 * và chức năng xuất báo cáo ra file CSV (mở trực tiếp được bằng Excel).
 */
public class ThongKePanel extends JPanel {

    private static final DateTimeFormatter FMT_NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final VeController veController;
    private final PhimController phimController;

    private final JLabel lblTongDoanhThu = new JLabel();
    private final JLabel lblTongVeBan = new JLabel();
    private final JLabel lblDoanhThuTrungBinh = new JLabel();
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtTuNgay = new JTextField(10);
    private final JTextField txtDenNgay = new JTextField(10);
    private final JLabel lblKhoangDangXem = new JLabel();

    private List<Object[]> duLieuHienTai = List.of();

    public ThongKePanel(VeController veController, PhimController phimController) {
        this.veController = veController;
        this.phimController = phimController;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setBackground(AppTheme.MAU_NEN_NHE);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(AppTheme.MAU_NEN_NHE);
        top.add(taoThanhBoLoc());
        top.add(Box.createVerticalStrut(10));
        top.add(taoTheTongQuan());
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"Phim", "", "Doanh thu"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        AppTheme.apDungStyleBang(table);

        JPanel centerPanel = new JPanel(new BorderLayout(4, 4));
        centerPanel.setBackground(AppTheme.MAU_NEN_NHE);
        JPanel tieuDeVaXuat = new JPanel(new BorderLayout());
        tieuDeVaXuat.setBackground(AppTheme.MAU_NEN_NHE);
        tieuDeVaXuat.add(AppTheme.taoTieuDe("Doanh thu theo phim (sắp xếp giảm dần)"), BorderLayout.WEST);
        JButton btnXuatCsv = AppTheme.nutChinh("⬇ Xuất báo cáo (CSV/Excel)");
        btnXuatCsv.addActionListener(e -> xuatBaoCaoCsv());
        JPanel wrapBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        wrapBtn.setBackground(AppTheme.MAU_NEN_NHE);
        wrapBtn.add(btnXuatCsv);
        tieuDeVaXuat.add(wrapBtn, BorderLayout.EAST);
        centerPanel.add(tieuDeVaXuat, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        LocalDate homNay = LocalDate.now();
        txtTuNgay.setText(homNay.withDayOfMonth(1).format(FMT_NGAY));
        txtDenNgay.setText(homNay.withDayOfMonth(homNay.lengthOfMonth()).format(FMT_NGAY));

        taiDuLieu();
    }

    private JPanel taoThanhBoLoc() {
        JPanel the = new JPanel();
        the.setLayout(new BoxLayout(the, BoxLayout.Y_AXIS));
        the.setBackground(Color.WHITE);
        the.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 224, 224)),
                new EmptyBorder(12, 16, 12, 16)));

        JPanel hang1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        hang1.setBackground(Color.WHITE);
        hang1.add(new JLabel("📅 Từ ngày:"));
        hang1.add(txtTuNgay);
        hang1.add(new JLabel("Đến ngày:"));
        hang1.add(txtDenNgay);

        JButton btnXemThongKe = AppTheme.nutChinh("Xem thống kê");
        btnXemThongKe.addActionListener(e -> taiDuLieu());
        hang1.add(btnXemThongKe);

        the.add(hang1);

        JPanel hang2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        hang2.setBackground(Color.WHITE);
        hang2.add(new JLabel("Xem nhanh:"));

        JButton btnHomNay = AppTheme.nutPhu("Hôm nay");
        btnHomNay.addActionListener(e -> datKhoangNgay(LocalDate.now(), LocalDate.now()));
        hang2.add(btnHomNay);

        JButton btn7Ngay = AppTheme.nutPhu("7 ngày qua");
        btn7Ngay.addActionListener(e -> datKhoangNgay(LocalDate.now().minusDays(6), LocalDate.now()));
        hang2.add(btn7Ngay);

        JButton btnThangNay = AppTheme.nutPhu("Tháng này");
        btnThangNay.addActionListener(e -> {
            LocalDate homNay = LocalDate.now();
            datKhoangNgay(homNay.withDayOfMonth(1), homNay.withDayOfMonth(homNay.lengthOfMonth()));
        });
        hang2.add(btnThangNay);

        JButton btnTatCa = AppTheme.nutPhu("Toàn thời gian");
        btnTatCa.addActionListener(e -> datKhoangNgay(LocalDate.of(2000, 1, 1), LocalDate.of(2100, 12, 31)));
        hang2.add(btnTatCa);

        the.add(hang2);

        lblKhoangDangXem.setFont(AppTheme.FONT_THUONG);
        lblKhoangDangXem.setForeground(Color.GRAY);
        the.add(lblKhoangDangXem);

        return the;
    }

    private void datKhoangNgay(LocalDate tu, LocalDate den) {
        txtTuNgay.setText(tu.format(FMT_NGAY));
        txtDenNgay.setText(den.format(FMT_NGAY));
        taiDuLieu();
    }

    private JPanel taoTheTongQuan() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 12, 0));
        panel.setBackground(AppTheme.MAU_NEN_NHE);

        panel.add(taoThe(lblTongDoanhThu, "Doanh thu (trong khoảng đã chọn)", AppTheme.MAU_THANH_CONG));
        panel.add(taoThe(lblTongVeBan, "Số vé đã bán", AppTheme.MAU_NHAN));
        panel.add(taoThe(lblDoanhThuTrungBinh, "Doanh thu TB / vé", AppTheme.MAU_CANH_BAO));

        return panel;
    }

    private JPanel taoThe(JLabel giaTriLabel, String tieuDe, Color mau) {
        JPanel the = new JPanel();
        the.setLayout(new BoxLayout(the, BoxLayout.Y_AXIS));
        the.setBackground(Color.WHITE);
        the.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, mau),
                new EmptyBorder(12, 16, 12, 16)));

        JLabel lblTieuDe = new JLabel(tieuDe);
        lblTieuDe.setFont(AppTheme.FONT_THUONG);
        lblTieuDe.setForeground(Color.GRAY);
        lblTieuDe.setAlignmentX(Component.LEFT_ALIGNMENT);

        giaTriLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        giaTriLabel.setForeground(mau);
        giaTriLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        the.add(lblTieuDe);
        the.add(Box.createVerticalStrut(6));
        the.add(giaTriLabel);
        return the;
    }

    public void taiDuLieu() {
        LocalDate tuNgay, denNgay;
        try {
            tuNgay = LocalDate.parse(txtTuNgay.getText().trim(), FMT_NGAY);
            denNgay = LocalDate.parse(txtDenNgay.getText().trim(), FMT_NGAY);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Ngày không đúng định dạng dd/MM/yyyy (VD: 01/07/2026)",
                    "Lỗi định dạng ngày", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (denNgay.isBefore(tuNgay)) {
            JOptionPane.showMessageDialog(this,
                    "\"Đến ngày\" phải sau hoặc bằng \"Từ ngày\"",
                    "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        lblKhoangDangXem.setText("Đang xem thống kê từ " + tuNgay.format(FMT_NGAY) + " đến " + denNgay.format(FMT_NGAY)
                + " (tính theo ngày CHIẾU phim, không phải ngày đặt vé)");

        double tongDoanhThu = veController.tongDoanhThuTrongKhoang(tuNgay, denNgay);
        int tongVeBan = veController.demVeTrongKhoang(tuNgay, denNgay);
        double trungBinh = tongVeBan > 0 ? tongDoanhThu / tongVeBan : 0;

        lblTongDoanhThu.setText(AppTheme.dinhDangTien(tongDoanhThu));
        lblTongVeBan.setText(tongVeBan + " vé");
        lblDoanhThuTrungBinh.setText(AppTheme.dinhDangTien(trungBinh));

        tableModel.setRowCount(0);
        List<Phim> danhSachPhim = phimController.danhSach();

        List<Object[]> ketQua = danhSachPhim.stream()
                .map(p -> {
                    double doanhThu = veController.doanhThuTheoPhimTrongKhoang(p.getId(), tuNgay, denNgay);
                    return new Object[]{p.getTenPhim(), doanhThu};
                })
                .filter(row -> (double) row[1] > 0)
                .sorted(Comparator.comparingDouble((Object[] row) -> (double) row[1]).reversed())
                .collect(Collectors.toList());

        duLieuHienTai = ketQua;

        for (Object[] row : ketQua) {
            String tenPhim = (String) row[0];
            double doanhThu = (double) row[1];
            tableModel.addRow(new Object[]{tenPhim, "", AppTheme.dinhDangTien(doanhThu)});
        }

        if (ketQua.isEmpty()) {
            tableModel.addRow(new Object[]{"(Không có vé nào được bán trong khoảng thời gian này)", "", ""});
        }
    }

    private void xuatBaoCaoCsv() {
        if (duLieuHienTai.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Không có dữ liệu để xuất trong khoảng thời gian đã chọn.",
                    "Không có dữ liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        String tenFileGoiY = "BaoCaoDoanhThu_" + txtTuNgay.getText().replace("/", "-")
                + "_den_" + txtDenNgay.getText().replace("/", "-") + ".csv";
        fileChooser.setSelectedFile(new File(tenFileGoiY));
        fileChooser.setDialogTitle("Chọn nơi lưu báo cáo CSV");

        int ketQua = fileChooser.showSaveDialog(this);
        if (ketQua != JFileChooser.APPROVE_OPTION) return;

        File file = fileChooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        // Dùng dấu chấm phẩy (;) làm dấu phân tách thay vì dấu phẩy (,) — đây là chuẩn CSV
        // mà Excel bản tiếng Việt/Châu Âu tự nhận diện đúng. Lý do: dấu phẩy (,) trong các
        // ngôn ngữ này được dùng làm dấu thập phân, nên Excel sẽ hiểu nhầm số "1,500,000"
        // là nhiều cột số thay vì một số nguyên nếu dùng dấu phẩy làm phân tách cột.
        final String SEP = ";";

        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            // BOM UTF-8 giúp Excel nhận đúng encoding, hiển thị đúng tiếng Việt có dấu
            writer.write('\uFEFF');

            // ===== KHỐI TIÊU ĐỀ BÁO CÁO =====
            writer.write("BÁO CÁO DOANH THU RẠP CHIẾU PHIM - CINEMAX\n");
            writer.write("\n");
            writer.write("Khoảng thời gian" + SEP + tuGachNoi(txtTuNgay.getText()) + " đến " + tuGachNoi(txtDenNgay.getText()) + "\n");
            writer.write("Ngày xuất báo cáo" + SEP + LocalDate.now().format(FMT_NGAY) + "\n");
            writer.write("Tổng số phim có doanh thu" + SEP + duLieuHienTai.size() + "\n");
            writer.write("\n");

            // ===== KHỐI TỔNG QUAN (khớp với 3 thẻ hiển thị trên giao diện) =====
            double tongDoanhThuKhoang = veController.tongDoanhThuTrongKhoang(
                    LocalDate.parse(txtTuNgay.getText().trim(), FMT_NGAY),
                    LocalDate.parse(txtDenNgay.getText().trim(), FMT_NGAY));
            int tongVeKhoang = veController.demVeTrongKhoang(
                    LocalDate.parse(txtTuNgay.getText().trim(), FMT_NGAY),
                    LocalDate.parse(txtDenNgay.getText().trim(), FMT_NGAY));

            writer.write("TỔNG QUAN\n");
            writer.write("Tổng doanh thu (VNĐ)" + SEP + dinhDangSoNguyen(tongDoanhThuKhoang) + "\n");
            writer.write("Tổng số vé đã bán" + SEP + tongVeKhoang + "\n");
            writer.write("Doanh thu trung bình / vé (VNĐ)" + SEP
                    + dinhDangSoNguyen(tongVeKhoang > 0 ? tongDoanhThuKhoang / tongVeKhoang : 0) + "\n");
            writer.write("\n");

            // ===== BẢNG CHI TIẾT DOANH THU THEO PHIM =====
            writer.write("CHI TIẾT DOANH THU THEO PHIM (xếp hạng theo doanh thu giảm dần)\n");
            writer.write("Hạng" + SEP + "Tên phim" + SEP + "Doanh thu (VNĐ)" + SEP + "Tỷ trọng (%)\n");

            double tongCong = 0;
            for (Object[] row : duLieuHienTai) {
                tongCong += (double) row[1];
            }

            int hang = 1;
            for (Object[] row : duLieuHienTai) {
                String tenPhim = (String) row[0];
                double doanhThu = (double) row[1];
                double tyTrong = tongCong > 0 ? (doanhThu / tongCong) * 100 : 0;

                writer.write(hang + SEP
                        + escapeCsv(tenPhim, SEP) + SEP
                        + dinhDangSoNguyen(doanhThu) + SEP
                        + String.format("%.1f%%", tyTrong) + "\n");
                hang++;
            }

            writer.write("\n");
            writer.write("TỔNG CỘNG" + SEP + "" + SEP + dinhDangSoNguyen(tongCong) + SEP + "100.0%\n");
            writer.write("\n");
            writer.write("--- Hết báo cáo ---\n");

            JOptionPane.showMessageDialog(this,
                    "Xuất báo cáo thành công!\nFile đã lưu tại:\n" + file.getAbsolutePath(),
                    "Xuất báo cáo thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi khi xuất file: " + ex.getMessage(),
                    "Lỗi xuất file", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Escape giá trị theo đúng dấu phân tách đang dùng (SEP), tránh vỡ cấu trúc CSV
     * nếu tên phim chứa dấu chấm phẩy, dấu ngoặc kép, hoặc xuống dòng. */
    private String escapeCsv(String value, String sep) {
        if (value == null) return "";
        if (value.contains(sep) || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /** Định dạng số nguyên có dấu chấm ngăn cách hàng nghìn, ví dụ 1500000 -> "1.500.000". */
    private String dinhDangSoNguyen(double soTien) {
        return String.format("%,.0f", soTien).replace(',', '.');
    }

    /** Chuyển "dd/MM/yyyy" thành dạng dễ đọc hơn khi in trong báo cáo, giữ nguyên nếu không đúng định dạng. */
    private String tuGachNoi(String ngayDangText) {
        return ngayDangText; // giữ nguyên định dạng dd/MM/yyyy, đã đủ rõ ràng để đọc trong báo cáo
    }
}
