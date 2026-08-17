package com.appian.patterns.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Loan {
    private Long id;
    private String applicantName;
    private String email;
    private Double loanAmount;
    private Double annualIncome;
    private Integer creditScore;
    private String purpose;
    private String status;
    private String statusNotes;
    private Double monthlyDebt;
    private Double dtiRatio;
    private String referenceCode;
    private String integrationTypeUsed;
    private LocalDateTime createdAt;
}
