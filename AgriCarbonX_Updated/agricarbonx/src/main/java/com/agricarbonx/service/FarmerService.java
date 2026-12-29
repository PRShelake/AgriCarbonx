package com.agricarbonx.service;

import com.agricarbonx.entity.*;  
import java.util.List;  

public interface FarmerService {
	
	List<CarbonApplication> applications(String email);

	CarbonApplication application(Long id, String email);

	CarbonApplication apply(String email, double land, int trees, String crop, String soil, double points);

	List<Payment> payments(String email);

	User profile(String email);

	void updateProfile(String email, User updatedUser);

	void updateApplication(Long id, String email, double land, int trees, String crop, String soil);

	void deleteApplication(Long id, String email);
}
