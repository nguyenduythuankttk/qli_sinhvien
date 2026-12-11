package controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.Phien;
import util.ThamSo;
import model.TietHoc;
import service.LichThiService;
import util.KiemTra;
import util.ThamSoSaiException;

@WebServlet({"/lich-thi", "/xem-lich-thi"})
public class LichThiServlet extends TrangServlet {
    private final LichThiService service = new LichThiService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (req.getServletPath().equals("/lich-thi")) {
            req.setAttribute("xep", service.quanLy(nguoiThucHienId));
            hien(req, resp, "lich-thi/xep");
        } else {
            req.setAttribute("ds", service.cuaToi(nguoiThucHienId));
            hien(req, resp, "lich-thi/cua-toi");
        }
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        if (!req.getServletPath().equals("/lich-thi")) throw new ThamSoSaiException();
        service.xep(Phien.taiKhoanId(req), ThamSo.id(req, "lopHocPhanId"), ThamSo.id(req, "phongId"),
                KiemTra.ngay(ThamSo.chuoi(req, "ngay"), "ngày thi"),
                TietHoc.tu(ThamSo.chuoi(req, "tietBatDau"), ThamSo.chuoi(req, "tietKetThuc")));
        return "/lich-thi?tb=luu";
    }
}
