package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import dao.HocKyDao;
import dao.HocPhanDao;
import dao.LichHocDao;
import dao.LichThiDao;
import dao.LopHocPhanDao;
import dao.NhatKyDao;
import dao.PhongHocDao;
import model.HocKy;
import model.LichHoc;
import model.LichHocForm;
import model.LopHocPhan;
import model.LopHocPhanForm;
import model.LuaChon;
import model.Quyen;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;

public class LopHocPhanService {
    private final LopHocPhanDao lopDao = new LopHocPhanDao();
    private final LichHocDao lichDao = new LichHocDao();
    private final HocKyDao kyDao = new HocKyDao();
    private final NhatKyDao nhatKy = new NhatKyDao();

    public record LuaChonNhap(List<LuaChon> hocPhan, List<LuaChon> hocKy, List<LuaChon> giangVien) {
    }

    public record ChiTiet(LopHocPhan lop, List<LichHoc> lich, List<LuaChon> phong) {
    }

    public List<LopHocPhan> danhSach(long nguoiThucHienId, String tuKhoa) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return lopDao.danhSach(conn, tuKhoa);
        });
    }

    public LuaChonNhap luaChon(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return new LuaChonNhap(new HocPhanDao().luaChon(conn), kyDao.luaChon(conn), lopDao.giangVien(conn));
        });
    }

    public ChiTiet chiTiet(long nguoiThucHienId, long lopHocPhanId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return new ChiTiet(timLop(conn, lopHocPhanId), lichDao.cuaLop(conn, lopHocPhanId),
                    new PhongHocDao().luaChon(conn));
        });
    }

    public long them(long nguoiThucHienId, LopHocPhanForm form) {
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            LopHocPhan lop = form.duLieu();
            kyDao.khoa(conn, lop.hocKyId()).orElseThrow(KhongTimThayException::new);
            long lopHocPhanId = lopDao.them(conn, lop);
            nhatKy.ghi(conn, nguoiThucHienId, "THEM", "lop_hoc_phan", lopHocPhanId);
            return lopHocPhanId;
        });
    }

    public void capNhat(long nguoiThucHienId, long lopHocPhanId, LopHocPhanForm form) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            LopHocPhan cu = khoaLop(conn, lopHocPhanId);
            LopHocPhan moi = form.duLieu();
            int siSo = lopDao.siSo(conn, lopHocPhanId);
            KiemTra.dung(moi.siSoToiDa() >= siSo, "Sĩ số dưới số đã đăng ký");
            if (cu.hocKyId() != moi.hocKyId() || cu.hocPhanId() != moi.hocPhanId()
                    || cu.giangVienId() != moi.giangVienId()) {
                KiemTra.dung(siSo == 0 && !cu.daChotDiem() && lichDao.cuaLop(conn, lopHocPhanId).isEmpty()
                        && !new LichThiDao().daXep(conn, lopHocPhanId),
                        "Lớp đã có lịch hoặc sinh viên");
                kyDao.khoa(conn, moi.hocKyId()).orElseThrow(KhongTimThayException::new);
            }
            KiemTra.motDong(lopDao.capNhat(conn, lopHocPhanId, moi));
            nhatKy.ghi(conn, nguoiThucHienId, "CAP_NHAT", "lop_hoc_phan", lopHocPhanId);
        });
    }

    public void xoa(long nguoiThucHienId, long lopHocPhanId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            KiemTra.motDong(lopDao.xoa(conn, lopHocPhanId));
            nhatKy.ghi(conn, nguoiThucHienId, "XOA", "lop_hoc_phan", lopHocPhanId);
        });
    }

    public long themLich(long nguoiThucHienId, long lopHocPhanId, LichHocForm form) {
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            LopHocPhan lop = khoaLop(conn, lopHocPhanId);
            LichHoc lich = form.duLieu();
            HocKy ky = kyDao.tim(conn, lop.hocKyId()).orElseThrow(KhongTimThayException::new);
            lichDao.khoaTaiNguyen(conn, lop.giangVienId(), lich.phongId());
            KiemTra.dung(!lichDao.trungLichTuan(conn, lop.giangVienId(), ky, lich)
                    && !lichDao.trungBuoiBu(conn, lop.giangVienId(), ky, lich), "Trùng lịch phòng hoặc giảng viên");
            KiemTra.dung(lopDao.siSo(conn, lopHocPhanId) == 0, "Lớp đã có sinh viên");
            long lichHocId = lichDao.them(conn, lopHocPhanId, lich);
            nhatKy.ghi(conn, nguoiThucHienId, "THEM", "lich_hoc", lichHocId);
            return lichHocId;
        });
    }

    public void xoaLich(long nguoiThucHienId, long lopHocPhanId, long lichHocId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            LopHocPhan lop = khoaLop(conn, lopHocPhanId);
            KiemTra.dung(!lop.daChotDiem() && lopDao.siSo(conn, lopHocPhanId) == 0, "Lớp đã có sinh viên");
            KiemTra.motDong(lichDao.xoa(conn, lopHocPhanId, lichHocId));
            nhatKy.ghi(conn, nguoiThucHienId, "XOA", "lich_hoc", lichHocId);
        });
    }

    private LopHocPhan timLop(Connection conn, long lopHocPhanId) throws SQLException {
        return lopDao.tim(conn, lopHocPhanId).orElseThrow(KhongTimThayException::new);
    }

    private LopHocPhan khoaLop(Connection conn, long lopHocPhanId) throws SQLException {
        if (!lopDao.khoa(conn, lopHocPhanId)) {
            throw new KhongTimThayException();
        }
        return timLop(conn, lopHocPhanId);
    }
}
