package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.PhanQuyenService;
import util.Phien;
import util.ThamSo;
@WebServlet("/phan-quyen")
public class PhanQuyenServlet extends TrangServlet {

    private final PhanQuyenService phanQuyenService = new PhanQuyenService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        req.setAttribute("vaiTro", phanQuyenService.vaiTro(nguoiThucHienId));
        req.setAttribute("quyen", phanQuyenService.quyen(nguoiThucHienId));
        hien(req, resp, "phan-quyen/bang");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        phanQuyenService.capNhat(Phien.taiKhoanId(req), ThamSo.id(req, "vaiTroId"), ThamSo.nhieuId(req, "quyenId"));
        return "/phan-quyen?tb=luu";
    }
}
