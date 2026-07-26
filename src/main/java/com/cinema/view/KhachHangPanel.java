package com.cinema.view;

import com.cinema.controller.KhachHangController;
import com.cinema.exception.DataAccessException;
import com.cinema.exception.NotFoundException;
import com.cinema.exception.ValidationException;
import com.cinema.model.KhachHang;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class KhachHangPanel extends JPanel {

    private final KhachHangController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtHoTen = new JTextField();
    private final JTextField txtSdt = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JCheckBox chkThanhVien = new JCheckBox("Là thành viên");
    private final JTextField txtTimKiem = new JTextField(15);

    private Integer dangSuaId = null;

    /** Callback khi dữ liệu khách hàng thay đổi, để các panel khác tự làm mới ngay. */
    private Runnable onDuLieuThayDoi;

    public void setOnDuLieuThayDoi(Runnable callback) {
        this.onDuLieuThayDoi = callback;
    }

    private void baoDuLieuDaThayDoi() {
        if (onDuLieuThayDoi != null) {
            onDuLieuThayDoi.run();
        }
    }

    public KhachHangPanel(KhachHangController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tableModel = new DefaultTableModel(new Object[]{"ID", "Họ tên", "SĐT", "Email", "Thành viên"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        AppTheme.apDungStyleBang(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) napVaoForm(table.getSelectedRow());
        });

        add(taoTopPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(taoFormPanel(), BorderLayout.SOUTH);

        taiDuLieu();
    }

    private JPanel taoTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Tìm theo tên:"));
        panel.add(txtTimKiem);
        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnLamMoi = new JButton("Làm mới");
        btnTim.addActionListener(e -> taiDuLieu());
        btnLamMoi.addActionListener(e -> {
            txtTimKiem.setText("");
            taiDuLieu();
        });
        panel.add(btnTim);
        panel.add(btnLamMoi);
        return panel;
    }

    private JPanel taoFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Thông tin khách hàng"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Họ tên (*):", txtHoTen);
        addRow(form, gbc, 1, "Số điện thoại:", txtSdt);
        addRow(form, gbc, 2, "Email:", txtEmail);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        form.add(chkThanhVien, gbc);
        gbc.gridwidth = 1;

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnThem = AppTheme.nutChinh("Thêm");
        JButton btnSua = AppTheme.nutSua("Cập nhật");
        JButton btnXoa = AppTheme.nutXoa("Xóa");
        JButton btnClear = new JButton("Xóa trắng form");

        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnClear.addActionListener(e -> xoaTrangForm());

        buttonPanel.add(btnThem);
        buttonPanel.add(btnSua);
        buttonPanel.add(btnXoa);
        buttonPanel.add(btnClear);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        form.add(buttonPanel, gbc);

        return form;
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        form.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1;
        gbc.gridwidth = 2;
        form.add(field, gbc);
        gbc.gridwidth = 1;
    }

    private void taiDuLieu() {
        tableModel.setRowCount(0);
        List<KhachHang> list = controller.tim(txtTimKiem.getText());
        for (KhachHang k : list) {
            tableModel.addRow(new Object[]{k.getId(), k.getHoTen(), k.getSoDienThoai(), k.getEmail(),
                    k.isThanhVien() ? "Có" : "Không"});
        }
    }

    private void napVaoForm(int row) {
        dangSuaId = (Integer) tableModel.getValueAt(row, 0);
        txtHoTen.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtSdt.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        txtEmail.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        chkThanhVien.setSelected("Có".equals(tableModel.getValueAt(row, 4)));
    }

    private KhachHang layTuForm() {
        KhachHang k = new KhachHang();
        k.setHoTen(txtHoTen.getText().trim());
        k.setSoDienThoai(txtSdt.getText().trim());
        k.setEmail(txtEmail.getText().trim());
        k.setThanhVien(chkThanhVien.isSelected());
        return k;
    }

    private void them() {
        try {
            controller.themKhachHang(layTuForm());
            JOptionPane.showMessageDialog(this, "Thêm khách hàng thành công!");
            xoaTrangForm();
            taiDuLieu();
            baoDuLieuDaThayDoi();
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sua() {
        if (dangSuaId == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một khách hàng để sửa");
            return;
        }
        try {
            KhachHang k = layTuForm();
            k.setId(dangSuaId);
            controller.suaKhachHang(k);
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            xoaTrangForm();
            taiDuLieu();
            baoDuLieuDaThayDoi();
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
        } catch (NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không tìm thấy", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoa() {
        if (dangSuaId == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một khách hàng để xóa");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa khách hàng này?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            controller.xoaKhachHang(dangSuaId);
            JOptionPane.showMessageDialog(this, "Xóa thành công!");
            xoaTrangForm();
            taiDuLieu();
            baoDuLieuDaThayDoi();
        } catch (NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không tìm thấy", JOptionPane.ERROR_MESSAGE);
        } catch (DataAccessException ex) {
            JOptionPane.showMessageDialog(this,
                    "Không thể xóa khách hàng này vì đã có vé được đặt dưới tên khách hàng này.\n" +
                            "Vui lòng hủy các vé liên quan trước (ở tab Đặt vé).",
                    "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi không xác định: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xoaTrangForm() {
        dangSuaId = null;
        txtHoTen.setText("");
        txtSdt.setText("");
        txtEmail.setText("");
        chkThanhVien.setSelected(false);
        table.clearSelection();
    }
}
