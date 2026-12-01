package com.civicsphere.event;

public record RequestStatusEvent(Long requestId, String requestNumber, String status, Long citizenId) {}
