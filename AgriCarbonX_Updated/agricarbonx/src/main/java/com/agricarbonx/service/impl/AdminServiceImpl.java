
package com.agricarbonx.service.impl;

import com.agricarbonx.service.*;
import com.agricarbonx.dto.FarmerUpdateDto;
import com.agricarbonx.entity.*;
import com.agricarbonx.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class AdminServiceImpl implements AdminService {

	private final ApplicationRepository apps;
	private final PaymentRepository payments;
	private final SettingRepository settings;
	private final UserRepository users;

	public AdminServiceImpl(ApplicationRepository a, PaymentRepository p, SettingRepository s, UserRepository u) {
		apps = a;
		payments = p;
		settings = s;
		users = u;
	}

	// Get all applications
	public List<CarbonApplication> all() {
		return apps.findAllByOrderByAppliedDateDesc();
	}

	// Approve or reject application
	@Transactional
	public void review(Long id, boolean approve, String reason) {

		CarbonApplication a = apps.findById(id).orElseThrow(() -> new NoSuchElementException("Application not found."));

		if (a.getStatus() != ApplicationStatus.PENDING) {
			throw new IllegalStateException("Only pending applications can be reviewed.");
		}

		a.setStatus(approve ? ApplicationStatus.APPROVED : ApplicationStatus.REJECTED);

		a.setRejectionReason(approve ? null : reason);
		a.setReviewedDate(LocalDate.now());

		apps.save(a);
	}

	// Mark payment as paid
	@Transactional
	public void markPaid(Long id) {

		CarbonApplication a = apps.findById(id).orElseThrow(() -> new NoSuchElementException("Application not found."));

		if (a.getStatus() != ApplicationStatus.APPROVED || a.getPaymentStatus() != PaymentStatus.UNPAID) {

			throw new IllegalStateException("Only approved and unpaid applications can be paid.");
		}

		Payment p = new Payment();

		p.setApplication(a);
		p.setFarmer(a.getFarmer());
		p.setAmount(a.getAmount());

		payments.save(p);

		a.setPaymentStatus(PaymentStatus.PAID);

		apps.save(a);
	}

	// Update credit rate
	public void updateRate(double rate) {

		if (rate <= 0) {
			throw new IllegalArgumentException("Rate must be greater than zero.");
		}

		AppSetting s = settings.findById(1L).orElseGet(AppSetting::new);

		s.setRatePerCreditPoint(rate);

		settings.save(s);
	}

	// Get current credit rate
	public double rate() {

		return settings.findById(1L).orElseGet(() -> settings.save(new AppSetting())).getRatePerCreditPoint();
	}

	// Search farmers by name
	public List<User> searchFarmers(String name) {
		return users.findByFullNameContainingIgnoreCase(name).stream().filter(user -> user.getRole() == Role.FARMER)
				.toList();
	}

	// Get all registered farmers
	public List<User> allFarmers() {
		return users.findByRole(Role.FARMER);
	}

	@Override
	public User farmer(Long farmerId) {
		User farmer = users.findById(farmerId).orElseThrow(() -> new NoSuchElementException("Farmer not found."));
		if (farmer.getRole() != Role.FARMER) {
			throw new IllegalArgumentException("The selected account is not a farmer.");
		}
		return farmer;
	}

	@Override
	@Transactional
	public void updateFarmer(Long farmerId, FarmerUpdateDto dto) {
		User existing = farmer(farmerId);
		existing.setFullName(dto.getFullName().trim());
		existing.setPhone(dto.getPhone());
		existing.setAddress(dto.getAddress());
		existing.setVillage(dto.getVillage());
		existing.setDistrict(dto.getDistrict());
		existing.setState(dto.getState());
		if (existing.getBankDetails() == null) {
			existing.setBankDetails(new BankDetails());
		}
		existing.getBankDetails().setBankName(dto.getBankName());
		existing.getBankDetails().setAccountNumber(dto.getAccountNumber());
		existing.getBankDetails().setIfscCode(dto.getIfscCode());
		existing.getBankDetails().setUpiId(dto.getUpiId());
		users.save(existing);
	}

	@Override
	@Transactional
	public void deleteFarmer(Long farmerId) {
		User existing = farmer(farmerId);
		if (apps.existsByFarmerId(farmerId)) {
			throw new IllegalStateException(
					"This farmer has application records. Deactivate the account instead of deleting it.");
		}
		users.delete(existing);
	}

	// Activate or deactivate farmer account
	@Transactional
	public void updateFarmerStatus(Long farmerId, boolean active) {

		User farmer = users.findById(farmerId).orElseThrow(() -> new NoSuchElementException("Farmer not found."));

		if (farmer.getRole() == Role.ADMIN) {
			throw new IllegalArgumentException("Admin account status cannot be changed here.");
		}

		farmer.setActive(active);

		users.save(farmer);
	}
}
