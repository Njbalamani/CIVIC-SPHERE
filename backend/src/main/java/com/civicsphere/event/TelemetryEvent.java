package com.civicsphere.event;

public record TelemetryEvent(String deviceKey, String metricName, double value, String unit, boolean simulated) {}
