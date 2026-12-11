package model;

import java.time.LocalDate;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import util.KiemTra;
import util.ThamSo;

public record SinhVienForm(String maSv, String hoTen, String ngaySinh, String gioiTinh, String email, String sdt,
                           String lopId, String trangThai, String matKhau) {

    private static final Set<String> GIOI_TINH = Set.of("NAM", "NU", "KHAC");
    private static final Set<String> TRANG_THAI = Set.of("DANG_HOC", "BAO_LUU", "THOI_HOC", "TOT_NGHIEP");

    public static SinhVienForm tu(HttpServletRequest req) {
        return new SinhVienForm(ThamSo.chuoi(req, "maSv"), ThamSo.chuoi(req, "hoTen"), ThamSo.chuoi(req, "ngaySinh"),
                ThamSo.chuoi(req, "gioiTinh"), ThamSo.chuoi(req, "email"), ThamSo.chuoi(req, "sdt"),
                ThamSo.chuoi(req, "lopId"), ThamSo.chuoi(req, "trangThai"), ThamSo.matKhau(req, "matKhau"));
    }

    public static SinhVienForm tu(SinhVien sv) {
        return new SinhVienForm(sv.maSv(), sv.hoTen(), sv.ngaySinh().toString(), sv.gioiTinh(), sv.email(), sv.sdt(),
                String.valueOf(sv.lopId()), sv.trangThai(), "");
    }

    public void kiemTra() {
        KiemTra.ma(maSv, "mã");
        KiemTra.batBuoc(hoTen, 100, "họ tên");
        KiemTra.dung(KiemTra.ngay(ngaySinh, "ngày sinh").isBefore(LocalDate.now()), "Sai ngày sinh");
        KiemTra.dung(GIOI_TINH.contains(gioiTinh), "Chưa chọn giới tính");
        KiemTra.email(email);
        KiemTra.dung(sdt.isEmpty() || sdt.matches("\\+?[0-9]{8,14}"), "Sai số điện thoại");
        KiemTra.luaChon(lopId, "lớp");
        KiemTra.dung(TRANG_THAI.contains(trangThai), "Chưa chọn trạng thái");
    }
}
