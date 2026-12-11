package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.LopForm;
import service.LopService;
import util.Phien;
import util.ThamSo;

@WebServlet({"/lop/them", "/lop/sua", "/lop/xoa"})
public class LuuLopServlet extends TrangServlet {

    private final LopService lopService = new LopService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (!req.getServletPath().equals("/lop/them")) {
            long lopId = ThamSo.id(req, "lopId");
            LopForm hienTai = LopForm.tu(lopService.lay(nguoiThucHienId, lopId));
            req.setAttribute("lopId", lopId);
            macDinh(req, "form", hienTai);
        }
        req.setAttribute("khoa", lopService.khoa(nguoiThucHienId));
        hien(req, resp, "lop/luu");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (req.getServletPath().equals("/lop/xoa")) {
            lopService.xoa(nguoiThucHienId, ThamSo.id(req, "lopId"));
            return "/lop?tb=xoa";
        }
        LopForm form = LopForm.tu(req);
        req.setAttribute("form", form);
        if (req.getServletPath().equals("/lop/them")) {
            lopService.them(nguoiThucHienId, form);
        } else {
            lopService.capNhat(nguoiThucHienId, ThamSo.id(req, "lopId"), form);
        }
        return "/lop?tb=luu";
    }
}
