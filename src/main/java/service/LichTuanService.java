package service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import dao.LichTuanDao;
import model.BuoiHoc;
import model.Quyen;
import util.Db;

public class LichTuanService {
    private final LichTuanDao dao = new LichTuanDao();

    public record NgayHoc(LocalDate ngay, List<BuoiHoc> buoi) {
    }

    public record LichTuan(LocalDate batDau, LocalDate ketThuc, LocalDate tuanTruoc, LocalDate tuanSau, List<NgayHoc> ngay) {
    }

    public LichTuan lich(long nguoiThucHienId, LocalDate ngay) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.LICH_XEM);
            LocalDate batDau = ngay.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            List<NgayHoc> cacNgay = new ArrayList<>();
            for (int soNgay = 0; soNgay < 7; soNgay++) {
                LocalDate ngayHoc = batDau.plusDays(soNgay);
                cacNgay.add(new NgayHoc(ngayHoc, dao.cuaNgay(conn, nguoiThucHienId, ngayHoc)));
            }
            return new LichTuan(batDau, batDau.plusDays(6), batDau.minusWeeks(1), batDau.plusWeeks(1), cacNgay);
        });
    }
}
