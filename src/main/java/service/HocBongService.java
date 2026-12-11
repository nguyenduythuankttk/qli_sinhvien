package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dao.DiemDao;
import dao.HocBongDao;
import dao.NhatKyDao;
import dao.SinhVienDao;
import model.DonHocBong;
import model.Gpa;
import model.HocBong;
import model.HocBongForm;
import model.HocBongMo;
import model.LuaChon;
import model.MonHoc;
import model.MonTheoKy;
import model.Quyen;
import model.SinhVien;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;

public class HocBongService {

    private final HocBongDao hocBongDao = new HocBongDao();
    private final SinhVienDao sinhVienDao = new SinhVienDao();
    private final DiemDao diemDao = new DiemDao();
    private final NhatKyDao nhatKyDao = new NhatKyDao();
    private final ThongBaoService thongBaoService = new ThongBaoService();

    public List<HocBong> danhSach(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.HOC_BONG_QUAN_LY);
            return hocBongDao.danhSach(conn);
        });
    }

    public HocBong lay(long nguoiThucHienId, long hocBongId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.HOC_BONG_QUAN_LY);
            return tim(conn, hocBongId);
        });
    }

    public List<LuaChon> hocKy(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.HOC_BONG_QUAN_LY);
            return hocBongDao.hocKy(conn);
        });
    }

    public List<DonHocBong> don(long nguoiThucHienId, long hocBongId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.HOC_BONG_QUAN_LY);
            return hocBongDao.don(conn, hocBongId);
        });
    }

    public long them(long nguoiThucHienId, HocBongForm form) {
        form.kiemTra();
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.HOC_BONG_QUAN_LY);
            long hocBongId = hocBongDao.them(conn, form);
            nhatKyDao.ghi(conn, nguoiThucHienId, "THEM", "hoc_bong", hocBongId);
            return hocBongId;
        });
    }

    public void capNhat(long nguoiThucHienId, long hocBongId, HocBongForm form) {
        form.kiemTra();
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.HOC_BONG_QUAN_LY);
            HocBong cu = giuVaTim(conn, hocBongId);
            KiemTra.dung(cu.soDon() == 0 || cungDieuKien(cu, form), "Đã có đơn nộp");
            KiemTra.dung(form.suat() >= cu.daDuyet(), "Ít hơn số đã duyệt");
            KiemTra.motDong(hocBongDao.capNhat(conn, hocBongId, form));
            nhatKyDao.ghi(conn, nguoiThucHienId, "CAP_NHAT", "hoc_bong", hocBongId);
        });
    }

    public void xoa(long nguoiThucHienId, long hocBongId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.HOC_BONG_QUAN_LY);
            KiemTra.motDong(hocBongDao.xoa(conn, hocBongId));
            nhatKyDao.ghi(conn, nguoiThucHienId, "XOA", "hoc_bong", hocBongId);
        });
    }

    public long duyet(long nguoiThucHienId, long donHocBongId, boolean dat) {
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.HOC_BONG_QUAN_LY);
            long hocBongId = hocBongDao.hocBongCuaDon(conn, donHocBongId).orElseThrow(KhongTimThayException::new);
            HocBong hocBong = giuVaTim(conn, hocBongId);
            KiemTra.dung(!dat || !hocBong.hetSuat(), "Hết suất");
            KiemTra.dung(hocBongDao.duyet(conn, nguoiThucHienId, donHocBongId, dat ? "DAT" : "KHONG_DAT") == 1,
                    "Đã xử lý");
            nhatKyDao.ghi(conn, nguoiThucHienId, dat ? "DUYET" : "TU_CHOI", "don_hoc_bong", donHocBongId);
            thongBaoService.gui(conn, Set.of(hocBongDao.taiKhoanNopDon(conn, donHocBongId)), "Học bổng",
                    hocBong.ten() + (dat ? ": đạt" : ": không đạt"), "/xin-hoc-bong");
            return hocBongId;
        });
    }

    public List<HocBongMo> choSinhVien(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.HOC_BONG_NOP_DON);
            SinhVien sinhVien = sinhVien(conn, nguoiThucHienId);
            List<MonTheoKy> cacMon = diemDao.cacMon(conn, sinhVien.id());
            Map<Long, String> trangThai = hocBongDao.trangThaiDon(conn, sinhVien.id());
            LocalDateTime luc = LocalDateTime.now();
            return hocBongDao.danhSach(conn).stream()
                    .filter(hb -> trangThai.containsKey(hb.id()) || !luc.isAfter(hb.hanNop()))
                    .map(hb -> new HocBongMo(hb, trangThai.getOrDefault(hb.id(), ""),
                            hb.lyDoKhongDuoc(luc, sinhVien.dangHoc(), trongKy(cacMon, hb.hocKyId()))))
                    .toList();
        });
    }

    public void nop(long nguoiThucHienId, long hocBongId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.HOC_BONG_NOP_DON);
            SinhVien sinhVien = sinhVien(conn, nguoiThucHienId);
            HocBong hocBong = giuVaTim(conn, hocBongId);
            KiemTra.dung(!hocBongDao.trangThaiDon(conn, sinhVien.id()).containsKey(hocBongId), "Đã nộp");
            List<MonHoc> mon = trongKy(diemDao.cacMon(conn, sinhVien.id()), hocBong.hocKyId());
            String lyDo = hocBong.lyDoKhongDuoc(LocalDateTime.now(), sinhVien.dangHoc(), mon);
            KiemTra.dung(lyDo.isEmpty(), lyDo);
            long donHocBongId = hocBongDao.nop(conn, hocBongId, sinhVien.id(), Gpa.tinh(mon).orElseThrow());
            nhatKyDao.ghi(conn, nguoiThucHienId, "NOP_DON", "don_hoc_bong", donHocBongId);
        });
    }

    private static List<MonHoc> trongKy(List<MonTheoKy> cacMon, long hocKyId) {
        return cacMon.stream().filter(m -> m.hocKyId() == hocKyId).map(MonTheoKy::mon).toList();
    }

    private static boolean cungDieuKien(HocBong cu, HocBongForm form) {
        return cu.hocKyId() == form.hocKy() && cu.gpa4ToiThieu().compareTo(form.gpa()) == 0
                && cu.tinChiToiThieu() == form.tinChi();
    }

    private SinhVien sinhVien(Connection conn, long taiKhoanId) throws SQLException {
        return sinhVienDao.tim(conn, sinhVienDao.timIdTheoTaiKhoan(conn, taiKhoanId)).orElseThrow();
    }

    private HocBong giuVaTim(Connection conn, long hocBongId) throws SQLException {
        hocBongDao.giuHocBong(conn, hocBongId);
        return tim(conn, hocBongId);
    }

    private HocBong tim(Connection conn, long hocBongId) throws SQLException {
        return hocBongDao.tim(conn, hocBongId).orElseThrow(KhongTimThayException::new);
    }
}
