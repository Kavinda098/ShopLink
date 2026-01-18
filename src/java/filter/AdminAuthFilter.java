package filter;

import hibernate.User;
import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter(urlPatterns = {"/sellerdashboard.html"}) // Adjust paths as needed
public class AdminAuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Init if needed
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false); // Don't create if doesn't exist

        User user = null;
        if (session != null) {
            user = (User) session.getAttribute("user");
        }

        // Check if user is null or not an admin
        if (user == null || user.getStatus() == null || user.getStatus().getId()!= 2) {
    res.sendRedirect(req.getContextPath() + "/adminsignin.html");
} else {
    chain.doFilter(request, response); // Proceed to requested resource
}
    }

    @Override
    public void destroy() {
        // Cleanup if needed
    }
}
