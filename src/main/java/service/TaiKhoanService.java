package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import dao.NhatKyDao;
import dao.TaiKhoanDao;
import dao.VaiTroDao;
import model.DangNhap;
import model.LuaChon;
import model.NguoiDung;
import model.Quyen;
import model.TaiKhoan;
import model.TaiKhoanForm;
import model.Trang;
import util.Db;
import util.KhongTimThayException;
import util.KiemTra;
import util.MatKhau;
import util.NghiepVuException;

public class TaiKhoanService {

    private final TaiKhoanDao taiKhoanDao = new TaiKhoanDao();
    private final VaiTroDao vaiTroDao = new VaiTroDao();
    private final NhatKyDao nhatKyDao = new NhatKyDao();

    public long dangNhap(String tenDangNhap, String matKhau) {
        DangNhap dangNhap = Db.doc(conn -> taiKhoanDao.timTheoTen(conn, tenDangNhap))
                .filter(tk -> MatKhau.dung(matKhau, tk.matKhauHash()))
                .orElseThrow(() -> new NghiepVuException("Sai tài khoản hoặc mật khẩu"));
        KiemTra.dung(dangNhap.hoatDong(), "Tài khoản đã khoá");
        return dangNhap.taiKhoanId();
    }

    public Optional<NguoiDung> nguoiDung(long taiKhoanId) {
        return Db.doc(conn -> taiKhoanDao.nguoiDung(conn, taiKhoanId, vaiTroDao.quyenCuaTaiKhoan(conn, taiKhoanId)));
    }

    public void doiMatKhau(long nguoiThucHienId, String matKhauCu, String matKhauMoi, String nhapLai) {
        KiemTra.matKhau(matKhauMoi);
        KiemTra.dung(matKhauMoi.equals(nhapLai), "Mật khẩu không khớp");
        String hash = MatKhau.bam(matKhauMoi);
        Db.giaoDich(conn -> {
            DangNhap hienTai = taiKhoanDao.timTheoId(conn, nguoiThucHienId).orElseThrow(KhongTimThayException::new);
            KiemTra.dung(MatKhau.dung(matKhauCu, hienTai.matKhauHash()), "Sai mật khẩu cũ");
            KiemTra.motDong(taiKhoanDao.doiMatKhau(conn, nguoiThucHienId, hash));
            nhatKyDao.ghi(conn, nguoiThucHienId, "DOI_MAT_KHAU", "tai_khoan", nguoiThucHienId);
        });
    }

    public Trang<TaiKhoan> danhSach(long nguoiThucHienId, String tuKhoa, int trang) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.TAI_KHOAN_QUAN_LY);
            return new Trang<>(taiKhoanDao.danhSach(conn, tuKhoa, Trang.viTri(trang), Trang.SO_DONG),
                    trang, taiKhoanDao.dem(conn, tuKhoa));
        });
    }

    public TaiKhoan lay(long nguoiThucHienId, long taiKhoanId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.TAI_KHOAN_QUAN_LY);
            return tim(conn, taiKhoanId);
        });
    }

    public List<LuaChon> vaiTroChonDuoc(long nguoiThucHienId) {
        return Db.doc(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.TAI_KHOAN_QUAN_LY);
            return vaiTroDao.khongCanHoSo(conn);
        });
    }

    public long them(long nguoiThucHienId, TaiKhoanForm form) {
        KiemTra.ma(form.tenDangNhap(), "tài khoản");
        KiemTra.matKhau(form.matKhau());
        String hash = MatKhau.bam(form.matKhau());
        return Db.giaoDichTraVe(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.TAI_KHOAN_QUAN_LY);
            long taiKhoanId = taiKhoanDao.them(conn, form.tenDangNhap(), hash, vaiTroId(conn, form.vaiTroId()));
            nhatKyDao.ghi(conn, nguoiThucHienId, "THEM", "tai_khoan", taiKhoanId);
            return taiKhoanId;
        });
    }

    public void doiVaiTro(long nguoiThucHienId, long taiKhoanId, String vaiTroMoi) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.TAI_KHOAN_QUAN_LY);
            KiemTra.dung(taiKhoanId != nguoiThucHienId, "Không thể tự đổi vai trò");
            KiemTra.dung(!tim(conn, taiKhoanId).coHoSo(), "Tài khoản gắn hồ sơ");
            KiemTra.motDong(taiKhoanDao.doiVaiTro(conn, taiKhoanId, vaiTroId(conn, vaiTroMoi)));
            nhatKyDao.ghi(conn, nguoiThucHienId, "DOI_VAI_TRO", "tai_khoan", taiKhoanId);
        });
    }

    public void doiTrangThai(long nguoiThucHienId, long taiKhoanId, boolean khoa) {
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.TAI_KHOAN_QUAN_LY);
            KiemTra.dung(taiKhoanId != nguoiThucHienId, "Không thể tự khoá");
            KiemTra.motDong(taiKhoanDao.doiTrangThai(conn, taiKhoanId, khoa));
            nhatKyDao.ghi(conn, nguoiThucHienId, khoa ? "KHOA" : "MO_KHOA", "tai_khoan", taiKhoanId);
        });
    }

    public void datLaiMatKhau(long nguoiThucHienId, long taiKhoanId, String matKhau) {
        KiemTra.matKhau(matKhau);
        String hash = MatKhau.bam(matKhau);
        Db.giaoDich(conn -> {
            PhanQuyen.yeuCau(conn, nguoiThucHienId, Quyen.TAI_KHOAN_QUAN_LY);
            KiemTra.motDong(taiKhoanDao.doiMatKhau(conn, taiKhoanId, hash));
            nhatKyDao.ghi(conn, nguoiThucHienId, "DAT_LAI_MAT_KHAU", "tai_khoan", taiKhoanId);
        });
    }

    private TaiKhoan tim(Connection conn, long taiKhoanId) throws SQLException {
        return taiKhoanDao.tim(conn, taiKhoanId).orElseThrow(KhongTimThayException::new);
    }

    private long vaiTroId(Connection conn, String chon) throws SQLException {
        long vaiTroId = KiemTra.luaChon(chon, "vai trò");
        KiemTra.dung(vaiTroDao.khongCanHoSo(conn).stream().anyMatch(v -> v.id() == vaiTroId), "Chưa chọn vai trò");
        return vaiTroId;
    }
}
