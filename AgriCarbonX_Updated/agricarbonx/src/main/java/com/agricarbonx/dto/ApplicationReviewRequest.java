package com.agricarbonx.dto;

import com.agricarbonx.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ApplicationReviewRequest {
	@NotNull(message = "Status is required")
	private ApplicationStatus status;
	@Size(max = 1000, message = "Reason must be at most 1000 characters")
	private String reason;

	public ApplicationStatus getStatus() {
		return status;
	}

	public void setStatus(ApplicationStatus status) {
		this.status = status;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}
}
