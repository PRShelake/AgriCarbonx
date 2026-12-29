package com.agricarbonx.dto;

import com.agricarbonx.entity.CarbonApplication;
import java.time.LocalDate;

public class ApplicationApiResponse {
	private Long id;
	private String farmerEmail;
	private double landAcres;
	private int treeCount;
	private String cropType;
	private String soilType;
	private double creditPoints;
	private double amount;
	private String status;
	private String paymentStatus;
	private LocalDate appliedDate;
	private String rejectionReason;

	public static ApplicationApiResponse from(CarbonApplication a) {
		ApplicationApiResponse r = new ApplicationApiResponse();
		r.id = a.getId();
		r.farmerEmail = a.getFarmer().getEmail();
		r.landAcres = a.getLandAcres();
		r.treeCount = a.getTreeCount();
		r.cropType = a.getCropType();
		r.soilType = a.getSoilType();
		r.creditPoints = a.getCreditPoints();
		r.amount = a.getAmount();
		r.status = a.getStatus().name();
		r.paymentStatus = a.getPaymentStatus().name();
		r.appliedDate = a.getAppliedDate();
		r.rejectionReason = a.getRejectionReason();
		return r;
	}

	public Long getId() {
		return id;
	}

	public String getFarmerEmail() {
		return farmerEmail;
	}

	public double getLandAcres() {
		return landAcres;
	}

	public int getTreeCount() {
		return treeCount;
	}

	public String getCropType() {
		return cropType;
	}

	public String getSoilType() {
		return soilType;
	}

	public double getCreditPoints() {
		return creditPoints;
	}

	public double getAmount() {
		return amount;
	}

	public String getStatus() {
		return status;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public LocalDate getAppliedDate() {
		return appliedDate;
	}

	public String getRejectionReason() {
		return rejectionReason;
	}
}
