package com.agricarbonx.config;

import com.agricarbonx.entity.AppSetting;
import com.agricarbonx.entity.Role;
import com.agricarbonx.entity.User;
import com.agricarbonx.repository.SettingRepository;
import com.agricarbonx.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

	@Value("${app.bootstrap-admin.email:}")
	private String adminEmail;

	@Value("${app.bootstrap-admin.password:}")
	private String adminPassword;

	@Bean
	CommandLineRunner seed(UserRepository users, SettingRepository settings, PasswordEncoder encoder) {
		return args -> {
			if (settings.findById(1L).isEmpty()) {
				settings.save(new AppSetting());
			}
			if (adminEmail != null && !adminEmail.isBlank() && adminPassword != null && !adminPassword.isBlank()
					&& users.findByEmail(adminEmail).isEmpty()) {
				User admin = new User();
				admin.setFullName("AgriCarbonX Administrator");
				admin.setEmail(adminEmail.trim().toLowerCase());
				admin.setPassword(encoder.encode(adminPassword));
				admin.setRole(Role.ADMIN);
				users.save(admin);
			}
		};
	}
}
