package service;

import java.util.List;
import java.util.Locale;

import dao.LopDao;
import dao.NhatKyDao;
import dao.SinhVienDao;
import dao.TaiKhoanDao;
import model.LuaChon;
import model.Quyen;
import model.SinhVien;
import model.SinhVienForm;
import model.Trang;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;
import util.MatKhau;

public class SinhVienService {

    private final SinhVienDao sinhVienDao = new SinhVienDao();
    private final TaiKhoanDao taiKhoanDao = new TaiKhoanDao();
    private final LopDao lopDao = new LopDao();
    private final NhatKyDao nhatKyDao = new NhatKyDao();

    public Trang<SinhVien> danhSach(long nguoiThucHienId, String tuKhoa, int trang) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.SINH_VIEN_QUAN_LY);
            return new Trang<>(sinhVienDao.danhSach(conn, tuKhoa, Trang.viTri(trang), Trang.SO_DONG),
                    trang, sinhVienDao.dem(conn, tuKhoa));
        });
    }

    public List<LuaChon> lop(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.SINH_VIEN_QUAN_LY);
            return lopDao.luaChon(conn);
        });
    }

    public SinhVien lay(long nguoiThucHienId, long sinhVienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.SINH_VIEN_QUAN_LY);
            return sinhVienDao.tim(conn, sinhVienId).orElseThrow(KhongTimThayException::new);
        });
    }

    public SinhVien hoSo(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.HO_SO_XEM);
            long sinhVienId = sinhVienDao.timIdTheoTaiKhoan(conn, nguoiThucHienId);
            return sinhVienDao.tim(conn, sinhVienId).orElseThrow(KhongTimThayException::new);
        });
    }

    public long them(long nguoiThucHienId, SinhVienForm form) {
        form.kiemTra();
        KiemTra.matKhau(form.matKhau());
        String hash = MatKhau.bam(form.matKhau());
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.SINH_VIEN_QUAN_LY);
            long taiKhoanId = taiKhoanDao.them(conn, form.maSv().toLowerCase(Locale.ROOT), hash, "SINH_VIEN");
            long sinhVienId = sinhVienDao.them(conn, taiKhoanId, form);
            nhatKyDao.ghi(conn, nguoiThucHienId, "THEM", "sinh_vien", sinhVienId);
            return sinhVienId;
        });
    }

    public void capNhat(long nguoiThucHienId, long sinhVienId, SinhVienForm form) {
        form.kiemTra();
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.SINH_VIEN_QUAN_LY);
            KiemTra.motDong(sinhVienDao.capNhat(conn, sinhVienId, form));
            nhatKyDao.ghi(conn, nguoiThucHienId, "CAP_NHAT", "sinh_vien", sinhVienId);
        });
    }

    public void xoa(long nguoiThucHienId, long sinhVienId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.SINH_VIEN_QUAN_LY);
            SinhVien sinhVien = sinhVienDao.tim(conn, sinhVienId).orElseThrow(KhongTimThayException::new);
            KiemTra.motDong(sinhVienDao.xoa(conn, sinhVienId));
            KiemTra.motDong(taiKhoanDao.xoa(conn, sinhVien.taiKhoanId()));
            nhatKyDao.ghi(conn, nguoiThucHienId, "XOA", "sinh_vien", sinhVienId);
        });
    }
}
