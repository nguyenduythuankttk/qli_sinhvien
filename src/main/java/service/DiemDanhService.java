package service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import dao.DiemDao;
import dao.DiemDanhDao;
import dao.DiemDanhDao.SinhVienDiemDanh;
import dao.NhatKyDao;
import model.LopDay;
import model.Quyen;
import model.TietHoc;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;

public class DiemDanhService {
    private final DiemDao lop = new DiemDao();
    private final DiemDanhDao dao = new DiemDanhDao();

    public record TrangBuoi(LopDay lop, LocalDate ngay, List<TietHoc> cacTiet, TietHoc tiet,
                            List<SinhVienDiemDanh> sinhVien) {}

    public List<LopDay> lopDay(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DIEM_DANH);
            return lop.lopDay(conn, nguoiThucHienId);
        });
    }

    public TrangBuoi xem(long nguoiThucHienId, long lopHocPhanId, LocalDate ngay, Integer tietBatDau) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DIEM_DANH);
            var lopDay = lop.timLopDay(conn, nguoiThucHienId, lopHocPhanId).orElseThrow(KhongTimThayException::new);
            var cacTiet = dao.tietTrongNgay(conn, lopHocPhanId, ngay);
            var tiet = cacTiet.stream().filter(t -> tietBatDau == null || t.batDau() == tietBatDau).findFirst();
            return new TrangBuoi(lopDay, ngay, cacTiet, tiet.orElse(null), tiet.isEmpty() ? List.of()
                    : dao.danhSach(conn, lopHocPhanId, ngay, tiet.get().batDau()));
        });
    }

    public void luu(long nguoiThucHienId, long lopHocPhanId, LocalDate ngay, int tietBatDau,
                    Set<Long> vang, Set<Long> coPhep) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DIEM_DANH);
            lop.giuLop(conn, lopHocPhanId);
            var lopDay = lop.timLopDay(conn, nguoiThucHienId, lopHocPhanId).orElseThrow(KhongTimThayException::new);
            KiemTra.dung(!lopDay.daChot(), "Lớp đã chốt điểm");
            KiemTra.dung(!ngay.isAfter(LocalDate.now()), "Buổi học ở tương lai");
            var tiet = dao.tietTrongNgay(conn, lopHocPhanId, ngay).stream().filter(t -> t.batDau() == tietBatDau)
                    .findFirst().orElseThrow(() -> new util.NghiepVuException("Không có buổi học"));
            var danhSach = dao.danhSach(conn, lopHocPhanId, ngay, tietBatDau);
            var ids = danhSach.stream().map(SinhVienDiemDanh::dangKyId).collect(Collectors.toSet());
            if (!ids.containsAll(vang) || !ids.containsAll(coPhep)) throw new KhongTimThayException();
            KiemTra.dung(Collections.disjoint(vang, coPhep), "Chọn một trạng thái cho mỗi sinh viên");
            long buoiId = dao.buoi(conn, lopHocPhanId, ngay, tiet);
            for (long dangKyId : ids) {
                String trangThai = vang.contains(dangKyId) ? "VANG" : coPhep.contains(dangKyId) ? "CO_PHEP" : "CO_MAT";
                dao.luu(conn, buoiId, dangKyId, trangThai);
            }
            new NhatKyDao().ghi(conn, nguoiThucHienId, "DIEM_DANH", "buoi_diem_danh", buoiId);
        });
    }
}
