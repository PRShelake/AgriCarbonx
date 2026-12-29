package com.agricarbonx.dto;

import jakarta.validation.constraints.*;

public class CalculationDto {
	@DecimalMin("0.1")
	private double landAcres;
	
	@Min(0)
	private int treeCount;
	
	@NotBlank
	private String cropType;
	
	@NotBlank
	private String soilType;

	public double getLandAcres() {
		return landAcres;
	}

	public void setLandAcres(double v) {
		landAcres = v;
	}

	public int getTreeCount() {
		return treeCount;
	}

	public void setTreeCount(int v) {
		treeCount = v;
	}

	public String getCropType() {
		return cropType;
	}

	public void setCropType(String v) {
		cropType = v;
	}

	public String getSoilType() {
		return soilType;
	}

	public void setSoilType(String v) {
		soilType = v;
	}
}
