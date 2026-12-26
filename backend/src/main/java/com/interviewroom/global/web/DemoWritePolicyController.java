package com.interviewroom.global.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoWritePolicyController {

    private final DemoWritePolicy demoWritePolicy;

    public DemoWritePolicyController(DemoWritePolicy demoWritePolicy) {
        this.demoWritePolicy = demoWritePolicy;
    }

    @GetMapping("/api/v1/demo/write-policy")
    public ResponseEntity<DemoWritePolicy.Snapshot> getWritePolicy(HttpServletRequest request) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(demoWritePolicy.snapshot(request));
    }
}
