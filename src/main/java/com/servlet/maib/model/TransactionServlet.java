package com.servlet.maib.model;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/transaction")
public class TransactionServlet extends HttpServlet {

	@Override
	public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
		res.sendRedirect(req.getContextPath() + "/transaction.jsp");
	}

	@Override
	public void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {

		String userIdString = req.getParameter("userId");
		String senderAddressString = req.getParameter("senderAddress");
		String benAccntNumString = req.getParameter("benAccntNum");
		String benAddressString = req.getParameter("benAddress");
		String txnTypeString = req.getParameter("transactionType");
		String amountString = req.getParameter("amount");
		String purposeString = req.getParameter("purpose");
		String remarkString = req.getParameter("remarks");
		String channelString = req.getParameter("channel");
		String descriptionString = req.getParameter("description");

		Transaction transaction = new Transaction();

	}

}
