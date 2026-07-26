package com.cinema.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Định nghĩa bảng màu và style dùng chung cho toàn bộ giao diện,
 * giúp ứng dụng có màu sắc nhất quán thay vì trắng đơn điệu mặc định của Swing.
 */
public class AppTheme {
    public static final Color MAU_CHINH = new Color(25, 55, 109);      // xanh navy đậm
    public static final Color MAU_NHAN = new Color(41, 98, 189);       // xanh dương
    public static final Color MAU_NEN_NHE = new Color(240, 244, 250);  // xám xanh nhạt
    public static final Color MAU_THANH_CONG = new Color(56, 142, 60); // xanh lá
    public static final Color MAU_NGUY_HIEM = new Color(211, 47, 47);  // đỏ
    public static final Color MAU_CANH_BAO = new Color(245, 124, 0);   // cam
    public static final Color MAU_TRANG = Color.WHITE;

    public static final Font FONT_TIEU_DE = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_THUONG = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_NUT = new Font("SansSerif", Font.BOLD, 13);

    private AppTheme() {
    }

    /** Tạo nút bấm có màu nền + chữ trắng, dùng cho hành động chính (Thêm, Đặt vé...). */
    public static JButton nutChinh(String text) {
        JButton btn = taoNutMau(text, MAU_NHAN);
        return btn;
    }

    /** Nút cho hành động sửa/cập nhật. */
    public static JButton nutSua(String text) {
        return taoNutMau(text, MAU_CANH_BAO);
    }

    /** Nút cho hành động xóa/hủy — màu đỏ cảnh báo. */
    public static JButton nutXoa(String text) {
        return taoNutMau(text, MAU_NGUY_HIEM);
    }

    /** Nút phụ (làm mới, tải lại...) — màu xám trung tính. */
    public static JButton nutPhu(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_NUT);
        btn.setFocusPainted(false);
        return btn;
    }

    private static JButton taoNutMau(String text, Color mau) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_NUT);
        btn.setForeground(Color.WHITE);
        btn.setBackground(mau);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        // Metal L&F đôi khi tự vẽ đè gradient lên nút bất kể setBackground();
        // border màu đồng nhất đảm bảo viền cũng theo đúng tông màu thay vì viền xám mặc định.
        btn.setBorder(BorderFactory.createLineBorder(mau.darker(), 1));
        return btn;
    }

    /** Tạo nhãn tiêu đề panel (chữ to, đậm, màu chính). */
    public static JLabel taoTieuDe(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_TIEU_DE);
        lbl.setForeground(MAU_CHINH);
        lbl.setBorder(new EmptyBorder(4, 4, 8, 4));
        return lbl;
    }

    /** Áp style nền nhạt cho một JPanel. */
    public static void apDungNenNhe(JPanel panel) {
        panel.setBackground(MAU_NEN_NHE);
    }

    /**
     * Chuẩn hóa style cho JTable: đảm bảo màu chữ/nền luôn rõ ràng, tương phản tốt
     * ở cả trạng thái bình thường và khi được chọn — không phụ thuộc vào
     * Look and Feel mặc định của hệ điều hành (tránh lỗi chữ trắng trên nền trắng
     * hoặc chữ đen trên nền tối khi máy dùng theme khác nhau).
     */
    public static void apDungStyleBang(JTable table) {
        table.setRowHeight(26);
        table.setFont(FONT_THUONG);
        table.setBackground(MAU_TRANG);
        table.setForeground(Color.BLACK);
        table.setGridColor(new Color(224, 224, 224));
        table.setSelectionBackground(MAU_NHAN);
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setBackground(MAU_CHINH);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(FONT_NUT);
        table.getTableHeader().setReorderingAllowed(false);

        // Tô màu xen kẽ (zebra stripes) cho các hàng không được chọn, giúp dễ đọc hơn
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                            boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(MAU_NHAN);
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(row % 2 == 0 ? MAU_TRANG : new Color(245, 248, 252));
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });
    }

    /** Định dạng số tiền theo chuẩn VNĐ, ví dụ: 1234567 -> "1.234.567 đ" */
    public static String dinhDangTien(double soTien) {
        return String.format("%,.0f", soTien).replace(',', '.') + " đ";
    }

    /**
     * Ép màu mặc định cho TOÀN BỘ component Swing (JTextField, JComboBox, JLabel,
     * JPanel, JTable, JOptionPane...) ngay từ UIManager, ngay khi chương trình khởi động,
     * TRƯỚC khi bất kỳ cửa sổ nào được tạo.
     * <p>
     * Đây là cách chắc chắn nhất để tránh hiện tượng "chữ trắng trên nền trắng" hay
     * "chữ đen trên nền tối" — vì nó không phụ thuộc vào Look and Feel của hệ điều hành,
     * theme sáng/tối của Windows, hay bất kỳ cấu hình máy nào của người dùng.
     * Phải gọi hàm này ngay sau khi setLookAndFeel(), trước khi tạo MainFrame.
     */
    public static void apDungMauMacDinhToanCuc() {
        // Nền/chữ mặc định cho các ô nhập liệu
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", Color.BLACK);
        UIManager.put("TextField.caretForeground", Color.BLACK);
        UIManager.put("TextArea.background", Color.WHITE);
        UIManager.put("TextArea.foreground", Color.BLACK);
        UIManager.put("FormattedTextField.background", Color.WHITE);
        UIManager.put("FormattedTextField.foreground", Color.BLACK);
        UIManager.put("PasswordField.background", Color.WHITE);
        UIManager.put("PasswordField.foreground", Color.BLACK);

        // JComboBox (dùng nhiều trong Đặt vé, Suất chiếu)
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", Color.BLACK);
        UIManager.put("ComboBox.selectionBackground", MAU_NHAN);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);

        // Nhãn / Panel / CheckBox
        UIManager.put("Label.foreground", Color.BLACK);
        UIManager.put("Panel.background", MAU_NEN_NHE);
        UIManager.put("CheckBox.foreground", Color.BLACK);
        UIManager.put("CheckBox.background", MAU_NEN_NHE);

        // JTable
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", Color.BLACK);
        UIManager.put("Table.selectionBackground", MAU_NHAN);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TableHeader.background", MAU_CHINH);
        UIManager.put("TableHeader.foreground", Color.WHITE);

        // Nút bấm mặc định (nút chưa được style riêng qua nutChinh/nutSua/nutXoa/nutPhu)
        UIManager.put("Button.background", new Color(230, 230, 230));
        UIManager.put("Button.foreground", Color.BLACK);

        // Tab
        UIManager.put("TabbedPane.background", MAU_NEN_NHE);
        UIManager.put("TabbedPane.foreground", Color.BLACK);
        UIManager.put("TabbedPane.selected", Color.WHITE);

        // Hộp thoại JOptionPane (thông báo lỗi/thành công) — hay bị chìm chữ nhất
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", Color.BLACK);

        // Menu
        UIManager.put("Menu.foreground", Color.BLACK);
        UIManager.put("MenuItem.foreground", Color.BLACK);
        UIManager.put("MenuBar.background", Color.WHITE);
    }
}
