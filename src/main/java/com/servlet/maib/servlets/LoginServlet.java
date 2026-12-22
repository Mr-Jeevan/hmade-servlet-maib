package com.servlet.maib.servlets;

import java.io.IOException;
import java.sql.SQLException;

import com.servlet.maib.dao.UserDAO;
import com.servlet.maib.models.UserModel;
import com.servlet.maib.service.TokenService;
import com.servlet.maib.util.PasswordEncryptionUtil;
import com.servlet.maib.util.ResponseUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

	@Override
	public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		req.getRequestDispatcher("login.jsp").forward(req, res);

	}

	@Override
	public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {

		String usernameString = req.getParameter("username");
		String passwordString = req.getParameter("password");

		if (usernameString == null || usernameString.isEmpty()) {
			ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "Username is required");
			return;
		}

		if (passwordString == null || passwordString.isEmpty()) {
			ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "password is required");
			return;
		}


		UserDAO userDao = new UserDAO();

		try {
			UserModel user = userDao.findByUsername(usernameString);
			if (user == null) {
				ResponseUtil.sendJsonError(res, HttpServletResponse.SC_UNAUTHORIZED, "Invalid creds");

			}

			String decryptedPassword = PasswordEncryptionUtil.decrypt(user.getPassword());

			if (passwordString.equals(decryptedPassword)) {

				TokenService tokenService = new TokenService();
				HttpSession oldSession = req.getSession(false);
// deleting token then session
				if (oldSession != null) {
					String oldtoken = (String) oldSession.getAttribute("token");
					Object userId = oldSession.getAttribute("userId");

					if (oldtoken != null && userId instanceof Integer) {
						tokenService.revokeToken(oldtoken, (Integer) userId);
					}
					oldSession.invalidate();
				}

				// creating new session here and adding user objects
				HttpSession session = req.getSession(true);
				session.setAttribute("userId", user.getId());
				session.setAttribute("role", user.getRole());
				session.setAttribute("token", user.getRole());
				

				session.setMaxInactiveInterval(30 * 60);

				res.setStatus(HttpServletResponse.SC_OK);
				res.setContentType("application/json");
				res.setCharacterEncoding("UTF-8");
				res.getWriter().write("{\"message\": \"sign in Succsess\"}");
//				res.sendRedirect(req.getContextPath() + "/dashboard.jsp");
			} else {
				ResponseUtil.sendJsonError(res, HttpServletResponse.SC_UNAUTHORIZED, "Invalid creds");
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
		}

	}

}
