
package com.agricarbonx.config;

import com.agricarbonx.repository.UserRepository;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// Load user and check account status
	@Bean
	UserDetailsService userDetailsService(UserRepository users) {

		return email -> users.findByEmail(email.trim().toLowerCase())
				.map(u -> User.withUsername(u.getEmail()).password(u.getPassword()).roles(u.getRole().name())
						.disabled(!u.isActive()).build())
				.orElseThrow(() -> new UsernameNotFoundException("Account not found"));
	}

	@Bean
	@Order(2)
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

		return http.authorizeHttpRequests(a -> a

				.requestMatchers("/", "/about", "/contact", "/login", "/register", "/css/**", "/images/**",
						"/uploads/**", "/error")
				.permitAll()

				.requestMatchers("/admin/**").hasRole("ADMIN")

				.requestMatchers("/farmer/**").hasRole("FARMER")

				.anyRequest().authenticated())

				.formLogin(f -> f.loginPage("/login").loginProcessingUrl("/login")
						.defaultSuccessUrl("/after-login", true).failureUrl("/login?error=true").permitAll())

				.logout(l -> l.logoutSuccessUrl("/").permitAll())

				.exceptionHandling(e -> e.accessDeniedPage("/error/403"))

				.build();
	}
}
