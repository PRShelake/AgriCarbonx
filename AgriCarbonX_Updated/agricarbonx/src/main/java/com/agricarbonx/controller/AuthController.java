package com.agricarbonx.controller;

import com.agricarbonx.dto.RegistrationDto;
import com.agricarbonx.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService a) {
        auth = a;
    }

    @GetMapping("/login")
    public String login() {
        return "public/login";
    }

    @GetMapping("/register")
    public String register(Model m) {
        m.addAttribute("form", new RegistrationDto());
        return "public/register";
    }

    @PostMapping("/register")
    public String save(@Valid @ModelAttribute("form") RegistrationDto dto,
                       BindingResult result, RedirectAttributes ra) {

        if (dto.getPassword() != null
                && !dto.getPassword().equals(dto.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }
        if (result.hasErrors()) {
            return "public/register";
        }
        try {
            auth.register(dto);
            ra.addFlashAttribute("success", "Registration successful. Please log in.");
            return "redirect:/login";
        } catch (RuntimeException e) {
            result.reject("registration", e.getMessage());
            return "public/register";
        }
    }
}