package com.agricarbonx.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {
	                                                                                                                                                 
	@GetMapping({ "/", "/about", "/contact" })
	
	public String pages(org.springframework.ui.Model m, jakarta.servlet.http.HttpServletRequest r) {
		
		String uri = r.getRequestURI();
		// ternary operator
		return uri.equals("/about") ? "public/about" : uri.equals("/contact") ? "public/contact" : "public/home";
	}
                                                         
	@PostMapping("/contact")
	public String contact(org.springframework.ui.Model m) {
		m.addAttribute("success", "Thank you. Your message has been received.");
		return "public/contact";
	}

	                                                                                                          
	@GetMapping("/after-login")
	public String after(org.springframework.security.core.Authentication a) {
		return a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"))
				? "redirect:/admin/dashboard"
				: "redirect:/farmer/dashboard";
	}
}
