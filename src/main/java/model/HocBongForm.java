package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.servlet.http.HttpServletRequest;
import util.KiemTra;
import util.ThamSo;

public record HocBongForm(String ten, String hocKyId, String soTien, String soSuat, String gpa4ToiThieu,
                          String tinChiToiThieu, String hanNop) {

    public static HocBongForm tu(HttpServletRequest req) {
        return new HocBongForm(ThamSo.chuoi(req, "ten"), ThamSo.chuoi(req, "hocKyId"), ThamSo.chuoi(req, "soTien"),
                ThamSo.chuoi(req, "soSuat"), ThamSo.chuoi(req, "gpa4ToiThieu"),
                ThamSo.chuoi(req, "tinChiToiThieu"), ThamSo.chuoi(req, "hanNop"));
    }

    public static HocBongForm tu(HocBong hb) {
        return new HocBongForm(hb.ten(), String.valueOf(hb.hocKyId()), hb.soTien().toPlainString(),
                String.valueOf(hb.soSuat()), hb.gpa4ToiThieu().toPlainString(),
                String.valueOf(hb.tinChiToiThieu()), hb.hanNop().toLocalDate().toString());
    }

    public void kiemTra() {
        KiemTra.batBuoc(ten, 100, "tên");
        hocKy();
        tien();
        suat();
        gpa();
        tinChi();
        han();
    }

    public long hocKy() {
        return KiemTra.luaChon(hocKyId, "học kỳ");
    }

    public BigDecimal tien() {
        return KiemTra.so(soTien, "1", "999999999999", 0, "số tiền");
    }

    public int suat() {
        return KiemTra.so(soSuat, "1", "10000", 0, "số suất").intValue();
    }

    public BigDecimal gpa() {
        return KiemTra.so(gpa4ToiThieu, "0", "4", 2, "GPA");
    }

    public int tinChi() {
        return KiemTra.so(tinChiToiThieu, "0", "100", 0, "tín chỉ").intValue();
    }

    public LocalDateTime han() {
        return KiemTra.ngay(hanNop, "hạn nộp").atTime(23, 59, 59);
    }
}
