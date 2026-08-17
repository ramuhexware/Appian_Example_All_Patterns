package com.appian.patterns.service;

import org.springframework.stereotype.Service;

import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

@Service
public class PluginSimulationService {

    public static class SimulationResult {
        public List<String> logs = new ArrayList<>();
        public boolean success = false;
        public Long loanId;
        public String status;
        public String notes;
        public Double calculatedDti;
        public String formattedRef;
    }

    public SimulationResult runPluginSimulation(
            String applicantName,
            String email,
            Double loanAmount,
            Double annualIncome,
            Integer creditScore,
            String purpose,
            Double monthlyDebt) {

        SimulationResult result = new SimulationResult();
        result.logs.add("[SIMULATOR] Starting Appian Plugin JAR Class Loading Simulation...");

        // Define expected plugin JAR path
        File jarFile = new File("../appian-plugin/target/appian-plugin-1.0.0.jar");
        if (!jarFile.exists()) {
            // Try secondary path (in case it is run from a different CWD)
            jarFile = new File("java-application-patterns/appian-plugin/target/appian-plugin-1.0.0.jar");
        }

        if (!jarFile.exists()) {
            result.logs.add("[ERROR] Plugin JAR not found at expected path: " + jarFile.getAbsolutePath());
            result.logs.add("[ERROR] Please compile the project first using 'mvn clean package'!");
            return result;
        }

        result.logs.add("[SIMULATOR] Located custom plugin JAR: " + jarFile.getAbsolutePath() + " (" + jarFile.length() + " bytes)");

        try (URLClassLoader classLoader = new URLClassLoader(
                new URL[]{jarFile.toURI().toURL()},
                this.getClass().getClassLoader() // Parent class loader
        )) {
            result.logs.add("[SIMULATOR] Initialized URLClassLoader pointing to plugin JAR.");

            // 1. Load and execute Expression Functions reflectively
            result.logs.add("[SIMULATOR] Loading custom expression functions class: com.freddiemac.appian.plugins.FreddieMacFunctions");
            Class<?> functionsClass = classLoader.loadClass("com.freddiemac.appian.plugins.FreddieMacFunctions");
            result.logs.add("[SIMULATOR] Successfully loaded functions class.");

            // Run DTI calculation function
            Method dtiMethod = functionsClass.getMethod("fmcCalculateDebtToIncomeRatio", Double.class, Double.class);
            result.logs.add("[SIMULATOR] Invoking custom function: fmcCalculateDebtToIncomeRatio(monthlyDebt=" + monthlyDebt + ", monthlyIncome=" + (annualIncome / 12.0) + ")...");
            Double calculatedDti = (Double) dtiMethod.invoke(null, monthlyDebt, annualIncome / 12.0);
            result.calculatedDti = calculatedDti;
            result.logs.add("[SIMULATOR] Function output: DTI Ratio = " + calculatedDti + "%");

            // Run code formatter function
            Method refMethod = functionsClass.getMethod("fmcFormatReferenceNumber", String.class, Long.class);
            result.logs.add("[SIMULATOR] Invoking custom function: fmcFormatReferenceNumber(purpose='" + purpose + "', tempId=4095)...");
            String refNum = (String) refMethod.invoke(null, purpose, 4095L);
            result.formattedRef = refNum;
            result.logs.add("[SIMULATOR] Function output: Reference Code = " + refNum);

            // 2. Load and execute Custom Smart Service reflectively
            result.logs.add("[SIMULATOR] Loading custom Smart Service class: com.freddiemac.appian.plugins.UnderwritingSmartService");
            Class<?> smartServiceClass = classLoader.loadClass("com.freddiemac.appian.plugins.UnderwritingSmartService");
            result.logs.add("[SIMULATOR] Successfully loaded Smart Service class.");

            Object smartServiceInstance = smartServiceClass.getDeclaredConstructor().newInstance();
            result.logs.add("[SIMULATOR] Created instance of UnderwritingSmartService.");

            // Reflectively set input fields via setters
            result.logs.add("[SIMULATOR] Reflectively setting input parameters...");
            setReflectiveProperty(smartServiceInstance, smartServiceClass, "ApplicantName", String.class, applicantName, result.logs);
            setReflectiveProperty(smartServiceInstance, smartServiceClass, "Email", String.class, email, result.logs);
            setReflectiveProperty(smartServiceInstance, smartServiceClass, "LoanAmount", Double.class, loanAmount, result.logs);
            setReflectiveProperty(smartServiceInstance, smartServiceClass, "AnnualIncome", Double.class, annualIncome, result.logs);
            setReflectiveProperty(smartServiceInstance, smartServiceClass, "CreditScore", Integer.class, creditScore, result.logs);
            setReflectiveProperty(smartServiceInstance, smartServiceClass, "Purpose", String.class, purpose, result.logs);
            setReflectiveProperty(smartServiceInstance, smartServiceClass, "ClientServiceUrl", String.class, "http://localhost:8080", result.logs);

            // Run the Smart Service
            result.logs.add("[SIMULATOR] Invoking AppianSmartService.run() standard execution lifecycle node...");
            Method runMethod = smartServiceClass.getMethod("run");
            runMethod.invoke(smartServiceInstance);
            result.logs.add("[SIMULATOR] Smart Service execution completed.");

            // Retrieve outputs from smart service reflectively
            result.logs.add("[SIMULATOR] Reflectively fetching output parameters...");
            result.loanId = (Long) getReflectiveProperty(smartServiceInstance, smartServiceClass, "LoanId", result.logs);
            result.status = (String) getReflectiveProperty(smartServiceInstance, smartServiceClass, "EvaluationStatus", result.logs);
            result.notes = (String) getReflectiveProperty(smartServiceInstance, smartServiceClass, "EvaluationNotes", result.logs);
            String timestamp = (String) getReflectiveProperty(smartServiceInstance, smartServiceClass, "Timestamp", result.logs);

            result.logs.add("[SIMULATOR] Output -> Loan ID: " + result.loanId);
            result.logs.add("[SIMULATOR] Output -> Evaluation Status: " + result.status);
            result.logs.add("[SIMULATOR] Output -> Evaluation Notes: " + result.notes);
            result.logs.add("[SIMULATOR] Output -> Timestamp: " + timestamp);
            result.success = true;

        } catch (Exception e) {
            result.logs.add("[ERROR] Simulation failed due to classloader/reflection exception: " + e.getMessage());
            Throwable cause = e.getCause();
            if (cause != null) {
                result.logs.add("[ERROR] Cause: " + cause.getMessage());
            }
            e.printStackTrace();
        }

        return result;
    }

    private void setReflectiveProperty(Object obj, Class<?> clazz, String propName, Class<?> paramType, Object value, List<String> logs) throws Exception {
        Method setter = clazz.getMethod("set" + propName, paramType);
        setter.invoke(obj, value);
        logs.add("  - Set Input: " + propName + " = " + value);
    }

    private Object getReflectiveProperty(Object obj, Class<?> clazz, String propName, List<String> logs) throws Exception {
        Method getter = clazz.getMethod("get" + propName);
        Object val = getter.invoke(obj);
        logs.add("  - Retrieved Output: " + propName + " = " + val);
        return val;
    }
}
