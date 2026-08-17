package com.appian.patterns.struts;

import com.appian.patterns.model.Loan;
import com.appian.patterns.service.LoanService;
import org.apache.struts2.ActionSupport;
import org.apache.struts2.ServletActionContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

public class LoanAction extends ActionSupport {

    // Struts action parameters populated via request
    private String applicantName;
    private String email;
    private Double loanAmount;
    private Double annualIncome;
    private Integer creditScore;
    private String purpose;

    @Override
    public String execute() throws Exception {
        HttpServletResponse response = ServletActionContext.getResponse();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            // Retrieve Spring bean from Servlet Context
            LoanService loanService = WebApplicationContextUtils
                    .getRequiredWebApplicationContext(ServletActionContext.getServletContext())
                    .getBean(LoanService.class);

            Loan loan = Loan.builder()
                    .applicantName(applicantName)
                    .email(email)
                    .loanAmount(loanAmount)
                    .annualIncome(annualIncome)
                    .creditScore(creditScore)
                    .purpose(purpose)
                    .integrationTypeUsed("STRUTS_2_ACTION")
                    .build();

            Loan savedLoan = loanService.createLoan(loan);

            String jsonResponse = String.format(
                "{\"status\":\"%s\",\"source\":\"Struts 2 Action (LoanAction)\",\"loanId\":%d,\"referenceCode\":\"%s\",\"statusNotes\":\"%s\",\"timestamp\":\"%s\"}",
                savedLoan.getStatus(),
                savedLoan.getId(),
                savedLoan.getReferenceCode(),
                savedLoan.getStatusNotes(),
                savedLoan.getCreatedAt()
            );

            out.print(jsonResponse);

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"status\":\"ERROR\",\"message\":\"Struts processing error: " + e.getMessage() + "\"}");
        }

        return NONE; // Return NONE to indicate we wrote the response directly
    }

    // Getters and Setters for Struts parameters

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Double getLoanAmount() {
        return loanAmount;
    }

    public void setLoanAmount(Double loanAmount) {
        this.loanAmount = loanAmount;
    }

    public Double getAnnualIncome() {
        return annualIncome;
    }

    public void setAnnualIncome(Double annualIncome) {
        this.annualIncome = annualIncome;
    }

    public Integer getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(Integer creditScore) {
        this.creditScore = creditScore;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
}
