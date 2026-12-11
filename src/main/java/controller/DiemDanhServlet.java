package controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.Phien;
import util.ThamSo;
import java.time.LocalDate;
import service.DiemDanhService;
import util.ThamSoSaiException;

@WebServlet({"/diem-danh", "/diem-danh/buoi"})
public class DiemDanhServlet extends TrangServlet {
    private final DiemDanhService service = new DiemDanhService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (req.getServletPath().equals("/diem-danh")) {
            req.setAttribute("ds", service.lopDay(nguoiThucHienId));
            hien(req, resp, "diem-danh/lop");
            return;
        }
        LocalDate ngay = ThamSo.ngay(req, "ngay", LocalDate.now());
        Integer tiet = req.getParameter("tietBatDau") == null ? null : tiet(req);
        req.setAttribute("homNay", LocalDate.now());
        req.setAttribute("ds", service.xem(nguoiThucHienId, ThamSo.id(req, "lopHocPhanId"), ngay, tiet));
        hien(req, resp, "diem-danh/buoi");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        if (!req.getServletPath().equals("/diem-danh/buoi")) throw new ThamSoSaiException();
        long lopHocPhanId = ThamSo.id(req, "lopHocPhanId");
        LocalDate ngay = ThamSo.ngay(req, "ngay", null);
        if (ngay == null) throw new ThamSoSaiException();
        int tiet = tiet(req);
        service.luu(Phien.taiKhoanId(req), lopHocPhanId, ngay, tiet, ThamSo.nhieuId(req, "vang"),
                ThamSo.nhieuId(req, "coPhep"));
        return "/diem-danh/buoi?lopHocPhanId=" + lopHocPhanId + "&ngay=" + ngay + "&tietBatDau=" + tiet + "&tb=luu";
    }

    private static int tiet(HttpServletRequest req) {
        long tiet = ThamSo.id(req, "tietBatDau");
        if (tiet > 12) throw new ThamSoSaiException();
        return (int) tiet;
    }
}
