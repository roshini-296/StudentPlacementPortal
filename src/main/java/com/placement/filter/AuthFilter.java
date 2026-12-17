package com.placement.filter;

import com.placement.model.User;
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

@WebFilter(urlPatterns = {
    "/student/*",
    "/faculty/*",
    "/admin/*",
    "/student_dashboard.jsp",
    "/faculty_dashboard.jsp",
    "/admin_dashboard.jsp"
})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        User user = (session != null) ? (User) session.getAttribute("loggedUser") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?error=Please+login+first");
            return;
        }

        String uri = request.getRequestURI();
        String role = user.getRole();

        if ((uri.contains("/admin") && !"ADMIN".equals(role))
                || (uri.contains("/faculty") && !"FACULTY".equals(role))
                || (uri.contains("/student") && !"STUDENT".equals(role))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Unauthorized Role");
            return;
        }

        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {
    }
}
