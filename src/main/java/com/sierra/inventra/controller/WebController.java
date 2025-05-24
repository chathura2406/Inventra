package com.sierra.inventra.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {
    
    @GetMapping(value = {"/", "/coo", "/sm"})
    public String forward() {
        return "forward:/index.html";
    }

    @GetMapping(value = "/error")
    public String handleError() {
        return "forward:/index.html";
    }
} 