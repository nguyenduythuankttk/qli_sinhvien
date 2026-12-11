package filter;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.NguoiDung;
import model.Quyen;
import service.TaiKhoanService;
import util.KhongCoQuyenException;
import util.KhongTimThayException;
import util.Phien;

public class QuyenFilter extends HttpFilter {

    private static final Set<String> CHI_CAN_DANG_NHAP =
            Set.of("/", "/index.jsp", "/trang-chu", "/thong-bao", "/doi-mat-khau", "/dang-xuat");

    private final TaiKhoanService taiKhoanService = new TaiKhoanService();

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        String goc = goc(req);
        if (goc.equals("/css")) {
            chain.doFilter(req, resp);
            return;
        }
        resp.setHeader("Cache-Control", "no-store");
        if (goc.equals("/dang-nhap")) {
            chain.doFilter(req, resp);
            return;
        }
        Optional<NguoiDung> nguoiDung = Phien.timTaiKhoanId(req).flatMap(taiKhoanService::nguoiDung);
        if (nguoiDung.isEmpty()) {
            Phien.dong(req);
            resp.sendRedirect(req.getContextPath() + "/dang-nhap");
            return;
        }
        req.setAttribute("nguoiDung", nguoiDung.get());
        req.setAttribute("gocTrang", goc);
        kiemTraQuyen(nguoiDung.get(), goc);
        chain.doFilter(req, resp);
    }

    private static void kiemTraQuyen(NguoiDung nguoiDung, String goc) {
        if (CHI_CAN_DANG_NHAP.contains(goc)) {
            return;
        }
        Quyen can = Quyen.cuaDuongDan(goc).orElseThrow(KhongTimThayException::new);
        if (!nguoiDung.co(can)) {
            throw new KhongCoQuyenException();
        }
    }

    private static String goc(HttpServletRequest req) {
        String duongDan = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());
        int cuoi = duongDan.indexOf('/', 1);
        return cuoi < 0 ? duongDan : duongDan.substring(0, cuoi);
    }
}
