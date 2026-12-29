
package com.agricarbonx.service.impl;

import com.agricarbonx.service.*; 
import com.agricarbonx.entity.*;   
import com.agricarbonx.repository.*;  
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class FarmerServiceImpl implements FarmerService {	
	private final UserRepository users;            
	private final ApplicationRepository apps;      
	private final PaymentRepository payments;      
	private final CreditService credits;           

	public FarmerServiceImpl(UserRepository u, ApplicationRepository a, PaymentRepository p, CreditService c) {
		users = u;
		apps = a;
		payments = p;
		credits = c;
	}
	
	private User user(String email) {
		return users.findByEmail(email).orElseThrow(() -> new NoSuchElementException("Farmer not found."));
	}


	public List<CarbonApplication> applications(String email) {
		return apps.findByFarmerIdOrderByAppliedDateDesc(user(email).getId());
	}

	public CarbonApplication application(Long id, String email) {
		CarbonApplication a = apps.findById(id).orElseThrow(() -> new NoSuchElementException("Application not found."));

		if (!a.getFarmer().getEmail().equals(email))
			throw new SecurityException("You cannot view this application.");

		return a;
	}
	
	
	
	                                                                                                                                                   
	public CarbonApplication apply(String email, double land, int trees, String crop, String soil, double points) {
		User u = user(email);  

		CarbonApplication a = new CarbonApplication(); 
		
		a.setFarmer(u);
		a.setLandAcres(land);
		a.setTreeCount(trees);
		a.setCropType(crop);
		a.setSoilType(soil);
		a.setCreditPoints(points); 
		a.setAmount(credits.calculateAmount(points));
		return apps.save(a);  
	}
 
	public List<Payment> payments(String email) {
		return payments.findByFarmerIdOrderByPaidDateDesc(user(email).getId());
	}

	           
	public User profile(String email) {
		return user(email);
	}
    
	@Transactional
	public void updateApplication(Long id, String email, double land, int trees, String crop, String soil) {
		CarbonApplication application = application(id, email);
		
		if (application.getStatus() != ApplicationStatus.PENDING
				|| application.getPaymentStatus() != PaymentStatus.UNPAID) {
			throw new IllegalStateException("Only pending and unpaid applications can be edited.");
		}
		
		com.agricarbonx.dto.CalculationDto dto = new com.agricarbonx.dto.CalculationDto();
		
		dto.setLandAcres(land);
		dto.setTreeCount(trees);
		dto.setCropType(crop);
		dto.setSoilType(soil);
		double points = credits.calculatePoints(dto);
		
		application.setLandAcres(land);
		application.setTreeCount(trees);
		application.setCropType(crop);
		application.setSoilType(soil);
		application.setCreditPoints(points);
		application.setAmount(credits.calculateAmount(points));
		
		apps.save(application); 
	}

	                                                                   

	@Transactional
	public void deleteApplication(Long id, String email) {
		CarbonApplication application = application(id, email);
		if (application.getPaymentStatus() == PaymentStatus.PAID) {
			throw new IllegalStateException("A paid application cannot be deleted because it has payment history.");
		}
		apps.delete(application);
	}

	
	@Transactional
	public void updateProfile(String email, User updatedUser) {
		
      		User existingUser = user(email);
        
		if (updatedUser.getFullName() == null || updatedUser.getFullName().isBlank()) {
			throw new IllegalArgumentException("Full name is required.");
		}
		
		existingUser.setFullName(updatedUser.getFullName().trim());  // 
		existingUser.setPhone(updatedUser.getPhone());
		existingUser.setAddress(updatedUser.getAddress());
		existingUser.setVillage(updatedUser.getVillage());
		existingUser.setDistrict(updatedUser.getDistrict());
		existingUser.setState(updatedUser.getState());
       
		users.save(existingUser);  
	}
}
