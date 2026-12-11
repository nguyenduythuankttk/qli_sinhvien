package model;

import jakarta.servlet.http.HttpServletRequest;
import util.KiemTra;
import util.ThamSo;

public record HocKyForm(String ten, String ngayBatDau, String ngayKetThuc, String dkMoLuc, String dkDongLuc, String tinChiToiDa) {

    public static HocKyForm tu(HttpServletRequest req) {
        return new HocKyForm(ThamSo.chuoi(req, "ten"),
                ThamSo.chuoi(req, "ngayBatDau"),
                ThamSo.chuoi(req, "ngayKetThuc"),
                ThamSo.chuoi(req, "dkMoLuc"),
                ThamSo.chuoi(req, "dkDongLuc"),
                ThamSo.chuoi(req, "tinChiToiDa"));
    }

    public static HocKyForm tu(HocKy dong) {
        return new HocKyForm(dong.ten(),
                String.valueOf(dong.ngayBatDau()),
                String.valueOf(dong.ngayKetThuc()),
                String.valueOf(dong.dkMoLuc()),
                String.valueOf(dong.dkDongLuc()),
                String.valueOf(dong.tinChiToiDa()));
    }

    public HocKy duLieu() {
        HocKy dong = new HocKy(0, ten,
                KiemTra.ngay(ngayBatDau, "bắt đầu"),
                KiemTra.ngay(ngayKetThuc, "kết thúc"),
                KiemTra.ngayGio(dkMoLuc, "mở đăng ký"),
                KiemTra.ngayGio(dkDongLuc, "đóng đăng ký"),
                KiemTra.so(tinChiToiDa, "1", "2147483647", 0, "tín chỉ tối đa").intValueExact());
        KiemTra.batBuoc(ten, 50, "tên học kỳ");
        KiemTra.dung(dong.ngayBatDau().isBefore(dong.ngayKetThuc()), "Sai khoảng học kỳ");
        KiemTra.dung(dong.dkMoLuc().isBefore(dong.dkDongLuc()), "Sai thời gian đăng ký");
        return dong;
    }
}
