package com.qqquerx.controller;

import com.qqquerx.service.GreetingService;
import org.springframework.web.bind.annotation.*;

@RestController
public class HelloController {

    private final GreetingService gService;

    public HelloController(GreetingService gService) {
        this.gService = gService;
    }

    @GetMapping("/hello")
    public String hello(@RequestParam(required = false) String name) {
        return gService.greet(name) + "<br>" + gService.randomFact();
    }
}
