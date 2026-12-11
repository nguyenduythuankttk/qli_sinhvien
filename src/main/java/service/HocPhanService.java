package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import dao.HocPhanDao;
import dao.KhoaDao;
import dao.NhatKyDao;
import model.HocPhan;
import model.HocPhanForm;
import model.LuaChon;
import model.Quyen;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;

public class HocPhanService {
    private final HocPhanDao dao = new HocPhanDao();
    private final NhatKyDao nhatKy = new NhatKyDao();

    public List<HocPhan> danhSach(long nguoiThucHienId, String tuKhoa) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return dao.danhSach(conn, tuKhoa);
        });
    }

    public HocPhan lay(long nguoiThucHienId, long hocPhanId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return dao.tim(conn, hocPhanId).orElseThrow(KhongTimThayException::new);
        });
    }

    public long them(long nguoiThucHienId, HocPhanForm form) {
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            HocPhan dong = form.duLieu();
            long hocPhanId = dao.them(conn, dong);
            nhatKy.ghi(conn, nguoiThucHienId, "THEM", "hoc_phan", hocPhanId);
            return hocPhanId;
        });
    }

    public void capNhat(long nguoiThucHienId, long hocPhanId, HocPhanForm form) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            HocPhan dong = form.duLieu();
            kiemTraHocPhanTruoc(conn, hocPhanId, dong.hocPhanTruocId());
            KiemTra.motDong(dao.capNhat(conn, hocPhanId, dong));
            nhatKy.ghi(conn, nguoiThucHienId, "CAP_NHAT", "hoc_phan", hocPhanId);
        });
    }

    public void xoa(long nguoiThucHienId, long hocPhanId) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            KiemTra.motDong(dao.xoa(conn, hocPhanId));
            nhatKy.ghi(conn, nguoiThucHienId, "XOA", "hoc_phan", hocPhanId);
        });
    }

    public record LuaChonNhap(List<LuaChon> khoa, List<LuaChon> hocPhanTruoc) {
    }

    public LuaChonNhap luaChon(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.DANH_MUC_QUAN_LY);
            return new LuaChonNhap(new KhoaDao().luaChon(conn), dao.luaChon(conn));
        });
    }

    private void kiemTraHocPhanTruoc(Connection conn, long hocPhanId, Long hocPhanTruocId) throws SQLException {
        if (hocPhanTruocId == null) {
            return;
        }
        var hocPhanTruoc = new HashMap<Long, Long>();
        for (HocPhan dong : dao.khoaDanhSach(conn)) {
            hocPhanTruoc.put(dong.id(), dong.hocPhanTruocId());
        }
        var daGap = new HashSet<Long>();
        daGap.add(hocPhanId);
        while (hocPhanTruocId != null) {
            KiemTra.dung(daGap.add(hocPhanTruocId), "Học phần trước bị lặp");
            hocPhanTruocId = hocPhanTruoc.get(hocPhanTruocId);
        }
    }
}
