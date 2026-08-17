package com.freddiemac.appian.plugins;

import com.appiancorp.suiteapi.common.Description;
import com.appiancorp.suiteapi.common.Name;
import com.appiancorp.suiteapi.process.exceptions.SmartServiceException;
import com.appiancorp.suiteapi.process.framework.AppianSmartService;
import com.appiancorp.suiteapi.process.framework.Input;
import com.appiancorp.suiteapi.process.framework.Output;
import com.appiancorp.suiteapi.process.framework.Required;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Name("Freddie Mac Underwriting Service")
@Description("Custom Smart Service to evaluate a loan application by integrating with the Freddie Mac Underwriting API.")
public class UnderwritingSmartService extends AppianSmartService {

    private String applicantName;
    private String email;
    private Double loanAmount;
    private Double annualIncome;
    private Integer creditScore;
    private String purpose;
    private String clientServiceUrl;

    // Outputs
    private Long loanId;
    private String evaluationStatus;
    private String evaluationNotes;
    private String timestamp;

    @Override
    public void run() throws SmartServiceException {
        log.info("Executing Freddie Mac Underwriting Smart Service...");
        
        if (clientServiceUrl == null || clientServiceUrl.trim().isEmpty()) {
            throw new SmartServiceException("CONFIG_ERROR", "Client Service URL is not configured.");
        }

        try {
            // Construct JSON request body manually to avoid external libraries in Appian plugin
            String jsonBody = String.format(
                "{\"applicantName\":\"%s\",\"email\":\"%s\",\"loanAmount\":%s,\"annualIncome\":%s,\"creditScore\":%d,\"purpose\":\"%s\"}",
                escapeJson(applicantName),
                escapeJson(email),
                loanAmount != null ? loanAmount.toString() : "0.0",
                annualIncome != null ? annualIncome.toString() : "0.0",
                creditScore != null ? creditScore : 0,
                escapeJson(purpose)
            );

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(clientServiceUrl.trim() + "/api/loans"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 201 || response.statusCode() == 200) {
                String body = response.body();
                this.loanId = parseLongJsonField(body, "id");
                this.evaluationStatus = parseStringJsonField(body, "status");
                this.evaluationNotes = parseStringJsonField(body, "statusNotes");
                this.timestamp = parseStringJsonField(body, "createdAt");
            } else {
                this.evaluationStatus = "ERROR";
                this.evaluationNotes = "Server returned status code: " + response.statusCode() + " - " + response.body();
                throw new SmartServiceException("API_ERROR", "Evaluation API returned code: " + response.statusCode());
            }

        } catch (Exception e) {
            this.evaluationStatus = "ERROR";
            this.evaluationNotes = "Exception contacting underwriting service: " + e.getMessage();
            throw new SmartServiceException("EXECUTION_FAILURE", e.getMessage(), e);
        }
    }

    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private Long parseLongJsonField(String json, String fieldName) {
        try {
            String pattern = "\"" + fieldName + "\":";
            int index = json.indexOf(pattern);
            if (index == -1) return null;
            int start = index + pattern.length();
            int end = json.indexOf(",", start);
            if (end == -1) end = json.indexOf("}", start);
            String val = json.substring(start, end).trim();
            return Long.parseLong(val);
        } catch (Exception e) {
            return null;
        }
    }

    private String parseStringJsonField(String json, String fieldName) {
        try {
            String pattern = "\"" + fieldName + "\":\"";
            int index = json.indexOf(pattern);
            if (index == -1) {
                pattern = "\"" + fieldName + "\":";
                int altIndex = json.indexOf(pattern);
                if (altIndex == -1) return null;
                int start = altIndex + pattern.length();
                int end = json.indexOf(",", start);
                if (end == -1) end = json.indexOf("}", start);
                String val = json.substring(start, end).trim();
                if ("null".equals(val)) return null;
                return val;
            }
            int start = index + pattern.length();
            int end = json.indexOf("\"", start);
            return json.substring(start, end);
        } catch (Exception e) {
            return null;
        }
    }

    // Getters and Setters with Annotations

    @Input(required = Required.ALWAYS)
    @Name("Applicant Name")
    public void setApplicantName(String val) { this.applicantName = val; }
    public String getApplicantName() { return applicantName; }

    @Input(required = Required.ALWAYS)
    @Name("Email")
    public void setEmail(String val) { this.email = val; }
    public String getEmail() { return email; }

    @Input(required = Required.ALWAYS)
    @Name("Loan Amount")
    public void setLoanAmount(Double val) { this.loanAmount = val; }
    public Double getLoanAmount() { return loanAmount; }

    @Input(required = Required.ALWAYS)
    @Name("Annual Income")
    public void setAnnualIncome(Double val) { this.annualIncome = val; }
    public Double getAnnualIncome() { return annualIncome; }

    @Input(required = Required.ALWAYS)
    @Name("Credit Score")
    public void setCreditScore(Integer val) { this.creditScore = val; }
    public Integer getCreditScore() { return creditScore; }

    @Input(required = Required.ALWAYS)
    @Name("Purpose")
    public void setPurpose(String val) { this.purpose = val; }
    public String getPurpose() { return purpose; }

    @Input(required = Required.ALWAYS)
    @Name("Client Service URL")
    public void setClientServiceUrl(String val) { this.clientServiceUrl = val; }
    public String getClientServiceUrl() { return clientServiceUrl; }

    @Output
    @Name("Loan ID")
    public Long getLoanId() { return loanId; }

    @Output
    @Name("Evaluation Status")
    public String getEvaluationStatus() { return evaluationStatus; }

    @Output
    @Name("Evaluation Notes")
    public String getEvaluationNotes() { return evaluationNotes; }

    @Output
    @Name("Timestamp")
    public String getTimestamp() { return timestamp; }
}
