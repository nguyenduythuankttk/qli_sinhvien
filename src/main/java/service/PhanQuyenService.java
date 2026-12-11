package service;

import java.util.List;
import java.util.Set;

import dao.NhatKyDao;
import dao.VaiTroDao;
import model.Quyen;
import model.QuyenHan;
import model.VaiTro;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;
import util.ThamSoSaiException;

public class PhanQuyenService {

    private final VaiTroDao vaiTroDao = new VaiTroDao();
    private final NhatKyDao nhatKyDao = new NhatKyDao();

    public List<VaiTro> vaiTro(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.PHAN_QUYEN_QUAN_LY);
            return vaiTroDao.danhSach(conn);
        });
    }

    public List<QuyenHan> quyen(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.PHAN_QUYEN_QUAN_LY);
            return vaiTroDao.tatCaQuyen(conn);
        });
    }

    public void capNhat(long nguoiThucHienId, long vaiTroId, Set<Long> quyenIds) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.PHAN_QUYEN_QUAN_LY);
            VaiTro vaiTro = vaiTroDao.khoaDeSua(conn, vaiTroId).orElseThrow(KhongTimThayException::new);
            List<QuyenHan> tatCa = vaiTroDao.tatCaQuyen(conn);
            if (!tatCa.stream().map(QuyenHan::id).toList().containsAll(quyenIds)) {
                throw new ThamSoSaiException();
            }
            KiemTra.dung(tatCa.stream().filter(vaiTro::batBuoc).allMatch(q -> quyenIds.contains(q.id())),
                    "Admin phải giữ quyền này");
            vaiTroDao.ganQuyen(conn, vaiTroId, quyenIds);
            nhatKyDao.ghi(conn, nguoiThucHienId, "PHAN_QUYEN", "vai_tro", vaiTroId);
        });
    }
}
