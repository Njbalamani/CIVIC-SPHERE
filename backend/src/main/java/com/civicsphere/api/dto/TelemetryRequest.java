package com.civicsphere.api.dto;

public record TelemetryRequest(String deviceKey, String metricName, Number metricValue, String unit, String secret) {}
