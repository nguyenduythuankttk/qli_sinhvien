package controller;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.Phien;
import util.ThamSo;
import service.NhatKyService;

@WebServlet("/nhat-ky")
public class NhatKyServlet extends TrangServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("ds", new NhatKyService().tim(Phien.taiKhoanId(req), ThamSo.chuoi(req, "taiKhoan"),
                ThamSo.ngay(req, "ngay", null), ThamSo.trang(req)));
        hien(req, resp, "nhat-ky/danh-sach");
    }
}
