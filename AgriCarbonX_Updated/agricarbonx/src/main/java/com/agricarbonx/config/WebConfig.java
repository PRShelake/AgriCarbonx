package com.agricarbonx.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;
import java.nio.file.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {
	@Value("${app.upload.dir:uploads}")
	private String uploadDir;

	public void addResourceHandlers(ResourceHandlerRegistry r) {
		try {
			String path = Paths.get(uploadDir).toAbsolutePath().toUri().toString();
			r.addResourceHandler("/uploads/**").addResourceLocations(path);
		} catch (Exception ignored) {
		}
	}
}
