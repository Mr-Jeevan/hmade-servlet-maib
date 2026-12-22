package com.servlet.maib.servlets;

import java.io.IOException;
import java.sql.SQLException;

import com.servlet.maib.dao.UserDAO;
import com.servlet.maib.models.UserModel;
import com.servlet.maib.util.ResponseUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/users?*")
public class UserServlet extends HttpServlet {

	@Override
	public void doPut(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException{

		int userId = Integer.valueOf(req.getParameter("userId"));

		String fullnameString = req.getParameter("fullname");
		String emaiString = req.getParameter("email");

		// fuull name validation
		if (fullnameString.length() < 2 || fullnameString.length() > 100
				|| !fullnameString.matches("^[a-zA-Z\\s.]+$")) {
			ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST,
					"fullname should be min 2 and max 100 and no special characters allowed");
			return;
		}

		// Email validation
		if (emaiString.length() > 120 || !emaiString.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
			ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "enter a valid email address.");
			return;
		}


		UserDAO userDao = new UserDAO();
		try {
			UserModel user = userDao.findByUserId(userId);

			if (!(user != null)) {
				ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "User Id Not Exists");
			}

			boolean isUpdated = userDao.profileUpdate(userId, fullnameString, emaiString);
			
			if (isUpdated) {
				res.setStatus(HttpServletResponse.SC_OK);
				res.setContentType("application/json");
				res.setCharacterEncoding("UTF-8");
				res.getWriter().write("{\"message\": \"Update Success\"}");
			}
			ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "update failed");

		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	
	@Override
	protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
		int id = Integer.parseInt(req.getParameter("id"));

		try {
			UserDAO userDao = new UserDAO();
			boolean deleted = userDao.deleteById(id);

			if (deleted) {
				res.setStatus(HttpServletResponse.SC_OK);
				res.setContentType("application/json");
				res.setCharacterEncoding("UTF-8");
				res.getWriter().write("{\"message\": \"Update Success\"}");
			} else {
				ResponseUtil.sendJsonError(res, HttpServletResponse.SC_BAD_REQUEST, "delete failed");
			}


		} catch (SQLException e) {
			res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			res.getWriter().write(e.getMessage());
		}
	}
	
}
