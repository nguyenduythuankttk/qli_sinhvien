package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Set;

import dao.ThongBaoDao;
import model.ThongBao;
import model.Trang;
import util.Db;
import util.KhongTimThayException;

public class ThongBaoService {

    private final ThongBaoDao thongBaoDao = new ThongBaoDao();

    public void gui(Connection conn, Set<Long> taiKhoanIds, String tieuDe, String noiDung, String lienKet)
            throws SQLException {
        if (taiKhoanIds.isEmpty()) {
            return;
        }
        long thongBaoId = thongBaoDao.them(conn, tieuDe, noiDung, lienKet);
        for (long taiKhoanId : taiKhoanIds) {
            thongBaoDao.themNguoiNhan(conn, thongBaoId, taiKhoanId);
        }
    }

    public Trang<ThongBao> danhSach(long nguoiThucHienId, int trang) {
        return Db.doc(conn -> new Trang<>(thongBaoDao.danhSach(conn, nguoiThucHienId, Trang.viTri(trang), Trang.SO_DONG),
                trang, thongBaoDao.dem(conn, nguoiThucHienId)));
    }

    public ThongBao chiTiet(long nguoiThucHienId, long thongBaoId) {
        return Db.doc(conn -> thongBaoDao.tim(conn, nguoiThucHienId, thongBaoId)
                .orElseThrow(KhongTimThayException::new));
    }

    public void danhDauDaDoc(long nguoiThucHienId, long thongBaoId) {
        Db.giaoDich(conn -> {
            if (thongBaoDao.danhDauDaDoc(conn, nguoiThucHienId, thongBaoId) == 0) {
                thongBaoDao.tim(conn, nguoiThucHienId, thongBaoId).orElseThrow(KhongTimThayException::new);
            }
        });
    }
}
