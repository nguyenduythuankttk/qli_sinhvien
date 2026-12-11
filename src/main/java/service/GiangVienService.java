package service;

import java.util.List;
import java.util.Locale;

import dao.GiangVienDao;
import dao.KhoaDao;
import dao.NhatKyDao;
import dao.TaiKhoanDao;
import model.GiangVien;
import model.GiangVienForm;
import model.LuaChon;
import model.Quyen;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;
import util.MatKhau;

public class GiangVienService {

    private final GiangVienDao giangVienDao = new GiangVienDao();
    private final KhoaDao khoaDao = new KhoaDao();
    private final TaiKhoanDao taiKhoanDao = new TaiKhoanDao();
    private final NhatKyDao nhatKyDao = new NhatKyDao();

    public List<GiangVien> danhSach(long nguoiThucHienId, String tuKhoa) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return giangVienDao.danhSach(conn, tuKhoa);
        });
    }

    public List<LuaChon> khoa(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return khoaDao.luaChon(conn);
        });
    }

    public GiangVien lay(long nguoiThucHienId, long giangVienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return giangVienDao.tim(conn, giangVienId).orElseThrow(KhongTimThayException::new);
        });
    }

    public long them(long nguoiThucHienId, GiangVienForm form) {
        form.kiemTra();
        KiemTra.matKhau(form.matKhau());
        String hash = MatKhau.bam(form.matKhau());
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            long taiKhoanId = taiKhoanDao.them(conn, form.maGv().toLowerCase(Locale.ROOT), hash, "GIANG_VIEN");
            long giangVienId = giangVienDao.them(conn, taiKhoanId, form);
            nhatKyDao.ghi(conn, nguoiThucHienId, "THEM", "giang_vien", giangVienId);
            return giangVienId;
        });
    }

    public void capNhat(long nguoiThucHienId, long giangVienId, GiangVienForm form) {
        form.kiemTra();
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            KiemTra.motDong(giangVienDao.capNhat(conn, giangVienId, form));
            nhatKyDao.ghi(conn, nguoiThucHienId, "CAP_NHAT", "giang_vien", giangVienId);
        });
    }

    public void xoa(long nguoiThucHienId, long giangVienId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            GiangVien giangVien = giangVienDao.tim(conn, giangVienId).orElseThrow(KhongTimThayException::new);
            KiemTra.motDong(giangVienDao.xoa(conn, giangVienId));
            KiemTra.motDong(taiKhoanDao.xoa(conn, giangVien.taiKhoanId()));
            nhatKyDao.ghi(conn, nguoiThucHienId, "XOA", "giang_vien", giangVienId);
        });
    }
}
