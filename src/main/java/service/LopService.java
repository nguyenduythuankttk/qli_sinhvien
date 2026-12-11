package service;

import java.util.List;

import dao.KhoaDao;
import dao.LopDao;
import dao.NhatKyDao;
import model.Lop;
import model.LopForm;
import model.LuaChon;
import model.Quyen;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;

public class LopService {

    private final LopDao lopDao = new LopDao();
    private final KhoaDao khoaDao = new KhoaDao();
    private final NhatKyDao nhatKyDao = new NhatKyDao();

    public List<Lop> danhSach(long nguoiThucHienId, String tuKhoa) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return lopDao.danhSach(conn, tuKhoa);
        });
    }

    public List<LuaChon> khoa(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return khoaDao.luaChon(conn);
        });
    }

    public Lop lay(long nguoiThucHienId, long lopId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return lopDao.tim(conn, lopId).orElseThrow(KhongTimThayException::new);
        });
    }

    public long them(long nguoiThucHienId, LopForm form) {
        form.kiemTra();
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            long lopId = lopDao.them(conn, form);
            nhatKyDao.ghi(conn, nguoiThucHienId, "THEM", "lop", lopId);
            return lopId;
        });
    }

    public void capNhat(long nguoiThucHienId, long lopId, LopForm form) {
        form.kiemTra();
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            KiemTra.motDong(lopDao.capNhat(conn, lopId, form));
            nhatKyDao.ghi(conn, nguoiThucHienId, "CAP_NHAT", "lop", lopId);
        });
    }

    public void xoa(long nguoiThucHienId, long lopId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            KiemTra.motDong(lopDao.xoa(conn, lopId));
            nhatKyDao.ghi(conn, nguoiThucHienId, "XOA", "lop", lopId);
        });
    }
}
