package com.agricarbonx.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class ErrorController {
	@GetMapping("/error/403")
	public String forbidden() {
		return "error/403";
	}
}
