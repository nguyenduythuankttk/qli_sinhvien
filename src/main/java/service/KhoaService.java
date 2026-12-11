package service;

import java.util.List;

import dao.KhoaDao;
import dao.NhatKyDao;
import model.Khoa;
import model.KhoaForm;
import model.Quyen;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;

public class KhoaService {

    private final KhoaDao khoaDao = new KhoaDao();
    private final NhatKyDao nhatKyDao = new NhatKyDao();

    public List<Khoa> danhSach(long nguoiThucHienId, String tuKhoa) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return khoaDao.danhSach(conn, tuKhoa);
        });
    }

    public Khoa lay(long nguoiThucHienId, long khoaId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return khoaDao.tim(conn, khoaId).orElseThrow(KhongTimThayException::new);
        });
    }

    public long them(long nguoiThucHienId, KhoaForm form) {
        form.kiemTra();
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            long khoaId = khoaDao.them(conn, form);
            nhatKyDao.ghi(conn, nguoiThucHienId, "THEM", "khoa", khoaId);
            return khoaId;
        });
    }

    public void capNhat(long nguoiThucHienId, long khoaId, KhoaForm form) {
        form.kiemTra();
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            KiemTra.motDong(khoaDao.capNhat(conn, khoaId, form));
            nhatKyDao.ghi(conn, nguoiThucHienId, "CAP_NHAT", "khoa", khoaId);
        });
    }

    public void xoa(long nguoiThucHienId, long khoaId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            KiemTra.motDong(khoaDao.xoa(conn, khoaId));
            nhatKyDao.ghi(conn, nguoiThucHienId, "XOA", "khoa", khoaId);
        });
    }
}
