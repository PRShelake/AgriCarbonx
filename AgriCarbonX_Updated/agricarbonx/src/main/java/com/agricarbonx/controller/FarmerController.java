package com.agricarbonx.controller;
                                                                                                                                 
import com.agricarbonx.dto.*; 
import com.agricarbonx.entity.*; 
import com.agricarbonx.service.*; 
import jakarta.validation.Valid;  
import org.springframework.security.core.Authentication; 
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; 
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;


@Controller
@RequestMapping("/farmer")
public class FarmerController {
	private final FarmerService farmer;
	private final CreditService credit;

	public FarmerController(FarmerService f, CreditService c) {
		farmer = f;
		credit = c;
	}

	@GetMapping("/dashboard")
	
	public String dashboard(Authentication a, Model m) {
		List<CarbonApplication> list = farmer.applications(a.getName());
		m.addAttribute("user", farmer.profile(a.getName())); // a.getName() =>  retrieves the authenticated username (in your application, this is expected to be the farmer's email).
		m.addAttribute("apps", list);
		m.addAttribute("total", list.size());
		m.addAttribute("pending", list.stream().filter(x -> x.getStatus() == ApplicationStatus.PENDING).count());
		m.addAttribute("points", list.stream().filter(x -> x.getStatus() == ApplicationStatus.APPROVED)
				.mapToDouble(CarbonApplication::getCreditPoints).sum());
		m.addAttribute("earnings", list.stream().filter(x -> x.getPaymentStatus() == PaymentStatus.PAID)
				.mapToDouble(CarbonApplication::getAmount).sum());
		return "farmer/dashboard";
	}

	@GetMapping("/calculator")
	public String calculator(Model m) {
		m.addAttribute("form", new CalculationDto());
		return "farmer/calculator";
	}

	@PostMapping("/calculate")
	public String calculate(@Valid @ModelAttribute("form") CalculationDto d, BindingResult br, Model m) {
		if (br.hasErrors())
			return "farmer/calculator";
		m.addAttribute("points", credit.calculatePoints(d));
		m.addAttribute("amount", credit.calculateAmount(credit.calculatePoints(d)));
		m.addAttribute("form", d);
		return "farmer/calculator";
	}

	@PostMapping("/apply")
	public String apply(@Valid @ModelAttribute("form") CalculationDto d, BindingResult br, Authentication a, Model m,
			RedirectAttributes ra) {
		if (br.hasErrors())
			return "farmer/calculator";
		double points = credit.calculatePoints(d);
		farmer.apply(a.getName(), d.getLandAcres(), d.getTreeCount(), d.getCropType(), d.getSoilType(), points);
		ra.addFlashAttribute("success", "Application submitted for admin review.");
		return "redirect:/farmer/applications";
	}

	@GetMapping("/applications")
	public String applications(Authentication a, @RequestParam(required = false) String keyword, Model m) {
		List<CarbonApplication> list = farmer.applications(a.getName());
		if (keyword != null && !keyword.isBlank()) {
			String q = keyword.trim().toLowerCase();
			list = list.stream()
					.filter(x -> String.valueOf(x.getCropType()).toLowerCase().contains(q)
							|| String.valueOf(x.getSoilType()).toLowerCase().contains(q)
							|| x.getStatus().name().toLowerCase().contains(q))
					.toList();
		}
		m.addAttribute("apps", list);
		m.addAttribute("keyword", keyword);
		return "farmer/applications";
	}

	@GetMapping("/applications/{id}/edit")
	public String editApplication(@PathVariable Long id, Authentication a, Model m) {
		CarbonApplication app = farmer.application(id, a.getName());
		if (app.getStatus() != ApplicationStatus.PENDING || app.getPaymentStatus() != PaymentStatus.UNPAID)
			throw new IllegalStateException("Only pending and unpaid applications can be edited.");
		CalculationDto form = new CalculationDto();
		form.setLandAcres(app.getLandAcres());
		form.setTreeCount(app.getTreeCount());
		form.setCropType(app.getCropType());
		form.setSoilType(app.getSoilType());
		m.addAttribute("form", form);
		m.addAttribute("applicationId", id);
		return "farmer/edit-application";
	}

	@PostMapping("/applications/{id}/update")
	public String updateApplication(@PathVariable Long id, @Valid @ModelAttribute("form") CalculationDto form,
			BindingResult br, Authentication a, Model m, RedirectAttributes ra) {
		if (br.hasErrors()) {
			m.addAttribute("applicationId", id);
			return "farmer/edit-application";
		}
		farmer.updateApplication(id, a.getName(), form.getLandAcres(), form.getTreeCount(), form.getCropType(),
				form.getSoilType());
		ra.addFlashAttribute("success", "Application updated successfully.");
		return "redirect:/farmer/applications";
	}

	@PostMapping("/applications/{id}/delete")
	public String deleteApplication(@PathVariable Long id, Authentication a, RedirectAttributes ra) {
		try {
			farmer.deleteApplication(id, a.getName());
			ra.addFlashAttribute("success", "Application deleted successfully.");
		} catch (RuntimeException ex) {
			ra.addFlashAttribute("error", ex.getMessage());
		}
		return "redirect:/farmer/applications";
	}

	@GetMapping("/applications/{id}")
	public String details(@PathVariable Long id, Authentication a, Model m) {
		m.addAttribute("app", farmer.application(id, a.getName()));
		return "farmer/application-details";
	}

	@GetMapping("/payments")
	public String payments(Authentication a, Model m) {
		m.addAttribute("payments", farmer.payments(a.getName()));
		return "farmer/payments";
	}

	@GetMapping("/profile")
	public String profile(Authentication a, Model m) {
		m.addAttribute("user", farmer.profile(a.getName()));
		return "farmer/profile";
	}

	// Open Edit Profile page
	@GetMapping("/profile/edit")
	public String editProfile(Authentication a, Model m) {
		m.addAttribute("user", farmer.profile(a.getName()));
		return "farmer/edit-profile";
	}

	// Save updated profile
	@PostMapping("/profile/update")
	public String updateProfile(@ModelAttribute("user") User updatedUser, Authentication a, RedirectAttributes ra) {

		farmer.updateProfile(a.getName(), updatedUser);

		ra.addFlashAttribute("success", "Profile updated successfully.");

		return "redirect:/farmer/profile";
	}

}
