package com.appian.patterns.service;

import com.appian.patterns.model.Loan;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class LoanService {
    private final Map<Long, Loan> loanStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1000);

    public LoanService() {
        // Seed with a couple of mock loan records for initial display
        createLoan(Loan.builder()
                .applicantName("Alice Johnson")
                .email("alice@example.com")
                .loanAmount(350000.0)
                .annualIncome(95000.0)
                .creditScore(740)
                .purpose("Purchase")
                .monthlyDebt(1500.0)
                .integrationTypeUsed("SEED_DATA")
                .build());

        createLoan(Loan.builder()
                .applicantName("Bob Smith")
                .email("bob@example.com")
                .loanAmount(250000.0)
                .annualIncome(60000.0)
                .creditScore(640)
                .purpose("Refinance")
                .monthlyDebt(2200.0)
                .integrationTypeUsed("SEED_DATA")
                .build());
    }

    public Loan createLoan(Loan loan) {
        if (loan.getId() == null) {
            loan.setId(idGenerator.incrementAndGet());
        }
        loan.setCreatedAt(LocalDateTime.now());

        // Perform mock underwriting rules
        if (loan.getCreditScore() != null) {
            int score = loan.getCreditScore();
            if (score >= 700) {
                loan.setStatus("APPROVED");
                loan.setStatusNotes("Automated Underwriting: Approved based on strong credit score.");
            } else if (score >= 600) {
                loan.setStatus("MANUAL_REVIEW");
                loan.setStatusNotes("Automated Underwriting: Referred to manual review due to moderate credit score.");
            } else {
                loan.setStatus("REJECTED");
                loan.setStatusNotes("Automated Underwriting: Declined. Credit score below required threshold (600).");
            }
        } else {
            loan.setStatus("MANUAL_REVIEW");
            loan.setStatusNotes("Credit score missing. Directing to manual review.");
        }

        // Calculate DTI ratio if monthly debt and income are provided
        if (loan.getMonthlyDebt() != null && loan.getAnnualIncome() != null && loan.getAnnualIncome() > 0.0) {
            double monthlyIncome = loan.getAnnualIncome() / 12.0;
            double dti = (loan.getMonthlyDebt() / monthlyIncome) * 100.0;
            loan.setDtiRatio(Math.round(dti * 100.0) / 100.0);
        } else {
            loan.setDtiRatio(0.0);
        }

        // Generate reference code
        if (loan.getReferenceCode() == null || loan.getReferenceCode().isEmpty()) {
            String cleanPurpose = loan.getPurpose() != null ? loan.getPurpose().toUpperCase().replaceAll("[^A-Z]", "") : "LOAN";
            if (cleanPurpose.length() > 4) {
                cleanPurpose = cleanPurpose.substring(0, 4);
            }
            loan.setReferenceCode(String.format("FMC-%s-%07d", cleanPurpose, loan.getId()));
        }

        loanStore.put(loan.getId(), loan);
        return loan;
    }

    public Optional<Loan> updateLoanStatus(Long id, String status, String notes, String integrationUsed) {
        Loan loan = loanStore.get(id);
        if (loan != null) {
            loan.setStatus(status);
            loan.setStatusNotes("Manual Review: " + notes);
            if (integrationUsed != null) {
                loan.setIntegrationTypeUsed(integrationUsed);
            }
            return Optional.of(loan);
        }
        return Optional.empty();
    }

    public Optional<Loan> getLoan(Long id) {
        return Optional.ofNullable(loanStore.get(id));
    }

    public Collection<Loan> getAllLoans() {
        // Return sorted list descending by createdAt
        List<Loan> list = new ArrayList<>(loanStore.values());
        list.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        return list;
    }
}
