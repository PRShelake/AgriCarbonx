package com.agricarbonx.repository;

import com.agricarbonx.entity.ApplicationStatus;
import com.agricarbonx.entity.CarbonApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<CarbonApplication, Long> {
	List<CarbonApplication> findByFarmerIdOrderByAppliedDateDesc(Long farmerId);

	List<CarbonApplication> findAllByOrderByAppliedDateDesc();

	long countByStatus(ApplicationStatus status);

	List<CarbonApplication> findByStatusOrderByAppliedDateDesc(ApplicationStatus status);

	boolean existsByFarmerId(Long farmerId);
}
