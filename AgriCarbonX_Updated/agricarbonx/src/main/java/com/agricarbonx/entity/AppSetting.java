package com.agricarbonx.entity;
import jakarta.persistence.*;

@Entity
@Table(name = "settings")
public class AppSetting {

	@Id                                                                                                                                                                   
	private Long id = 1L; 
	
	private double ratePerCreditPoint = 10.0;                                                                                                                                               
	public Long getId() {
		return id;
	}

	public double getRatePerCreditPoint() {
		return ratePerCreditPoint;
	}

	public void setRatePerCreditPoint(double v) {
		ratePerCreditPoint = v;
	}
}
