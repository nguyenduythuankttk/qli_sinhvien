package service;

import java.sql.Connection;
import java.sql.SQLException;

import dao.VaiTroDao;
import model.Quyen;
import util.KhongCoQuyenException;

public final class PhanQuyen {

    private static final VaiTroDao VAI_TRO_DAO = new VaiTroDao();

    private PhanQuyen() {
    }

    public static void yeuCau(Connection conn, long taiKhoanId, Quyen quyen) throws SQLException {
        if (!VAI_TRO_DAO.coQuyen(conn, taiKhoanId, quyen.name())) {
            throw new KhongCoQuyenException();
        }
    }
}
