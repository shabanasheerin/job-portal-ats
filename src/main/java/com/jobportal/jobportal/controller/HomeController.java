package com.jobportal.jobportal.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "Job Portal ATS API is running. Visit /swagger-ui/index.html to explore the APIs.";
    }
}