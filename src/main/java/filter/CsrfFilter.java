package filter;

import java.io.IOException;
import java.util.Set;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.KhongCoQuyenException;
import util.Phien;

public class CsrfFilter extends HttpFilter {

    private static final Set<String> CHI_DOC = Set.of("GET", "HEAD", "OPTIONS");

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        boolean canToken = !CHI_DOC.contains(req.getMethod()) && !req.getServletPath().equals("/dang-nhap");
        if (canToken && !Phien.dungCsrf(req)) {
            throw new KhongCoQuyenException();
        }
        chain.doFilter(req, resp);
    }
}
