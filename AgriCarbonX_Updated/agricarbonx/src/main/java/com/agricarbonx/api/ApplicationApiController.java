package com.agricarbonx.api;

import com.agricarbonx.dto.ApplicationApiRequest;
import com.agricarbonx.dto.ApplicationApiResponse;
import com.agricarbonx.dto.ApplicationReviewRequest;
import com.agricarbonx.service.ApplicationManagementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApplicationApiController {
	private final ApplicationManagementService service;

	public ApplicationApiController(ApplicationManagementService service) {
		this.service = service;
	}

	// Farmer CRUD: a farmer can only access their own applications.
	@GetMapping("/farmer/applications")
	public List<ApplicationApiResponse> myApplications(Authentication auth) {
		return service.findMine(auth.getName());
	}

	@PostMapping("/farmer/applications")
	public ResponseEntity<ApplicationApiResponse> create(@Valid @RequestBody ApplicationApiRequest request,
			Authentication auth) {
		return ResponseEntity.status(HttpStatus.CREATED).body(service.create(auth.getName(), request));
	}

	@GetMapping("/farmer/applications/{id}")
	public ApplicationApiResponse myApplication(@PathVariable Long id, Authentication auth) {
		return service.findMineById(id, auth.getName());
	}

	@PutMapping("/farmer/applications/{id}")
	public ApplicationApiResponse update(@PathVariable Long id, @Valid @RequestBody ApplicationApiRequest request,
			Authentication auth) {
		return service.updateMine(id, auth.getName(), request);
	}

	@DeleteMapping("/farmer/applications/{id}")
	public ResponseEntity<Map<String, String>> delete(@PathVariable Long id, Authentication auth) {
		service.deleteMine(id, auth.getName());
		return ResponseEntity.ok(Map.of("message", "Application deleted."));
	}

	// Admin endpoints: review and manage all applications.
	@GetMapping("/admin/applications")
	public List<ApplicationApiResponse> allApplications() {
		return service.findAll();
	}

	@GetMapping("/admin/applications/{id}")
	public ApplicationApiResponse application(@PathVariable Long id) {
		return service.findById(id);
	}

	@PutMapping("/admin/applications/{id}/review")
	public ApplicationApiResponse review(@PathVariable Long id, @Valid @RequestBody ApplicationReviewRequest request) {
		return service.review(id, request.getStatus(), request.getReason());
	}

	@DeleteMapping("/admin/applications/{id}")
	public ResponseEntity<Map<String, String>> adminDelete(@PathVariable Long id) {
		service.deletePending(id);
		return ResponseEntity.ok(Map.of("message", "Pending application deleted."));
	}
}
