package com.appian.patterns.soap;

import com.appian.patterns.model.Loan;
import com.appian.patterns.service.LoanService;
import com.freddiemac.loan_orchestration.soap.GetLoanDetailsRequest;
import com.freddiemac.loan_orchestration.soap.GetLoanDetailsResponse;
import com.freddiemac.loan_orchestration.soap.EvaluateLoanCreditRequest;
import com.freddiemac.loan_orchestration.soap.EvaluateLoanCreditResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.util.Optional;

@Endpoint
public class LoanSoapEndpoint {
    private static final String NAMESPACE_URI = "http://freddiemac.com/loan-orchestration/soap";

    private final LoanService loanService;

    @Autowired
    public LoanSoapEndpoint(LoanService loanService) {
        this.loanService = loanService;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getLoanDetailsRequest")
    @ResponsePayload
    public GetLoanDetailsResponse getLoanDetails(@RequestPayload GetLoanDetailsRequest request) {
        GetLoanDetailsResponse response = new GetLoanDetailsResponse();
        Optional<Loan> loanOpt = loanService.getLoan(request.getLoanId());

        if (loanOpt.isPresent()) {
            Loan loan = loanOpt.get();
            response.setLoanId(loan.getId());
            response.setApplicantName(loan.getApplicantName());
            response.setAmount(loan.getLoanAmount() != null ? loan.getLoanAmount() : 0.0);
            response.setCreditScore(loan.getCreditScore() != null ? loan.getCreditScore() : 0);
            response.setStatus(loan.getStatus());
            response.setStatusNotes(loan.getStatusNotes());
        } else {
            response.setLoanId(request.getLoanId());
            response.setApplicantName("NOT FOUND");
            response.setAmount(0.0);
            response.setCreditScore(0);
            response.setStatus("NON_EXISTENT");
            response.setStatusNotes("Loan not found in system.");
        }
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "evaluateLoanCreditRequest")
    @ResponsePayload
    public EvaluateLoanCreditResponse evaluateLoanCredit(@RequestPayload EvaluateLoanCreditRequest request) {
        Loan loan = Loan.builder()
                .applicantName(request.getApplicantName())
                .email(request.getEmail())
                .loanAmount(request.getLoanAmount())
                .annualIncome(request.getAnnualIncome())
                .creditScore(request.getCreditScore())
                .purpose(request.getPurpose())
                .integrationTypeUsed("SOAP_SERVICE")
                .build();

        Loan savedLoan = loanService.createLoan(loan);

        EvaluateLoanCreditResponse response = new EvaluateLoanCreditResponse();
        response.setLoanId(savedLoan.getId());
        response.setCreditScore(savedLoan.getCreditScore());
        response.setStatus(savedLoan.getStatus());
        response.setStatusNotes(savedLoan.getStatusNotes());

        return response;
    }
}
