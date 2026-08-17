package com.freddiemac.appian.plugins;

import com.appiancorp.suiteapi.common.Description;
import com.appiancorp.suiteapi.common.Name;
import com.appiancorp.suiteapi.expression.annotations.Function;
import com.appiancorp.suiteapi.expression.annotations.Parameter;

import java.util.logging.Logger;

@Name("Freddie Mac Expression Functions")
@Description("Custom expression functions to aid Appian processes in calculating mortgage ratios and formatting reference numbers.")
public class FreddieMacFunctions {
    private static final Logger log = Logger.getLogger(FreddieMacFunctions.class.getName());

    @Function
    @Name("fmcCalculateDebtToIncomeRatio")
    @Description("Calculates the Debt-To-Income (DTI) ratio percentage based on monthly debt and monthly income.")
    public static Double fmcCalculateDebtToIncomeRatio(
            @Parameter(name = "monthlyDebt", required = true) Double monthlyDebt,
            @Parameter(name = "monthlyIncome", required = true) Double monthlyIncome) {
        log.info("Executing expression function fmcCalculateDebtToIncomeRatio...");
        if (monthlyDebt == null || monthlyIncome == null || monthlyIncome <= 0.0) {
            return 0.0;
        }
        double ratio = (monthlyDebt / monthlyIncome) * 100.0;
        // Round to 2 decimal places
        return Math.round(ratio * 100.0) / 100.0;
    }

    @Function
    @Name("fmcFormatReferenceNumber")
    @Description("Generates a standardized mortgage application reference code based on purpose and ID.")
    public static String fmcFormatReferenceNumber(
            @Parameter(name = "purpose", required = true) String purpose,
            @Parameter(name = "loanId", required = true) Long loanId) {
        log.info("Executing expression function fmcFormatReferenceNumber...");
        String code = purpose != null ? purpose.trim().toUpperCase() : "LOAN";
        if (code.length() > 4) {
            code = code.substring(0, 4);
        }
        long idVal = loanId != null ? loanId : 0L;
        return String.format("FMC-%s-%07d", code, idVal);
    }
}
