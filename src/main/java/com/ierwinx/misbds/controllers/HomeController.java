package com.ierwinx.misbds.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@Controller
public class HomeController {
    
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("proyecto", "Escuelita del pueblito");
        return "home";
    }
    
    @PostMapping("/login")
    public String login() {
        return "home";
    }
    

}
