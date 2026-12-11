package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.ThongBaoService;
import util.Phien;
import util.ThamSo;
import util.ThamSoSaiException;

@WebServlet({"/thong-bao", "/thong-bao/chi-tiet", "/thong-bao/doc"})
public class ThongBaoServlet extends TrangServlet {
    private final ThongBaoService service = new ThongBaoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (req.getServletPath().equals("/thong-bao")) {
            req.setAttribute("ds", service.danhSach(nguoiThucHienId, ThamSo.trang(req)));
            hien(req, resp, "thong-bao/danh-sach");
        } else if (req.getServletPath().equals("/thong-bao/chi-tiet")) {
            req.setAttribute("thongBao", service.chiTiet(nguoiThucHienId, ThamSo.id(req, "thongBaoId")));
            hien(req, resp, "thong-bao/chi-tiet");
        } else {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        if (!req.getServletPath().equals("/thong-bao/doc")) {
            throw new ThamSoSaiException();
        }
        long thongBaoId = ThamSo.id(req, "thongBaoId");
        service.danhDauDaDoc(Phien.taiKhoanId(req), thongBaoId);
        return "/thong-bao/chi-tiet?thongBaoId=" + thongBaoId;
    }
}
