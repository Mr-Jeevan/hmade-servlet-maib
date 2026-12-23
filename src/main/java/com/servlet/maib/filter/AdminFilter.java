package com.servlet.maib.filter;

import java.io.IOException;

import com.servlet.maib.util.ConfigLoader;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = { "/admin-dashboard.jsp", "/admin/*" })
public class AdminFilter implements Filter {

	String requiredRole = ConfigLoader.get("security.role.admin");

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;

		HttpSession session = httpRequest.getSession(false);

		if (session == null || session.getAttribute("loggedUser") == null) {
			httpResponse.sendRedirect(httpRequest.getContextPath() + ConfigLoader.get("security.auth.login.url"));
			return;
		}

		String role = (String) session.getAttribute("role");

		if (!requiredRole.equalsIgnoreCase(role)) {
			httpResponse
					.sendRedirect(httpRequest.getContextPath() + ConfigLoader.get("security.auth.forbidden.redirect"));
			return;
		}

		chain.doFilter(request, response);
	}

	@Override
	public void destroy() {
	}
}