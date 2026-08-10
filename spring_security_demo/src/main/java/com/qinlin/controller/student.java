package com.qinlin.controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/student")
public class student {
    @RequestMapping("/index")
    public String index(){
        return "李四";
    }
}
