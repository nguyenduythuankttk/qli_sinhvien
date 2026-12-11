package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.HocBongService;
import util.Phien;
import util.ThamSo;
@WebServlet({"/hoc-bong/don", "/hoc-bong/duyet"})
public class DonHocBongServlet extends TrangServlet {

    private final HocBongService hocBongService = new HocBongService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        long hocBongId = ThamSo.id(req, "hocBongId");
        req.setAttribute("hocBong", hocBongService.lay(nguoiThucHienId, hocBongId));
        req.setAttribute("ds", hocBongService.don(nguoiThucHienId, hocBongId));
        hien(req, resp, "hoc-bong/don");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long hocBongId = hocBongService.duyet(Phien.taiKhoanId(req), ThamSo.id(req, "donHocBongId"),
                ThamSo.luaChon(req, "ketQua", "DAT", "KHONG_DAT"));
        return "/hoc-bong/don?hocBongId=" + hocBongId + "&tb=luu";
    }
}
