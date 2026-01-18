package model;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter(
    filterName = "SessionFilter",
    urlPatterns = {} // you can add more paths
)
public class SessionFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialization needed
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession(false); // don't create new session

        // Optional: prevent caching so back button won't show protected pages
        // res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        // res.setHeader("Pragma", "no-cache");
        // res.setDateHeader("Expires", 0);

        if (session == null || session.getAttribute("user") == null) {
            // User not logged in → redirect
            res.sendRedirect("index.html");
        } else {
            // User logged in → allow request
            chain.doFilter(request, response);
        }
    }

    @Override
    public void destroy() {
        // No cleanup needed
    }
}
