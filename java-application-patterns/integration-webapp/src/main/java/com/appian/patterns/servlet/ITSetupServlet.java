package com.appian.patterns.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

public class ITSetupServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/plain");
        PrintWriter out = resp.getWriter();
        out.println("IT Setup Servlet is active. Send a POST request with 'applicantName' and 'email' parameters to trigger environment provisioning.");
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

        // Simulating IT setup work (adding directory entries, provisioning mailboxes)
        log("IT Setup Servlet: Triggered workspace setup for: " + name + " (" + email + ")");
        
        String jsonResponse = String.format(
            "{\"status\":\"SUCCESS\",\"source\":\"Web Servlet (ITSetupServlet)\",\"applicantName\":\"%s\",\"email\":\"%s\",\"message\":\"Workspace provisioning completed successfully.\",\"timestamp\":\"%s\"}",
            name, email, java.time.LocalDateTime.now()
        );
        out.print(jsonResponse);
    }
}
