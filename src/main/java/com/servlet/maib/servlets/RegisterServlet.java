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

		String fullnameString = trimOrEmpty(req.getParameter("fullName"));
		String usernameString = trimOrEmpty(req.getParameter("username"));
		String emailString = trimOrEmpty(req.getParameter("email"));
//		Role roleString = Role.valueOf(trimOrEmpty(req.getParameter("role")).toUpperCase());
		String passwordString = trimOrEmpty(req.getParameter("password"));
		String confirmPasswordString = trimOrEmpty(req.getParameter("confirmPassword"));
		
		// validations
		// all the fields required
		if (fullnameString.isEmpty() || usernameString.isEmpty() || emailString.isEmpty() || passwordString.isEmpty()
				|| confirmPasswordString.isEmpty()) {
			
			res.sendError(HttpServletResponse.SC_BAD_REQUEST, "all the fields are required");
			return;
		}

		// full name validation
		if (fullnameString.length() < 2 || fullnameString.length() > 100
				|| !fullnameString.matches("^[a-zA-Z\\s.]+$")) {
			res.sendError(HttpServletResponse.SC_BAD_REQUEST,
					"Username should contain atleast 2 chars and max 100 ");
			return;
		}

		// username validation
		if (usernameString.length() < 2 || usernameString.length() > 100
				|| !usernameString.matches("^[a-zA-Z0-9]+$")) {
			res.sendError(HttpServletResponse.SC_BAD_REQUEST,
					"full name should contain atleast 2 chars and max 100, Special characters not allowed ");
			return;
		}

		// Email format validation
		if (emailString.length() > 120 || !emailString.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
			res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Enter a valid email");
			return;
		}

		// Password strength & confirmation match
		if (passwordString.length() < 2 || passwordString.length() > 128) {
			res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Password must be between 8 and 128 characters.");
			return;
		}
		if (!confirmPasswordString.equals(passwordString)) {
			res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Password and confirm must be same");
			return;
		}

		// role update
//		if (!"USER".equals(roleString) && !"ADMIN".equals(roleString)) {
			Role RoleroleString = Role.USER;
//		}

		try {
			UserDAO userDao = new UserDAO();

			UserModel user = new UserModel(fullnameString, usernameString, emailString, passwordString, roleString);
			
			boolean isRegistered = userDao.register(user);
			
			if (isRegistered) {
				res.setStatus(HttpServletResponse.SC_CREATED);
				res.setContentType("application/json");
				res.getWriter().write("{\"message\":\"Registration successful\"}");
			} else {
				res.sendError(HttpServletResponse.SC_BAD_REQUEST, "Something went wrong");
			}
			
		} catch (SQLException e) {
			throw new ServletException("Error while registering user in database", e);
		}


	}

	private String trimOrEmpty(String value) {
		return value != null ? value.trim() : "";
	}
}
