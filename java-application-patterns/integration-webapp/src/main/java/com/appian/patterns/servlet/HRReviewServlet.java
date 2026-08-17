package com.appian.patterns.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

public class HRReviewServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/plain");
        PrintWriter out = resp.getWriter();
        out.println("HR Review Servlet is active. Send a POST request with 'applicantName' and 'email' parameters.");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("applicantName");
        String email = req.getParameter("email");

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        if (name == null || email == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"status\":\"ERROR\",\"message\":\"Missing parameters 'applicantName' or 'email'\"}");
            return;
        }

        log("HR Review Servlet: Processing onboarding for: " + name);
        String hrCode = "HR-" + name.substring(0, Math.min(3, name.length())).toUpperCase() + "-" + (int)(Math.random() * 10000);
        
        String jsonResponse = String.format(
            "{\"status\":\"SUCCESS\",\"source\":\"Web Servlet (HRReviewServlet)\",\"applicantName\":\"%s\",\"hrReferenceCode\":\"%s\",\"message\":\"HR Onboarding verification registered.\",\"timestamp\":\"%s\"}",
            name, hrCode, java.time.LocalDateTime.now()
        );
        out.print(jsonResponse);
    }
}
