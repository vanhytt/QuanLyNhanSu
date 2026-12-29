package vn.edu.hau.qlns;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class DangNhap {
    private final JFrame frame = new JFrame("Đăng nhập hệ thống");
    private final JTextField txtUser = new JTextField(15);
    private final JPasswordField txtPass = new JPasswordField(15);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DangNhap().hienThi());
    }

    public DangNhap() {
        JPanel pn = new JPanel(new GridLayout(3, 2, 6, 6));
        pn.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        pn.add(new JLabel("Tài khoản:"));
        pn.add(txtUser);
        pn.add(new JLabel("Mật khẩu:"));
        pn.add(txtPass);

        JButton btnLogin = new JButton("Đăng nhập");
        btnLogin.addActionListener(e -> xuLyDangNhap());
        pn.add(new JLabel(""));
        pn.add(btnLogin);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(pn);
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    public void hienThi() {
        frame.setVisible(true);
    }

    private void xuLyDangNhap() {
        String u = txtUser.getText();
        String p = new String(txtPass.getPassword());
        String sql = "SELECT * FROM tai_khoan WHERE ten_dang_nhap = ? AND mat_khau = ?";
        try (Connection conn = KetNoiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u);
            ps.setString(2, p);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                frame.dispose();
                new ManHinhChinh().hienThi();
            } else {
                JOptionPane.showMessageDialog(frame, "Sai tài khoản hoặc mật khẩu!");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(frame, "Lỗi kết nối CSDL: " + ex.getMessage());
        }
    }
}