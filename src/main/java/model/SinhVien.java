package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public record SinhVien(long id, long taiKhoanId, String taiKhoan, String maSv, String hoTen, LocalDate ngaySinh,
                       String gioiTinh, String email, String sdt, long lopId, String lop, String trangThai) {

    public boolean dangHoc() {
        return trangThai.equals("DANG_HOC");
    }

    public String ngaySinhHien() {
        return ngaySinh.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String gioiTinhHien() {
        return switch (gioiTinh) {
            case "NAM" -> "Nam";
            case "NU" -> "Nữ";
            default -> "Khác";
        };
    }

    public String trangThaiHien() {
        return switch (trangThai) {
            case "DANG_HOC" -> "Đang học";
            case "BAO_LUU" -> "Bảo lưu";
            case "THOI_HOC" -> "Thôi học";
            default -> "Tốt nghiệp";
        };
    }
}
