package filter;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.KhongCoQuyenException;
import util.KhongTimThayException;
import util.ThamSoSaiException;

public class LoiFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        try {
            chain.doFilter(req, resp);
        } catch (KhongCoQuyenException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
        } catch (KhongTimThayException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        } catch (ThamSoSaiException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}
