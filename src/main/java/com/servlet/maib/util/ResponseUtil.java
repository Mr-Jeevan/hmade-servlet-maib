package com.servlet.maib.util;

import java.io.IOException;

import jakarta.servlet.http.HttpServletResponse;

public class ResponseUtil {

	public static void sendJsonError( HttpServletResponse res, int status, String message) throws IOException {

		res.setStatus(status);
		res.setContentType("application/json");
		res.setCharacterEncoding("UTF-8");
		
		String json = String.format("{\"status\":%d,\"message\":\"%s\"}", status, message);

		res.getWriter().write(json);
	}

}
