package service;

import java.util.List;

import dao.PhongHocDao;
import dao.NhatKyDao;
import model.PhongHoc;
import model.PhongHocForm;
import model.Quyen;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;

public class PhongHocService {
    private final PhongHocDao dao = new PhongHocDao();
    private final NhatKyDao nhatKy = new NhatKyDao();

    public List<PhongHoc> danhSach(long nguoiThucHienId, String tuKhoa) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return dao.danhSach(conn, tuKhoa);
        });
    }

    public PhongHoc lay(long nguoiThucHienId, long phongId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return dao.tim(conn, phongId).orElseThrow(KhongTimThayException::new);
        });
    }

    public long them(long nguoiThucHienId, PhongHocForm form) {
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            PhongHoc dong = form.duLieu();
            long phongId = dao.them(conn, dong);
            nhatKy.ghi(conn, nguoiThucHienId, "THEM", "phong_hoc", phongId);
            return phongId;
        });
    }

    public void capNhat(long nguoiThucHienId, long phongId, PhongHocForm form) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            PhongHoc dong = form.duLieu();
            KiemTra.motDong(dao.capNhat(conn, phongId, dong));
            nhatKy.ghi(conn, nguoiThucHienId, "CAP_NHAT", "phong_hoc", phongId);
        });
    }

    public void xoa(long nguoiThucHienId, long phongId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            KiemTra.motDong(dao.xoa(conn, phongId));
            nhatKy.ghi(conn, nguoiThucHienId, "XOA", "phong_hoc", phongId);
        });
    }
}
