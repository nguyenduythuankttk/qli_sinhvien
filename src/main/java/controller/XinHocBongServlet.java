package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.HocBongService;
import util.Phien;
import util.ThamSo;
@WebServlet({"/xin-hoc-bong", "/xin-hoc-bong/nop"})
public class XinHocBongServlet extends TrangServlet {

    private final HocBongService hocBongService = new HocBongService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("ds", hocBongService.choSinhVien(Phien.taiKhoanId(req)));
        hien(req, resp, "hoc-bong/xin");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        hocBongService.nop(Phien.taiKhoanId(req), ThamSo.id(req, "hocBongId"));
        return "/xin-hoc-bong?tb=nop";
    }
}
