package com.appian.patterns.controller;

import com.appian.patterns.service.PluginSimulationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("/api")
public class ExportZipController {

    private final PluginSimulationService simulationService;

    @Autowired
    public ExportZipController(PluginSimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @PostMapping("/simulation/run")
    public ResponseEntity<PluginSimulationService.SimulationResult> runSimulation(@RequestBody Map<String, Object> payload) {
        String name = (String) payload.getOrDefault("applicantName", "Test User");
        String email = (String) payload.getOrDefault("email", "test@example.com");
        Double loanAmount = Double.valueOf(payload.getOrDefault("loanAmount", 250000.0).toString());
        Double annualIncome = Double.valueOf(payload.getOrDefault("annualIncome", 75000.0).toString());
        Integer creditScore = Integer.valueOf(payload.getOrDefault("creditScore", 720).toString());
        String purpose = (String) payload.getOrDefault("purpose", "Purchase");
        Double monthlyDebt = Double.valueOf(payload.getOrDefault("monthlyDebt", 1200.0).toString());

        PluginSimulationService.SimulationResult result = simulationService.runPluginSimulation(
                name, email, loanAmount, annualIncome, creditScore, purpose, monthlyDebt
        );

        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/export/download")
    public void downloadExportZip(HttpServletResponse response) throws IOException {
        // Resolve appian-export directory path
        File exportDir = new File("../appian-export");
        if (!exportDir.exists() || !exportDir.isDirectory()) {
            exportDir = new File("appian-export");
        }

        if (!exportDir.exists() || !exportDir.isDirectory()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Appian export folder not found in workspace.");
            return;
        }

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/zip");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"appian-export.zip\"");

        try (ZipOutputStream zos = new ZipOutputStream(response.getOutputStream())) {
            zipDirectory(exportDir, exportDir, zos);
            zos.flush();
        }
    }

    private void zipDirectory(File rootDir, File sourceDir, ZipOutputStream zos) throws IOException {
        File[] files = sourceDir.listFiles();
        if (files == null) return;

        byte[] buffer = new byte[1024];
        for (File file : files) {
            // Ignore pre-packaged zip files if any inside the directory
            if (file.getName().endsWith(".zip")) {
                continue;
            }

            if (file.isDirectory()) {
                zipDirectory(rootDir, file, zos);
            } else {
                // Calculate relative path for zip entry structure
                String relativePath = rootDir.toURI().relativize(file.toURI()).getPath();
                ZipEntry entry = new ZipEntry(relativePath);
                zos.putNextEntry(entry);

                try (FileInputStream fis = new FileInputStream(file)) {
                    int len;
                    while ((len = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                    }
                }
                zos.closeEntry();
            }
        }
    }
}
