package com.agricarbonx.api;

import com.agricarbonx.config.JwtService;
import com.agricarbonx.dto.LoginRequest;
import com.agricarbonx.dto.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {
	private final AuthenticationManager authenticationManager;
	private final UserDetailsService userDetailsService;
	private final JwtService jwtService;

	public AuthApiController(AuthenticationManager authenticationManager, UserDetailsService userDetailsService,
			JwtService jwtService) {
		this.authenticationManager = authenticationManager;
		this.userDetailsService = userDetailsService;
		this.jwtService = jwtService;
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
		try {
			authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
			UserDetails user = userDetailsService.loadUserByUsername(request.getEmail());
			String role = user.getAuthorities().stream().findFirst().map(a -> a.getAuthority().replace("ROLE_", ""))
					.orElse("USER");
			return ResponseEntity.ok(new LoginResponse(jwtService.generateToken(user), user.getUsername(), role));
		} catch (AuthenticationException ex) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("message", "Invalid email or password, or account is inactive."));
		}
	}

	@PostMapping("/logout")
	public ResponseEntity<Map<String, String>> logout() {
		return ResponseEntity.ok(Map.of("message",
				"Logout successful. Remove the JWT from the client; JWT access tokens are stateless and expire automatically."));
	}
}
