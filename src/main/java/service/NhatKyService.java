package service;

import java.time.LocalDate;
import dao.NhatKyDao;
import model.Quyen;
import model.Trang;
import util.Db;

public class NhatKyService {
    public Trang<NhatKyDao.Dong> tim(long nguoiThucHienId, String taiKhoan, LocalDate ngay, int trang) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.NHAT_KY_XEM);
            return new NhatKyDao().tim(conn, taiKhoan, ngay, trang);
        });
    }
}
