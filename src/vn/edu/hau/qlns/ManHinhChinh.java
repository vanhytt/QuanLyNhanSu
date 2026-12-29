package vn.edu.hau.qlns;

import java.awt.*;
import javax.swing.*;

public class ManHinhChinh {
    private final JFrame frame = new JFrame("Phần mềm Quản lý Nhân sự");
    private final JPanel pnNoiDung = new JPanel(new BorderLayout());

    public ManHinhChinh() {
        // Cột nút chức năng bên trái (giống cột Chọn tác vụ ở Bài tập 2 - Lab 7)
        JPanel pnMenuTrai = new JPanel();
        pnMenuTrai.setLayout(new BoxLayout(pnMenuTrai, BoxLayout.Y_AXIS));
        pnMenuTrai.setBorder(BorderFactory.createTitledBorder("Chức năng"));

        JButton btnNhanVien = new JButton("Quản lý Nhân viên");
        JButton btnPhongBan = new JButton("Phòng ban & Tìm kiếm");
        JButton btnLuong = new JButton("Tính lương & Xuất file");

        pnMenuTrai.add(btnNhanVien);
        pnMenuTrai.add(Box.createVerticalStrut(10));
        pnMenuTrai.add(btnPhongBan);
        pnMenuTrai.add(Box.createVerticalStrut(10));
        pnMenuTrai.add(btnLuong);

        // Mặc định mở giao diện Nhân viên ở vùng CENTER
        pnNoiDung.add(new TabNhanVien(), BorderLayout.CENTER);

        // Xử lý sự kiện chuyển màn hình khi bấm nút
        btnNhanVien.addActionListener(e -> doiManHinh(new TabNhanVien()));
        btnPhongBan.addActionListener(e -> doiManHinh(new TabPhongBan()));
        btnLuong.addActionListener(e -> doiManHinh(new TabLuong()));

        frame.setLayout(new BorderLayout());
        frame.add(pnMenuTrai, BorderLayout.WEST);
        frame.add(pnNoiDung, BorderLayout.CENTER);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(850, 500);
        frame.setLocationRelativeTo(null);
    }

    private void doiManHinh(JPanel panelMoi) {
        pnNoiDung.removeAll();
        pnNoiDung.add(panelMoi, BorderLayout.CENTER);
        pnNoiDung.revalidate();
        pnNoiDung.repaint();
    }

    public void hienThi() {
        frame.setVisible(true);
    }
}