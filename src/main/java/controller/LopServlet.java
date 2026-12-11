package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.LopService;
import util.Phien;
import util.ThamSo;

@WebServlet("/lop")
public class LopServlet extends TrangServlet {

    private final LopService lopService = new LopService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("ds", lopService.danhSach(Phien.taiKhoanId(req), ThamSo.chuoi(req, "q")));
        hien(req, resp, "lop/danh-sach");
    }
}
