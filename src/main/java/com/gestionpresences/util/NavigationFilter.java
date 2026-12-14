package com.gestionpresences.util;

import com.gestionpresences.bean.AuthBean;
import com.gestionpresences.model.Profil;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/*")
public class NavigationFilter implements Filter {

    @Inject
    private AuthBean authBean;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        // Allow static resources, login page, and javax.faces resources
        if (path.startsWith("/jakarta.faces.resource/") || path.equals("/login.xhtml")
                || path.equals("/index.xhtml") || path.startsWith("/resources/")) {
            chain.doFilter(request, response);
            return;
        }

        boolean loggedIn = authBean != null && authBean.getUtilisateurConnecte() != null;

        if (path.startsWith("/admin/")) {
            if (!loggedIn) {
                res.sendRedirect(req.getContextPath() + "/login.xhtml");
                return;
            }
            if (authBean.getUtilisateurConnecte().getProfil() != Profil.ADMIN) {
                res.sendRedirect(req.getContextPath() + "/enseignant/dashboard.xhtml");
                return;
            }
        } else if (path.startsWith("/enseignant/")) {
            if (!loggedIn) {
                res.sendRedirect(req.getContextPath() + "/login.xhtml");
                return;
            }
            if (authBean.getUtilisateurConnecte().getProfil() != Profil.ENSEIGNANT) {
                res.sendRedirect(req.getContextPath() + "/admin/dashboard.xhtml");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
