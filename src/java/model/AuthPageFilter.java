package model;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;

@WebFilter(
    filterName = "AuthPageFilter",
    urlPatterns = {"/userProfile.html", "/cart.html", "/checkout.html"}
)
public class AuthPageFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
  
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);

       
        res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setHeader("Expires", "0");

        // Check login
        if (session == null || session.getAttribute("user") == null) {
            res.sendRedirect(req.getContextPath() + "/index.html");
            return; 
        }

      
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        
    }
}
