package com.agricarbonx.service;

import com.agricarbonx.dto.FarmerUpdateDto;
import com.agricarbonx.entity.CarbonApplication;
import com.agricarbonx.entity.User;
import java.util.List;

public interface AdminService {
	List<CarbonApplication> all();

	void review(Long id, boolean approve, String reason);

	void markPaid(Long id);

	void updateRate(double rate);

	double rate();

	List<User> searchFarmers(String name);

	List<User> allFarmers();

	void updateFarmerStatus(Long farmerId, boolean active);

	User farmer(Long farmerId);

	void updateFarmer(Long farmerId, FarmerUpdateDto dto);

	void deleteFarmer(Long farmerId);
}
