package com.servlet.maib.servlets;


import java.io.IOException;
import java.sql.SQLException;

import com.servlet.maib.dao.UserDAO;
import com.servlet.maib.models.Role;
import com.servlet.maib.models.UserModel;
import com.servlet.maib.util.PasswordEncryptionUtil;
import com.servlet.maib.util.ResponseUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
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
		String role = trimOrEmpty(req.getParameter("role")).toUpperCase();
		String password = req.getParameter("password") != null ? req.getParameter("password") : "";
		String confirmPassword = req.getParameter("confirmPassword") != null ? req.getParameter("confirmPassword") : "";

		// all fields
		if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()
				|| confirmPassword.isEmpty()) {
			
			ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "all fields are required");
			return;
		}

		// fuull name validation
		if (fullName.length() < 2 || fullName.length() > 100 || !fullName.matches("^[a-zA-Z\\s.]+$")) {
			ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST,
					"fullname should be min 2 and max 100 and no special characters allowed");
			return;
		}

		// Username validation
		if (username.length() < 2 || username.length() > 100 || !username.matches("^[a-zA-Z0-9]+$")) {
			ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST,
					"Username should be min 2 and max 100 and no special characters allowed");
			return;
		}

		// Email validation
		if (email.length() > 120 || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
			ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "enter a valid email address.");
			return;
		}

		// password confirmation
		if (password.length() < 8 || password.length() > 128) {
			ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST,
					"Password must be between 8 and 128 characters.");
			return;
		}
		if (!password.equals(confirmPassword)) {
			ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST,
					"Password and confirm password must match.");
			return;
		}

		String encryptedPassword = PasswordEncryptionUtil.encrypt(password);

		Role parsedRole = parseRole(role, Role.USER);

		try {
			UserDAO userDao = new UserDAO();
			UserModel user = new UserModel(fullName, username, email, encryptedPassword, parsedRole);

			boolean isRegistered = userDao.register(user);

			if (isRegistered) {
				
				res.setStatus(HttpServletResponse.SC_CREATED);
				res.setContentType("application/json");
				res.setCharacterEncoding("UTF-8");
				res.getWriter().write("{\"message\": \"Registration Succsess\"}");
//				res.sendRedirect(req.getContextPath() + "/login.jsp");

			} else {
				
				ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "registration is unsuccessfull");

			}
		} catch (SQLException e) {
			throw new ServletException("Error while registering user in database", e);
		}
	}

	private Role parseRole(String role, Role defaultRole) {
		if (role.isEmpty()) {
			return defaultRole;
		}
		Role parsed = Role.valueOf(role.trim().toUpperCase());

			return parsed == Role.USER ? Role.USER : defaultRole;
	}

	private String trimOrEmpty(String value) {
		return value != null ? value.trim() : "";
	}
}