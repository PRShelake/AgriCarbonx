package com.agricarbonx.service;

import com.agricarbonx.dto.ApplicationApiRequest;
import com.agricarbonx.dto.ApplicationApiResponse;
import com.agricarbonx.entity.ApplicationStatus;
import com.agricarbonx.entity.CarbonApplication;
import java.util.List;

public interface ApplicationManagementService {
	List<ApplicationApiResponse> findAll();

	List<ApplicationApiResponse> findMine(String email);

	ApplicationApiResponse findById(Long id);

	ApplicationApiResponse findMineById(Long id, String email);

	ApplicationApiResponse create(String email, ApplicationApiRequest request);

	ApplicationApiResponse updateMine(Long id, String email, ApplicationApiRequest request);

	void deleteMine(Long id, String email);

	ApplicationApiResponse review(Long id, ApplicationStatus status, String reason);

	void deletePending(Long id);
}
