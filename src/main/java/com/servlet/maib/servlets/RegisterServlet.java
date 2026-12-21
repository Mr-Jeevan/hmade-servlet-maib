package com.servlet.maib.servlets;

import java.io.IOException;
import java.sql.SQLException;

import com.servlet.maib.dao.UserDAO;
import com.servlet.maib.models.Role;
import com.servlet.maib.models.UserModel;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = { "/register" })
public class RegisterServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse res)
			throws ServletException, IOException {
		req.getRequestDispatcher("/register.jsp").forward(req, res);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse res)
			throws ServletException, IOException {

		String fullName = trimOrEmpty(req.getParameter("fullName"));
		String username = trimOrEmpty(req.getParameter("username"));
		String email = trimOrEmpty(req.getParameter("email"));
		String rawRole = trimOrEmpty(req.getParameter("role")).toUpperCase();
		String password = req.getParameter("password") != null ? req.getParameter("password") : "";
		String confirmPassword = req.getParameter("confirmPassword") != null ? req.getParameter("confirmPassword") : "";

		// 1. Required fields
		if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()
				|| confirmPassword.isEmpty()) {
			sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "All fields are required.");
			return;
		}

		// 2. Full name validation
		if (fullName.length() < 2 || fullName.length() > 100 || !fullName.matches("^[a-zA-Z\\s.]+$")) {
			sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST,
					"Full name must be 2 to 100 characters and contain only letters, spaces, or periods.");
			return;
		}

		// 3. Username validation
		if (username.length() < 2 || username.length() > 100 || !username.matches("^[a-zA-Z0-9]+$")) {
			sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST,
					"Username must be 2 to 100 alphanumeric characters with no special characters.");
			return;
		}

		// 4. Email validation
		if (email.length() > 120 || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
			sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "Enter a valid email address.");
			return;
		}

		// 5. Password strength & confirmation (avoid trimming passwords so
		// leading/trailing spaces aren't altered silently)
		if (password.length() < 8 || password.length() > 128) {
			sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "Password must be between 8 and 128 characters.");
			return;
		}
		if (!password.equals(confirmPassword)) {
			sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "Password and confirm password must match.");
			return;
		}

		// 6. Safe role parsing (defaults to USER; optionally allow ADMIN only if
		// needed)
		Role role = parseRoleOrDefault(rawRole, Role.USER);

		try {
			UserDAO userDao = new UserDAO();
			UserModel user = new UserModel(fullName, username, email, password, role);

			boolean isRegistered = userDao.register(user);

			if (isRegistered) {
				res.setStatus(HttpServletResponse.SC_CREATED);
				res.setContentType("application/json");
				res.setCharacterEncoding("UTF-8");
				res.getWriter().write("{\"message\":\"Registration successful\"}");
			} else {
				sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "Registration could not be completed.");
			}
		} catch (SQLException e) {
			throw new ServletException("Error while registering user in database", e);
		}
	}

	private Role parseRoleOrDefault(String rawRole, Role defaultRole) {
		if (rawRole.isEmpty()) {
			return defaultRole;
		}
		try {
			Role parsed = Role.valueOf(rawRole);
			// Restrict self-registration to USER unless you explicitly want ADMIN via form
			// input
			return parsed == Role.USER ? Role.USER : defaultRole;
		} catch (IllegalArgumentException ex) {
			return defaultRole;
		}
	}

	private void sendJsonError(HttpServletResponse res, int status, String message) throws IOException {
		res.setStatus(status);
		res.setContentType("application/json");
		res.setCharacterEncoding("UTF-8");
		String escaped = message.replace("\\", "\\\\").replace("\"", "\\\"");
		res.getWriter().write("{\"error\":\"" + escaped + "\"}");
	}

	private String trimOrEmpty(String value) {
		return value != null ? value.trim() : "";
	}
}