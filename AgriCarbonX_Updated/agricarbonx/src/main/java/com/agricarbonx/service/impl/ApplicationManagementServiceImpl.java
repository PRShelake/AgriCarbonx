package com.agricarbonx.service.impl;

import com.agricarbonx.dto.ApplicationApiRequest;
import com.agricarbonx.dto.ApplicationApiResponse;
import com.agricarbonx.entity.*;
import com.agricarbonx.repository.ApplicationRepository;
import com.agricarbonx.repository.UserRepository;
import com.agricarbonx.service.ApplicationManagementService;
import com.agricarbonx.service.CreditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ApplicationManagementServiceImpl implements ApplicationManagementService {
	private final ApplicationRepository applications;
	private final UserRepository users;
	private final CreditService credit;

	public ApplicationManagementServiceImpl(ApplicationRepository applications, UserRepository users,
			CreditService credit) {
		this.applications = applications;
		this.users = users;
		this.credit = credit;
	}

	private User user(String email) {
		return users.findByEmail(email).orElseThrow(() -> new NoSuchElementException("User not found."));
	}

	private CarbonApplication application(Long id) {
		return applications.findById(id).orElseThrow(() -> new NoSuchElementException("Application not found."));
	}

	private void applyDetails(CarbonApplication a, ApplicationApiRequest request) {
		CalculationDtoAdapter.validateCropAndSoil(request);
		a.setLandAcres(request.getLandAcres());
		a.setTreeCount(request.getTreeCount());
		a.setCropType(request.getCropType());
		a.setSoilType(request.getSoilType());
		com.agricarbonx.dto.CalculationDto calculation = new com.agricarbonx.dto.CalculationDto();
		calculation.setLandAcres(request.getLandAcres());
		calculation.setTreeCount(request.getTreeCount());
		calculation.setCropType(request.getCropType());
		calculation.setSoilType(request.getSoilType());
		double points = credit.calculatePoints(calculation);
		a.setCreditPoints(points);
		a.setAmount(credit.calculateAmount(points));
	}

	@Override
	public List<ApplicationApiResponse> findAll() {
		return applications.findAllByOrderByAppliedDateDesc().stream().map(ApplicationApiResponse::from).toList();
	}

	@Override
	public List<ApplicationApiResponse> findMine(String email) {
		return applications.findByFarmerIdOrderByAppliedDateDesc(user(email).getId()).stream()
				.map(ApplicationApiResponse::from).toList();
	}

	@Override
	public ApplicationApiResponse findById(Long id) {
		return ApplicationApiResponse.from(application(id));
	}

	@Override
	public ApplicationApiResponse findMineById(Long id, String email) {
		CarbonApplication a = application(id);
		if (!a.getFarmer().getEmail().equalsIgnoreCase(email))
			throw new SecurityException("You cannot access this application.");
		return ApplicationApiResponse.from(a);
	}

	@Override
	@Transactional
	public ApplicationApiResponse create(String email, ApplicationApiRequest request) {
		CarbonApplication a = new CarbonApplication();
		a.setFarmer(user(email));
		applyDetails(a, request);
		return ApplicationApiResponse.from(applications.save(a));
	}

	@Override
	@Transactional
	public ApplicationApiResponse updateMine(Long id, String email, ApplicationApiRequest request) {
		CarbonApplication a = application(id);
		ensureOwnerAndPending(a, email);
		applyDetails(a, request);
		return ApplicationApiResponse.from(applications.save(a));
	}

	@Override
	@Transactional
	public void deleteMine(Long id, String email) {
		CarbonApplication a = application(id);
		ensureOwnerAndPending(a, email);
		applications.delete(a);
	}

	private void ensureOwnerAndPending(CarbonApplication a, String email) {
		if (!a.getFarmer().getEmail().equalsIgnoreCase(email))
			throw new SecurityException("You cannot modify this application.");
		if (a.getStatus() != ApplicationStatus.PENDING || a.getPaymentStatus() != PaymentStatus.UNPAID) {
			throw new IllegalStateException("Only pending and unpaid applications can be changed.");
		}
	}

	@Override
	@Transactional
	public ApplicationApiResponse review(Long id, ApplicationStatus status, String reason) {
		CarbonApplication a = application(id);
		if (a.getStatus() != ApplicationStatus.PENDING)
			throw new IllegalStateException("Only pending applications can be reviewed.");
		if (status != ApplicationStatus.APPROVED && status != ApplicationStatus.REJECTED)
			throw new IllegalArgumentException("Admin can only approve or reject an application.");
		if (status == ApplicationStatus.REJECTED && (reason == null || reason.isBlank()))
			throw new IllegalArgumentException("A rejection reason is required.");
		a.setStatus(status);
		a.setRejectionReason(status == ApplicationStatus.REJECTED ? reason.trim() : null);
		a.setReviewedDate(LocalDate.now());
		return ApplicationApiResponse.from(applications.save(a));
	}

	@Override
	@Transactional
	public void deletePending(Long id) {
		CarbonApplication a = application(id);
		if (a.getStatus() != ApplicationStatus.PENDING || a.getPaymentStatus() != PaymentStatus.UNPAID)
			throw new IllegalStateException("Only pending and unpaid applications can be deleted.");
		applications.delete(a);
	}

	private static class CalculationDtoAdapter {
		static void validateCropAndSoil(ApplicationApiRequest request) {
			if (!List.of("Wheat", "Rice", "Sugarcane", "Maize", "Pulses", "Vegetables")
					.contains(request.getCropType())) {
				throw new IllegalArgumentException("Select a valid crop type.");
			}
			if (!List.of("Loamy", "Clay", "Sandy", "Black", "Red").contains(request.getSoilType())) {
				throw new IllegalArgumentException("Select a valid soil type.");
			}
			if (request.getLandAcres() < 0.1 || request.getTreeCount() < 0) {
				throw new IllegalArgumentException(
						"Land must be at least 0.1 acres and tree count cannot be negative.");
			}
		}
	}
}
