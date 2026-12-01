package com.civicsphere.api.controller;

import com.civicsphere.service.GisService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/gis")
@RequiredArgsConstructor
public class GisController {
    private final GisService gisService;

    @GetMapping("/nearby")
    public Object nearby(@RequestParam double latitude, @RequestParam double longitude,
                         @RequestParam(defaultValue = "2000") int radiusMeters,
                         @RequestParam(required = false) String layer) {
        return gisService.nearby(latitude, longitude, radiusMeters, layer);
    }

    @GetMapping("/analytics")
    public Map<String, Object> analytics() {
        return gisService.analytics();
    }
}
