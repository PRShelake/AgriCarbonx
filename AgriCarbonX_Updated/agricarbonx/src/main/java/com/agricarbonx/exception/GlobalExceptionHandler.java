package com.agricarbonx.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.NoHandlerFoundException;
import java.util.NoSuchElementException;

@ControllerAdvice(basePackages = "com.agricarbonx.controller")
public class GlobalExceptionHandler {
	@ExceptionHandler({ IllegalArgumentException.class, IllegalStateException.class, NoSuchElementException.class,
			SecurityException.class })
	public String handleKnown(RuntimeException ex, Model model) {
		model.addAttribute("message", ex.getMessage());
		return "error/500";
	}
}
