package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.BaoNghiService;
import util.Phien;
import util.ThamSo;
import util.ThamSoSaiException;

@WebServlet({"/duyet-nghi", "/duyet-nghi/chi-tiet", "/duyet-nghi/nghi", "/duyet-nghi/day-bu"})
public class DuyetNghiServlet extends TrangServlet {
    private final BaoNghiService service = new BaoNghiService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (req.getServletPath().equals("/duyet-nghi")) {
            req.setAttribute("ds", service.canDuyet(nguoiThucHienId));
            hien(req, resp, "duyet-nghi/danh-sach");
        } else {
            req.setAttribute("xem", service.xemDuyet(nguoiThucHienId, ThamSo.id(req, "baoNghiId")));
            hien(req, resp, "duyet-nghi/chi-tiet");
        }
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        long baoNghiId = ThamSo.id(req, "baoNghiId");
        boolean dongY = ThamSo.luaChon(req, "quyetDinh", "duyet", "tu-choi");
        switch (req.getServletPath()) {
            case "/duyet-nghi/nghi" -> service.duyetNghi(nguoiThucHienId, baoNghiId, dongY);
            case "/duyet-nghi/day-bu" -> service.duyetBu(nguoiThucHienId, baoNghiId, ThamSo.id(req, "dayBuId"),
                    dongY, "co".equals(ThamSo.chuoi(req, "chapNhanTrung")));
            default -> throw new ThamSoSaiException();
        }
        return "/duyet-nghi?tb=" + (dongY ? "duyet" : "tu-choi");
    }
}
