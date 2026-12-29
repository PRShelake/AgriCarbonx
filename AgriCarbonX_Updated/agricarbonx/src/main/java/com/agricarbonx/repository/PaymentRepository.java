package com.agricarbonx.repository;

import com.agricarbonx.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
	List<Payment> findByFarmerIdOrderByPaidDateDesc(Long farmerId);

	List<Payment> findAllByOrderByPaidDateDesc();
}
