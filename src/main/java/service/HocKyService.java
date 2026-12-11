package service;

import java.util.List;

import dao.HocKyDao;
import dao.NhatKyDao;
import model.HocKy;
import model.HocKyForm;
import model.Quyen;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;

public class HocKyService {
    private final HocKyDao dao = new HocKyDao();
    private final NhatKyDao nhatKy = new NhatKyDao();

    public List<HocKy> danhSach(long nguoiThucHienId, String tuKhoa) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return dao.danhSach(conn, tuKhoa);
        });
    }

    public HocKy lay(long nguoiThucHienId, long hocKyId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return dao.tim(conn, hocKyId).orElseThrow(KhongTimThayException::new);
        });
    }

    public long them(long nguoiThucHienId, HocKyForm form) {
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            HocKy dong = form.duLieu();
            long hocKyId = dao.them(conn, dong);
            nhatKy.ghi(conn, nguoiThucHienId, "THEM", "hoc_ky", hocKyId);
            return hocKyId;
        });
    }

    public void capNhat(long nguoiThucHienId, long hocKyId, HocKyForm form) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            HocKy dong = form.duLieu();
            HocKy hienTai = dao.khoa(conn, hocKyId).orElseThrow(KhongTimThayException::new);
            if (!hienTai.ngayBatDau().equals(dong.ngayBatDau()) || !hienTai.ngayKetThuc().equals(dong.ngayKetThuc())) {
                KiemTra.dung(!dao.daMoLop(conn, hocKyId), "Học kỳ đã có lớp");
            }
            KiemTra.motDong(dao.capNhat(conn, hocKyId, dong));
            nhatKy.ghi(conn, nguoiThucHienId, "CAP_NHAT", "hoc_ky", hocKyId);
        });
    }

    public void xoa(long nguoiThucHienId, long hocKyId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            KiemTra.motDong(dao.xoa(conn, hocKyId));
            nhatKy.ghi(conn, nguoiThucHienId, "XOA", "hoc_ky", hocKyId);
        });
    }
}
