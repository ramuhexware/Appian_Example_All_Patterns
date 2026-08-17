# Implementation Plan - Appian Integration Patterns Showcase (Folder Separation)

This plan outlines the design and implementation of two distinct root-level directories inside the workspace `c:\ramu\Project_Assignment\RapidX\FreddeMac_Project_RapidX\Work\Appian_Research_Notes\Appian_Example_All_Patterns`:

1. **`java-application-patterns/`**: Contains the complete Java codebase demonstrating the integration endpoints (REST, SOAP, Servlets, Struts, JARs, Plugins).
2. **`appian-export/`**: Contains the Appian low-code export metadata XML files (CDT, Connected System, Integrations, Process Model, Application package) and a ready-to-import `appian-export.zip` file.

---

## Workspace Directory Structure

```
Appian_Example_All_Patterns/
  ├── java-application-patterns/             <-- Java Code Folder
  │     ├── pom.xml (Parent POM)
  │     ├── appian-mock-sdk/ (Module)
  │     ├── appian-plugin/ (Module)
  │     └── integration-webapp/ (Module)
  └── appian-export/                         <-- Appian Low-Code Folder
        ├── application/
        ├── connectedSystem/
        ├── datatype/
        ├── integration/
        ├── processModel/
        └── appian-export.zip (Packaged ZIP)
```

---

## Detailed Directory Details

### Directory 1: `java-application-patterns/`

This is a multi-module Maven project structured as follows:

*   **`appian-mock-sdk`**: Provides the mock Appian Suite API and Integration SDK annotations and classes so that all code compiles without proprietary external dependencies.
*   **`appian-plugin`**: OSGi custom plugin compiling to `appian-plugin.jar` with `appian-plugin.xml` defining a **Smart Service** and **Expression Functions**.
*   **`integration-webapp`**: Spring Boot application running on port 8080. It exposes:
    *   **REST API**: `/api/loans` (JSON)
    *   **SOAP API**: `/ws/loans` (XML, with auto-generated classes from `loans.xsd` and WSDL publication).
    *   **Web Servlets**: `/servlet/it-setup` and `/servlet/hr-review` (direct servlet patterns).
    *   **Struts 2 Action**: `/struts/loanAction.action` (Struts 2 filter dispatcher and direct JSON/text responses).
    *   **Interactive Simulation**: Reflectively loads the built `appian-plugin.jar` and runs the underwriting smart service and functions, logging results to the UI console.
    *   **Dashboard UI**: Dark-themed modern glassmorphic web portal to run tests and download the Appian Export ZIP.

### Directory 2: `appian-export/`

Contains the XML representation of Appian objects modeling the low-code integration system:

*   **`application/application.xml`**: Wraps and lists all objects.
*   **`datatype/AP_LoanApplication.xsd`**: CDT schema matching the database table structures.
*   **`connectedSystem/AP_HTTP_ConnectedSystem.xml`**: HTTP connected system representing the backend host connection.
*   **`integration/`**:
    *   `AP_SubmitLoanREST.xml`: POST call to REST API.
    *   `AP_GetLoanREST.xml`: GET call to REST API.
    *   `AP_SubmitLoanSOAP.xml`: SOAP POST envelope evaluating loan credit.
    *   `AP_GetLoanSOAP.xml`: SOAP GET envelope retrieving loan details.
    *   `AP_ITSetupServlet.xml`: POST call to Web Servlet.
    *   `AP_SubmitLoanStruts.xml`: POST call to Struts Action.
*   **`processModel/AP_UnifiedPatternsWorkflow.xml`**: Process model invoking the plugin's Custom Smart Service, expressions, and integrations.
*   **`appian-export.zip`**: A zip file compiling the folder's structure for direct Appian upload.

---

## Technical Details & Refinements

During the compilation and verification phase, the following technical alignment changes were performed:
1. **Struts 2 Upgrade (`7.0.0`)**: In Spring Boot 3.3.2 (which utilizes the `jakarta.servlet` namespace), Struts 2 version `6.x` suffered class compatibility issues. Upgraded `struts2-core` to `7.0.0` which natively targets Jakarta EE 10.
2. **ActionSupport Import Shift**: The imports inside `LoanAction.java` were updated to use the new `org.apache.struts2.ActionSupport` location rather than the legacy `com.opensymphony.xwork2` package.
3. **JSP API Dependency**: Added `jakarta.servlet.jsp-api` version `3.1.1` to the POM configuration to resolve a runtime `ClassNotFoundException` for `JspWriter` triggered during Struts template manager loading.
4. **Struts Mapping Namespace**: The action package namespace in `struts.xml` was changed from `/` to `/struts` to match the dispatcher's URL pattern in `ServletConfig.java` (`/struts/*`), resolving action mapping lookup mismatches.

---

## Proposed Changes

### 1. Root Java Maven Parent
#### [NEW] [java-application-patterns/pom.xml](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/Appian_Research_Notes/Appian_Example_All_Patterns/java-application-patterns/pom.xml)

### 2. Module: `java-application-patterns/appian-mock-sdk`
#### [NEW] [java-application-patterns/appian-mock-sdk/pom.xml](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/Appian_Research_Notes/Appian_Example_All_Patterns/java-application-patterns/appian-mock-sdk/pom.xml)
#### [NEW] Mock Appian SDK classes (Annotations, Base Smart Service, Exceptions).

### 3. Module: `java-application-patterns/appian-plugin`
#### [NEW] [java-application-patterns/appian-plugin/pom.xml](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/Appian_Research_Notes/Appian_Example_All_Patterns/java-application-patterns/appian-plugin/pom.xml)
#### [NEW] [appian-plugin.xml](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/Appian_Research_Notes/Appian_Example_All_Patterns/java-application-patterns/appian-plugin/src/main/resources/appian-plugin.xml)
#### [NEW] `UnderwritingSmartService.java` and `FreddieMacFunctions.java`.

### 4. Module: `java-application-patterns/integration-webapp`
#### [NEW] [java-application-patterns/integration-webapp/pom.xml](file:///c:/ramu/Project_Assignment/RapidX/FreddeMac_Project_RapidX/Work/Appian_Research_Notes/Appian_Example_All_Patterns/java-application-patterns/integration-webapp/pom.xml)
#### [NEW] `WebServiceConfig.java`, `ServletConfig.java`, `loans.xsd`.
#### [NEW] Endpoints: `LoanRestController.java`, `LoanSoapEndpoint.java`, `ITSetupServlet.java`, `HRReviewServlet.java`, `LoanAction.java`.
#### [NEW] `PluginSimulationService.java` (loads plugin JAR, executes and records stdout).
#### [NEW] `ExportZipController.java` (packages `appian-export/` to zip and serves it to UI).
#### [NEW] Stunning UI: `index.html` and `styles.css`.

### 5. Folder: `appian-export/`
#### [NEW] XML files for Appian application metadata, custom data type (XSD), HTTP Connected System, Integrations, and Process Model.
#### [NEW] PowerShell packaging step inside our build script to zip this folder to `appian-export/appian-export.zip`.

---

## Verification Plan

### Automated Build Verification
1. Run `mvn clean package` under `java-application-patterns/`.
2. Confirm compilation and that `appian-plugin-1.0.0.jar` is copied into the webapp's dependencies/runtime paths.

### Runtime Verification
1. Launch:
   ```powershell
   java -jar java-application-patterns/integration-webapp/target/integration-webapp-1.0.0.jar
   ```
2. Interact with the premium dashboard at `http://localhost:8080` to verify REST, SOAP, Servlets, Struts, JAR simulation, and Appian zip download. All integrations execute and persist records successfully.
