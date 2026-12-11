package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dao.DangKyDao;
import dao.DiemDao;
import dao.HocKyDao;
import dao.LichHocDao;
import dao.LichThiDao;
import dao.LopHocPhanDao;
import dao.NhatKyDao;
import model.HocKy;
import model.LichHoc;
import model.LopDangKy;
import model.LuaChon;
import model.Quyen;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;

public class DangKyService {
    private final DangKyDao dao = new DangKyDao();
    private final HocKyDao kyDao = new HocKyDao();
    private final LopHocPhanDao lopDao = new LopHocPhanDao();
    private final NhatKyDao nhatKy = new NhatKyDao();

    public record TrangDangKy(HocKy ky, List<LuaChon> cacKy, List<LopDangKy> lop, Map<Long, List<LichHoc>> lich,
                             long tinChi, boolean mo) {
    }

    public TrangDangKy danhSach(long nguoiThucHienId, Long hocKyId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANG_KY_TIN_CHI);
            long sinhVienId = dao.sinhVien(conn, nguoiThucHienId, false).orElseThrow(KhongTimThayException::new).id();
            List<LuaChon> cacKy = kyDao.luaChon(conn);
            HocKy ky = hocKyId == null ? kyDao.macDinhDangKy(conn).orElse(null)
                    : kyDao.tim(conn, hocKyId).orElseThrow(KhongTimThayException::new);
            if (ky == null) {
                return new TrangDangKy(null, cacKy, List.of(), Map.of(), 0, false);
            }
            List<LopDangKy> cacLop = dao.cacLop(conn, sinhVienId, ky.id());
            var cacLich = new LinkedHashMap<Long, List<LichHoc>>();
            LichHocDao lichDao = new LichHocDao();
            for (LopDangKy lop : cacLop) {
                cacLich.put(lop.lopHocPhanId(), lichDao.cuaLop(conn, lop.lopHocPhanId()));
            }
            return new TrangDangKy(ky, cacKy, cacLop, cacLich, dao.tinChiDaChon(conn, sinhVienId, ky.id()),
                    dao.moDangKy(conn, ky.id()));
        });
    }

    public long dangKy(long nguoiThucHienId, long lopHocPhanId) {
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANG_KY_TIN_CHI);
            var sinhVien = dao.sinhVien(conn, nguoiThucHienId, true).orElseThrow(KhongTimThayException::new);
            khoaLop(conn, lopHocPhanId);
            var dk = dao.dieuKien(conn, lopHocPhanId).orElseThrow(KhongTimThayException::new);
            long sinhVienId = sinhVien.id();
            KiemTra.dung(dk.moDangKy(), "Ngoài thời gian đăng ký");
            KiemTra.dung(sinhVien.dangHoc(), "Sinh viên không đang học");
            KiemTra.dung(!dao.daDangKyHocPhan(conn, sinhVienId, dk.hocPhanId(), dk.hocKyId()),
                    "Đã đăng ký học phần");
            KiemTra.dung(dk.hocPhanTruocId() == null || new DiemDao().daDat(conn, sinhVienId, dk.hocPhanTruocId()),
                    "Chưa qua học phần trước");
            KiemTra.dung(!dao.trungLich(conn, sinhVienId, lopHocPhanId), "Trùng lịch");
            KiemTra.dung(dao.tinChiDaChon(conn, sinhVienId, dk.hocKyId()) + dk.tinChi() <= dk.toiDa(), "Quá tín chỉ");
            KiemTra.dung(lopDao.siSo(conn, lopHocPhanId) < dk.siSoToiDa(), "Hết chỗ");
            var thiDao = new LichThiDao();
            if (thiDao.daXep(conn, lopHocPhanId)) {
                thiDao.khoaNguoiThi(conn, nguoiThucHienId);
                KiemTra.dung(!thiDao.trungKhiDangKy(conn, lopHocPhanId, sinhVienId), "Trùng lịch thi");
                KiemTra.dung(!thiDao.hetChoThi(conn, lopHocPhanId), "Phòng thi hết chỗ");
            }
            long dangKyId = dao.them(conn, sinhVienId, lopHocPhanId);
            nhatKy.ghi(conn, nguoiThucHienId, "THEM", "dang_ky", dangKyId);
            return dangKyId;
        });
    }

    public void huy(long nguoiThucHienId, long dangKyId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANG_KY_TIN_CHI);
            dao.sinhVien(conn, nguoiThucHienId, true).orElseThrow(KhongTimThayException::new);
            var don = dao.timDonHuy(conn, nguoiThucHienId, dangKyId).orElseThrow(KhongTimThayException::new);
            khoaLop(conn, don.lopHocPhanId());
            don = dao.timDonHuy(conn, nguoiThucHienId, dangKyId).orElseThrow(KhongTimThayException::new);
            KiemTra.dung(don.moDangKy(), "Ngoài thời gian đăng ký");
            KiemTra.dung(!don.coDiem(), "Lớp đã có điểm");
            KiemTra.motDong(dao.huy(conn, nguoiThucHienId, dangKyId));
            nhatKy.ghi(conn, nguoiThucHienId, "XOA", "dang_ky", dangKyId);
        });
    }

    private void khoaLop(Connection conn, long lopHocPhanId) throws SQLException {
        if (!lopDao.khoa(conn, lopHocPhanId)) {
            throw new KhongTimThayException();
        }
    }
}
