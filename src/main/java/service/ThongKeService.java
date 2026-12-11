package service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import dao.HocKyDao;
import dao.ThongKeDao;
import model.LuaChon;
import model.Quyen;
import util.Db;
import util.KhongTimThayException;
import util.QuyDoiDiem;

public class ThongKeService {
    public record Mon(String ten, int dat, int tong) {
        public BigDecimal tiLe() {
            return BigDecimal.valueOf(dat * 100L).divide(BigDecimal.valueOf(tong), 2, RoundingMode.HALF_UP);
        }
    }
    public record TrangKy(List<LuaChon> cacKy, Long hocKyId, ThongKeDao.SoLuong soLuong, List<Mon> mon) {}

    public TrangKy xem(long nguoiThucHienId, Long hocKyId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.THONG_KE_XEM);
            var cacKy = new HocKyDao().luaChon(conn);
            if (cacKy.isEmpty() && hocKyId == null) return new TrangKy(cacKy, null, new ThongKeDao.SoLuong(0,0), List.of());
            long ky = hocKyId == null ? cacKy.get(0).id() : hocKyId;
            if (cacKy.stream().noneMatch(k -> k.id() == ky)) throw new KhongTimThayException();
            var dao = new ThongKeDao();
            var mon = new LinkedHashMap<Long, Mon>();
            for (var kq : dao.ketQua(conn, ky)) {
                boolean dat = QuyDoiDiem.dat(QuyDoiDiem.tong(kq.quaTrinh(), kq.thi()));
                var cu = mon.getOrDefault(kq.hocPhanId(), new Mon(kq.hocPhan(), 0, 0));
                mon.put(kq.hocPhanId(), new Mon(cu.ten(), cu.dat() + (dat ? 1 : 0), cu.tong() + 1));
            }
            return new TrangKy(cacKy, ky, dao.dem(conn, ky), List.copyOf(mon.values()));
        });
    }
}
