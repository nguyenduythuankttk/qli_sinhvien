package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Set;

import dao.ThongBaoDao;

public class ThongBaoService {

    private final ThongBaoDao thongBaoDao = new ThongBaoDao();

    public void gui(Connection conn, Set<Long> taiKhoanIds, String tieuDe, String noiDung, String lienKet)
            throws SQLException {
        long thongBaoId = thongBaoDao.them(conn, tieuDe, noiDung, lienKet);
        for (long taiKhoanId : taiKhoanIds) {
            thongBaoDao.themNguoiNhan(conn, thongBaoId, taiKhoanId);
        }
    }
}
