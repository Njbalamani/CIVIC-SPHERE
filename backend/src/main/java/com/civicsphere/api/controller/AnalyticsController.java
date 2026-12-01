package com.civicsphere.api.controller;

import com.civicsphere.service.AnalyticsService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return analyticsService.summary();
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public void csv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=civicsphere-analytics.csv");
        Map<String, Object> summary = analyticsService.summary();
        StringBuilder sb = new StringBuilder("metric,value\n");
        summary.forEach((key, value) -> sb.append(key).append(',').append(String.valueOf(value).replace(",", ";")).append('\n'));
        response.getOutputStream().write(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping(value = "/export.pdf", produces = "application/pdf")
    public void pdf(HttpServletResponse response) throws IOException {
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=civicsphere-analytics.pdf");
        String text = "CivicSphere Analytics Summary\nGenerated: " + java.time.Instant.now()
                + "\n" + analyticsService.summary();
        byte[] pdf = SimplePdf.create(text);
        response.setContentLength(pdf.length);
        response.getOutputStream().write(pdf);
    }
}
