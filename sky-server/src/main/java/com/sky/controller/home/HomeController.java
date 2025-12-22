package com.sky.controller.home;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping(value = "/", produces = "text/plain;charset=UTF-8")
    public String home() {
        return "杨楠大sb 哈哈";
    }

    @GetMapping("/ping")
    public String ping() {
        return "haha ";
    }
}
