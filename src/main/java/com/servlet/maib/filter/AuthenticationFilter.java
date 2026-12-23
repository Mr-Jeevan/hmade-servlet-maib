package com.servlet.maib.filter;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;

import com.servlet.maib.dao.UserDAO;
import com.servlet.maib.model.UserModel;
import com.servlet.maib.service.TokenService;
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

@WebFilter(urlPatterns = { "/dashboard", "/transaction", "/transaction/*", "/profile", "/dashboard.jsp",
		"/create-transaction.jsp", "/preview-transaction.jsp", "/transactions.jsp", "/profile.jsp", "/help.jsp",
		"/about.jsp", "/admin-dashboard.jsp" })
public class AuthenticationFilter implements Filter {

	private TokenService tokenService;
	private UserDAO userDAO;

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		this.tokenService = new TokenService();
		this.userDAO = new UserDAO();
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;

		HttpSession session = httpRequest.getSession(false);
		if (session == null) {
			httpResponse.sendRedirect(httpRequest.getContextPath() + ConfigLoader.get("security.auth.login.url"));
			return;
		}

		Object loggedUserObj = session.getAttribute("loggedUser");
		Object userIdObj = session.getAttribute("userId");
		String authToken = (String) session.getAttribute("authToken");

		if (!(loggedUserObj instanceof UserModel) || !(userIdObj instanceof Integer) || authToken == null
				|| authToken.isBlank()) {
			invalidateAndRedirect(httpRequest, httpResponse, session, authToken);
			return;
		}

		UserModel sessionUser = (UserModel) loggedUserObj;
		int userId = (Integer) userIdObj;

		if (sessionUser.getId() != userId) {
			invalidateAndRedirect(httpRequest, httpResponse, session, authToken);
			return;
		}

		try {
			boolean isTokenValid = tokenService.validateAndTouchToken(authToken, userId);
			if (!isTokenValid) {
				invalidateAndRedirect(httpRequest, httpResponse, session, authToken);
				return;
			}

			UserModel dbUser = userDAO.findByUserId(sessionUser.getId());
			if (dbUser == null || !matchesIdentityFields(sessionUser, dbUser)) {
				invalidateAndRedirect(httpRequest, httpResponse, session, authToken);
				return;
			}
		} catch (SQLException e) {
			throw new ServletException("Database error during authentication verification", e);
		}

		chain.doFilter(request, response);
	}

	private boolean matchesIdentityFields(UserModel sessionUser, UserModel dbUser) {
		return sessionUser.getId() == dbUser.getId() && Objects.equals(sessionUser.getUsername(), dbUser.getUsername())
				&& Objects.equals(sessionUser.getRole(), dbUser.getRole());
	}

	private void invalidateAndRedirect(HttpServletRequest request, HttpServletResponse response, HttpSession session,
			String authToken) throws IOException {
		if (session != null) {
			Object userIdObj = session.getAttribute("userId");
			if (authToken != null && !authToken.isBlank() && userIdObj instanceof Integer) {
				try {
					tokenService.revokeToken(authToken, (Integer) userIdObj);
				} catch (SQLException ignored) {
				}
			}
			try {
				session.invalidate();
			} catch (IllegalStateException ignored) {
			}
		}
		response.sendRedirect(request.getContextPath() + ConfigLoader.get("security.auth.login.url"));
	}

	@Override
	public void destroy() {
	}
}