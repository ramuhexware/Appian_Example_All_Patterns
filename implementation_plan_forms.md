# Implementation Plan - Add Appian UI Forms Showcase

This plan outlines the implementation of Appian UI Forms (SAIL Interfaces) into both the low-code package (`appian-export/`) and the interactive Java web application (`java-application-patterns/`).

## User Review Required

> [!IMPORTANT]
> **Interactive SAIL Simulators**: We will add a new playground section to the Java Web Dashboard that visualizes how Appian renders SAIL interfaces (`AP_LoanRequestForm` and `AP_LoanApprovalForm`), with an interactive toggle to view the raw SAIL expressions. Submitting the forms will dynamically invoke the Java backend APIs to persist and update loan records.

## Proposed Changes

We will introduce Appian UI Forms into the showcase architecture:

```
Appian_Example_All_Patterns/
  ├── java-application-patterns/
  │     └── integration-webapp/
  │           └── src/main/resources/static/
  │                 ├── index.html (Updated to add SAIL Sandbox UI)
  │                 └── css/styles.css (Updated with Appian SAIL styling)
  └── appian-export/
        ├── application/
        │     └── application.xml (Updated to reference interfaces)
        └── content/               <-- NEW folder for Appian interfaces
              ├── AP_LoanRequestForm.xml (NEW - Request Interface XML)
              └── AP_LoanApprovalForm.xml (NEW - Approval Interface XML)
```

---

### Component 1: `appian-export/` (Low-Code Appian Metadata)

We will add the new XML metadata for SAIL forms under a new `content/` folder, and reference them in the application catalog.

#### [NEW] [AP_LoanRequestForm.xml](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/Appian_Research_Notes/Appian_Example_All_Patterns/appian-export/content/AP_LoanRequestForm.xml)
- Contains the XML representation of an Appian Interface object.
- Incorporates the actual SAIL code (using standard fields: `a!formLayout`, `a!sectionLayout`, `a!textField`, `a!floatingPointField`, etc.) that captures applicant details (Name, Email, Amount, Income, Credit Score, Debt, Purpose).

#### [NEW] [AP_LoanApprovalForm.xml](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/Appian_Research_Notes/Appian_Example_All_Patterns/appian-export/content/AP_LoanApprovalForm.xml)
- Contains the XML representation of the Task Form Interface.
- Includes SAIL code with a read-only details layout (`a!readOnlyGridField`) and inputs for underwriter decision (`a!radioButtonField` and `a!paragraphField`).

#### [MODIFY] [application.xml](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/Appian_Research_Notes/Appian_Example_All_Patterns/appian-export/application/application.xml)
- Add references to the new `content` objects (`AP_LoanRequestForm` and `AP_LoanApprovalForm`) so that they are correctly bundled when importing into Appian.

---

### Component 2: `java-application-patterns/` (Interactive Webapp UI)

We will expand the web console to showcase these forms visually and code-wise.

#### [MODIFY] [index.html](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/Appian_Research_Notes/Appian_Example_All_Patterns/java-application-patterns/integration-webapp/src/main/resources/static/index.html)
- Add a new **Appian SAIL Forms Simulator** container (span 2 width).
- Integrate:
  - Form tabs: "AP_LoanRequestForm (Loan Submission)" and "AP_LoanApprovalForm (Underwriter Review)".
  - Mode toggle: "Interactive Form" (visual rendering resembling Appian's actual UI styling) and "SAIL Code View" (with highlighted syntax).
  - Integration logic: Submitting the Request form invokes `/api/loans` (REST POST), and submitting the Approval form sends a decision update to approve/reject the selected loan.

#### [MODIFY] [styles.css](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/Appian_Research_Notes/Appian_Example_All_Patterns/java-application-patterns/integration-webapp/src/main/resources/static/css/styles.css)
- Add styling definitions for Appian SAIL emulation (e.g., Appian's `#092c5c` and `#004b90` branding, form headers, section dividers, clean fields, and responsive columns).
- Add syntax highlighting colors for SAIL code visualization.

---

## Verification Plan

### Automated Package Verification
1. Re-build the parent Maven project:
   ```powershell
   mvn clean package
   ```
2. Verify that downloading the Appian export package zip via the UI includes the new `content/AP_LoanRequestForm.xml` and `content/AP_LoanApprovalForm.xml` paths.

### Manual Verification
1. Run the Spring Boot application:
   ```powershell
   java -jar java-application-patterns/integration-webapp/target/integration-webapp-1.0.0.jar
   ```
2. Navigate to `http://localhost:8080` in the browser.
3. Interact with the new **Appian SAIL Forms Simulator**:
   - Toggle to **SAIL Code View** to verify code readability.
   - Switch back to **Interactive Form**, fill out a mortgage application, and click **Submit**. Check that the database updates in real time.
   - Select a submitted loan from the dropdown in **AP_LoanApprovalForm**, change its decision to APPROVED/REJECTED, add notes, and submit. Verify that the status updates in the database grid.
