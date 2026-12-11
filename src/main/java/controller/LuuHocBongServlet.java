package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HocBongForm;
import service.HocBongService;
import util.Phien;
import util.ThamSo;

@WebServlet({"/hoc-bong/them", "/hoc-bong/sua", "/hoc-bong/xoa"})
public class LuuHocBongServlet extends TrangServlet {

    private final HocBongService hocBongService = new HocBongService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (!req.getServletPath().equals("/hoc-bong/them")) {
            long hocBongId = ThamSo.id(req, "hocBongId");
            HocBongForm hienTai = HocBongForm.tu(hocBongService.lay(nguoiThucHienId, hocBongId));
            req.setAttribute("hocBongId", hocBongId);
            macDinh(req, "form", hienTai);
        }
        req.setAttribute("hocKy", hocBongService.hocKy(nguoiThucHienId));
        hien(req, resp, "hoc-bong/luu");
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        if (req.getServletPath().equals("/hoc-bong/xoa")) {
            hocBongService.xoa(nguoiThucHienId, ThamSo.id(req, "hocBongId"));
            return "/hoc-bong?tb=xoa";
        }
        HocBongForm form = HocBongForm.tu(req);
        req.setAttribute("form", form);
        if (req.getServletPath().equals("/hoc-bong/them")) {
            hocBongService.them(nguoiThucHienId, form);
        } else {
            hocBongService.capNhat(nguoiThucHienId, ThamSo.id(req, "hocBongId"), form);
        }
        return "/hoc-bong?tb=luu";
    }
}
