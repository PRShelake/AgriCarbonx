
package com.agricarbonx.controller;

import com.agricarbonx.entity.*;
import com.agricarbonx.dto.RegistrationDto;
import com.agricarbonx.dto.FarmerUpdateDto;
import com.agricarbonx.service.AuthService;
import com.agricarbonx.service.ApplicationManagementService;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import com.agricarbonx.service.AdminService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

	private final AdminService admin;
	private final AuthService auth;
	private final ApplicationManagementService applicationManagement;

	public AdminController(AdminService a, AuthService auth, ApplicationManagementService applicationManagement) {
		admin = a;
		this.auth = auth;
		this.applicationManagement = applicationManagement;
	}

	// Admin Dashboard
	@GetMapping("/dashboard")
	public String dashboard(Model m) {

		List<CarbonApplication> all = admin.all();

		m.addAttribute("apps", all.stream().filter(x -> x.getStatus() != ApplicationStatus.REJECTED).toList());
		m.addAttribute("total", all.stream().filter(x -> x.getStatus() != ApplicationStatus.REJECTED).count());

		m.addAttribute("pending", all.stream().filter(x -> x.getStatus() == ApplicationStatus.PENDING).count());

		m.addAttribute("approved", all.stream().filter(x -> x.getStatus() == ApplicationStatus.APPROVED).count());

		m.addAttribute("payout", all.stream().filter(x -> x.getPaymentStatus() == PaymentStatus.PAID)
				.mapToDouble(CarbonApplication::getAmount).sum());

		m.addAttribute("unpaid",
				all.stream()
						.filter(x -> x.getStatus() == ApplicationStatus.APPROVED
								&& x.getPaymentStatus() == PaymentStatus.UNPAID)
						.mapToDouble(CarbonApplication::getAmount).sum());

		m.addAttribute("rate", admin.rate());

		return "admin/dashboard";
	}

	// All Applications
	@GetMapping("/applications")
	public String applications(Model m) {

		m.addAttribute("apps", admin.all().stream().filter(x -> x.getStatus() != ApplicationStatus.REJECTED).toList());

		return "admin/applications";
	}

	// View Application Details
	@GetMapping("/applications/{id}")
	public String applicationDetails(@PathVariable Long id, Model m) {

		CarbonApplication app = admin.all().stream().filter(x -> x.getId().equals(id)).findFirst()
				.orElseThrow(() -> new RuntimeException("Application not found"));

		m.addAttribute("app", app);

		return "admin/application-details";
	}

	// Delete an application only while it is pending and unpaid.
	@PostMapping("/applications/{id}/delete")
	public String deleteApplication(@PathVariable Long id, RedirectAttributes ra) {
		try {
			applicationManagement.deletePending(id);
			ra.addFlashAttribute("success", "Pending application deleted.");
		} catch (RuntimeException ex) {
			ra.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/admin/applications";
	}

	// Approve Application
	@PostMapping("/applications/{id}/approve")
	public String approve(@PathVariable Long id, RedirectAttributes ra) {

		admin.review(id, true, null);

		ra.addFlashAttribute("success", "Application approved.");

		return "redirect:/admin/applications";
	}

	// Reject Application
	@PostMapping("/applications/{id}/reject")
	public String reject(@PathVariable Long id, @RequestParam String reason, RedirectAttributes ra) {

		if (reason == null || reason.isBlank()) {
			ra.addFlashAttribute("error", "A rejection reason is required.");
			return "redirect:/admin/applications";
		}
		admin.review(id, false, reason.trim());

		ra.addFlashAttribute("success", "Application rejected.");

		return "redirect:/admin/applications";
	}

	// Mark Payment as Paid
	@PostMapping("/applications/{id}/paid")
	public String paid(@PathVariable Long id, RedirectAttributes ra) {

		admin.markPaid(id);

		ra.addFlashAttribute("success", "Payment recorded.");

		return "redirect:/admin/applications";
	}

	// Update Credit Rate
	@PostMapping("/settings/rate")
	public String rate(@RequestParam double rate, RedirectAttributes ra) {

		admin.updateRate(rate);

		ra.addFlashAttribute("success", "Credit rate updated.");

		return "redirect:/admin/dashboard";
	}

	// Search Farmer
	@GetMapping("/find-farmer")
	public String find(@RequestParam(required = false) String name, Model m) {

		m.addAttribute("farmers", name == null ? List.of() : admin.searchFarmers(name));

		m.addAttribute("name", name);

		return "admin/find-farmer";
	}

	// Manage All Farmers
	@GetMapping("/farmers")
	public String farmers(Model m) {

		m.addAttribute("farmers", admin.allFarmers());

		return "admin/farmers";
	}

	// Deactivate Farmer Account
	@PostMapping("/farmers/{id}/deactivate")
	public String deactivateFarmer(@PathVariable Long id, RedirectAttributes ra) {

		admin.updateFarmerStatus(id, false);

		ra.addFlashAttribute("success", "Farmer account deactivated successfully.");

		return "redirect:/admin/farmers";
	}

	// Activate Farmer Account
	@PostMapping("/farmers/{id}/activate")
	public String activateFarmer(@PathVariable Long id, RedirectAttributes ra) {

		admin.updateFarmerStatus(id, true);

		ra.addFlashAttribute("success", "Farmer account activated successfully.");

		return "redirect:/admin/farmers";
	}

	// Create farmer account (Admin CRUD - Create)
	@GetMapping("/farmers/new")
	public String newFarmer(Model model) {
		model.addAttribute("form", new RegistrationDto());
		return "admin/farmer-form";
	}

	@PostMapping("/farmers")
	public String createFarmer(@Valid @ModelAttribute("form") RegistrationDto dto, BindingResult result,
			RedirectAttributes ra) {
		if (result.hasErrors())
			return "admin/farmer-form";
		try {
			auth.register(dto);
			ra.addFlashAttribute("success", "Farmer account created successfully.");
			return "redirect:/admin/farmers";
		} catch (RuntimeException ex) {
			result.reject("farmer", ex.getMessage());
			return "admin/farmer-form";
		}
	}

	// Read one farmer and open edit form
	@GetMapping("/farmers/{id}/edit")
	public String editFarmer(@PathVariable Long id, Model model) {
		User user = admin.farmer(id);
		FarmerUpdateDto dto = new FarmerUpdateDto();
		dto.setFullName(user.getFullName());
		dto.setPhone(user.getPhone());
		dto.setAddress(user.getAddress());
		dto.setVillage(user.getVillage());
		dto.setDistrict(user.getDistrict());
		dto.setState(user.getState());
		if (user.getBankDetails() != null) {
			dto.setBankName(user.getBankDetails().getBankName());
			dto.setAccountNumber(user.getBankDetails().getAccountNumber());
			dto.setIfscCode(user.getBankDetails().getIfscCode());
			dto.setUpiId(user.getBankDetails().getUpiId());
		}
		model.addAttribute("farmer", user);
		model.addAttribute("form", dto);
		return "admin/farmer-edit";
	}

	@PostMapping("/farmers/{id}/update")
	public String updateFarmer(@PathVariable Long id, @Valid @ModelAttribute("form") FarmerUpdateDto dto,
			BindingResult result, Model model, RedirectAttributes ra) {
		if (result.hasErrors()) {
			model.addAttribute("farmer", admin.farmer(id));
			return "admin/farmer-edit";
		}
		admin.updateFarmer(id, dto);
		ra.addFlashAttribute("success", "Farmer details updated successfully.");
		return "redirect:/admin/farmers";
	}

	// Delete farmer only when no application history exists.
	@PostMapping("/farmers/{id}/delete")
	public String deleteFarmer(@PathVariable Long id, RedirectAttributes ra) {
		try {
			admin.deleteFarmer(id);
			ra.addFlashAttribute("success", "Farmer account deleted.");
		} catch (RuntimeException ex) {
			ra.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/admin/farmers";
	}

	// Payment History
	@GetMapping("/payments")
	public String payments(Model m) {

		m.addAttribute("apps", admin.all().stream().filter(x -> x.getPaymentStatus() == PaymentStatus.PAID).toList());

		return "admin/payments";
	}

	// Admin Settings
	@GetMapping("/settings")
	public String settings(Model m) {

		m.addAttribute("rate", admin.rate());

		return "admin/settings";
	}
}
