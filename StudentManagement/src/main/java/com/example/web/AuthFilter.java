package com.example.web;

import java.io.IOException;
import java.util.Set;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Lets only signed-in users reach the application. The sign-in and sign-up pages, the style sheet
 * and the signIn/signUp actions stay open. Also reads every request as UTF-8, so Turkish names
 * are stored correctly.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final Set<String> PUBLIC_PAGES = Set.of("/", "/index.jsp", "/signUp.jsp", "/styles.css");
    private static final Set<String> PUBLIC_ACTIONS = Set.of("signIn", "signUp");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        request.setCharacterEncoding("UTF-8");

        String path = request.getServletPath();
        String action = request.getParameter("action");
        boolean open = PUBLIC_PAGES.contains(path)
                || ("/StudentManagementServlet".equals(path) && action != null && PUBLIC_ACTIONS.contains(action));
        HttpSession session = request.getSession(false);
        boolean signedIn = session != null && session.getAttribute("username") != null;

        if (open || signedIn) {
            chain.doFilter(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/index.jsp?error=Please sign in first");
        }
    }
}
