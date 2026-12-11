package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import dao.DiemDao;
import dao.NhatKyDao;
import dao.SinhVienDao;
import model.BangDiemHocKy;
import model.BangDiemLop;
import model.DiemForm;
import model.DongDiem;
import model.Gpa;
import model.LopDay;
import model.MonHoc;
import model.MonTheoKy;
import model.Quyen;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;

public class DiemService {

    private final DiemDao diemDao = new DiemDao();
    private final SinhVienDao sinhVienDao = new SinhVienDao();
    private final NhatKyDao nhatKyDao = new NhatKyDao();

    public List<LopDay> lopDay(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DIEM_NHAP);
            return diemDao.lopDay(conn, nguoiThucHienId);
        });
    }

    public BangDiemLop bangDiemLop(long nguoiThucHienId, long lopHocPhanId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DIEM_NHAP);
            return new BangDiemLop(lopCuaMinh(conn, nguoiThucHienId, lopHocPhanId),
                    diemDao.diemCuaLop(conn, lopHocPhanId));
        });
    }

    public void luu(long nguoiThucHienId, long lopHocPhanId, Map<Long, DiemForm> diem) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DIEM_NHAP);
            giuLopChuaChot(conn, nguoiThucHienId, lopHocPhanId);
            Set<Long> dangKyCuaLop = diemDao.diemCuaLop(conn, lopHocPhanId).stream()
                    .map(DongDiem::dangKyId).collect(Collectors.toSet());
            if (!dangKyCuaLop.containsAll(diem.keySet())) {
                throw new KhongTimThayException();
            }
            for (Map.Entry<Long, DiemForm> d : diem.entrySet()) {
                diemDao.luu(conn, d.getKey(), d.getValue().diemQt(), d.getValue().diemThi());
            }
            nhatKyDao.ghi(conn, nguoiThucHienId, "NHAP_DIEM", "lop_hoc_phan", lopHocPhanId);
        });
    }

    public void chot(long nguoiThucHienId, long lopHocPhanId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DIEM_NHAP);
            giuLopChuaChot(conn, nguoiThucHienId, lopHocPhanId);
            List<DongDiem> dong = diemDao.diemCuaLop(conn, lopHocPhanId);
            KiemTra.dung(!dong.isEmpty() && dong.stream().allMatch(DongDiem::du), "Còn thiếu điểm");
            KiemTra.motDong(diemDao.chot(conn, lopHocPhanId));
            nhatKyDao.ghi(conn, nguoiThucHienId, "CHOT_DIEM", "lop_hoc_phan", lopHocPhanId);
        });
    }

    public List<BangDiemHocKy> bangDiem(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DIEM_XEM);
            return theoHocKy(diemDao.cacMon(conn, sinhVienDao.timIdTheoTaiKhoan(conn, nguoiThucHienId)));
        });
    }

    private static List<BangDiemHocKy> theoHocKy(List<MonTheoKy> cacMon) {
        Map<String, List<MonHoc>> nhom = cacMon.stream().collect(Collectors.groupingBy(
                MonTheoKy::hocKy, LinkedHashMap::new, Collectors.mapping(MonTheoKy::mon, Collectors.toList())));
        List<BangDiemHocKy> bangDiem = new ArrayList<>();
        nhom.forEach((hocKy, mon) -> bangDiem.add(new BangDiemHocKy(hocKy, mon, Gpa.tinh(mon).orElse(null))));
        return bangDiem;
    }

    private void giuLopChuaChot(Connection conn, long nguoiThucHienId, long lopHocPhanId) throws SQLException {
        diemDao.giuLop(conn, lopHocPhanId);
        KiemTra.dung(!lopCuaMinh(conn, nguoiThucHienId, lopHocPhanId).daChot(), "Đã chốt điểm");
    }

    private LopDay lopCuaMinh(Connection conn, long nguoiThucHienId, long lopHocPhanId) throws SQLException {
        return diemDao.timLopDay(conn, nguoiThucHienId, lopHocPhanId).orElseThrow(KhongTimThayException::new);
    }
}
