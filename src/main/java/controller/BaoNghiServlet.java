package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.BaoNghiForm;
import model.DayBuForm;
import service.BaoNghiService;
import util.Phien;
import util.ThamSo;
import util.ThamSoSaiException;

@WebServlet({"/bao-nghi", "/bao-nghi/them", "/bao-nghi/gui-lai", "/bao-nghi/huy", "/bao-nghi/day-bu"})
public class BaoNghiServlet extends TrangServlet {
    private final BaoNghiService service = new BaoNghiService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        switch (req.getServletPath()) {
            case "/bao-nghi", "/bao-nghi/huy" -> {
                req.setAttribute("ds", service.cuaToi(nguoiThucHienId));
                hien(req, resp, "bao-nghi/danh-sach");
            }
            case "/bao-nghi/them" -> {
                long lichHocId = ThamSo.id(req, "lichHocId");
                req.setAttribute("buoi", service.buoi(nguoiThucHienId, lichHocId));
                macDinh(req, "form", new BaoNghiForm(ThamSo.chuoi(req, "ngay"), ""));
                hien(req, resp, "bao-nghi/luu");
            }
            case "/bao-nghi/gui-lai" -> {
                long baoNghiId = ThamSo.id(req, "baoNghiId");
                var don = service.donCuaToi(nguoiThucHienId, baoNghiId);
                req.setAttribute("don", don);
                req.setAttribute("buoi", don.buoi());
                macDinh(req, "form", new BaoNghiForm(don.ngay().toString(), don.lyDo()));
                hien(req, resp, "bao-nghi/luu");
            }
            case "/bao-nghi/day-bu" -> {
                long baoNghiId = ThamSo.id(req, "baoNghiId");
                var deXuat = service.deXuatBu(nguoiThucHienId, baoNghiId);
                req.setAttribute("deXuat", deXuat);
                var bu = deXuat.don().bu();
                if (bu != null) {
                    macDinh(req, "form", new DayBuForm(Long.toString(bu.phongId()), bu.ngay().toString(),
                            Integer.toString(bu.tiet().batDau()), Integer.toString(bu.tiet().ketThuc())));
                }
                hien(req, resp, "bao-nghi/day-bu");
            }
            default -> throw new ThamSoSaiException();
        }
    }

    @Override
    protected String xuLy(HttpServletRequest req) {
        long nguoiThucHienId = Phien.taiKhoanId(req);
        switch (req.getServletPath()) {
            case "/bao-nghi/them" -> {
                BaoNghiForm form = BaoNghiForm.tu(req);
                req.setAttribute("form", form);
                service.gui(nguoiThucHienId, ThamSo.id(req, "lichHocId"), form);
            }
            case "/bao-nghi/gui-lai" -> {
                BaoNghiForm form = BaoNghiForm.tu(req);
                req.setAttribute("form", form);
                service.guiLai(nguoiThucHienId, ThamSo.id(req, "baoNghiId"), form);
            }
            case "/bao-nghi/huy" -> {
                service.huy(nguoiThucHienId, ThamSo.id(req, "baoNghiId"));
                return "/bao-nghi?tb=huy";
            }
            case "/bao-nghi/day-bu" -> {
                DayBuForm form = DayBuForm.tu(req);
                req.setAttribute("form", form);
                service.guiBu(nguoiThucHienId, ThamSo.id(req, "baoNghiId"), form);
            }
            default -> throw new ThamSoSaiException();
        }
        return "/bao-nghi?tb=nop";
    }
}
