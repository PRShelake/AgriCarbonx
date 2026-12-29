package com.agricarbonx.service;
import com.agricarbonx.dto.CalculationDto;

public interface CreditService {
	double calculatePoints(CalculationDto dto);	
	
	double calculateAmount(double points);
	
}
