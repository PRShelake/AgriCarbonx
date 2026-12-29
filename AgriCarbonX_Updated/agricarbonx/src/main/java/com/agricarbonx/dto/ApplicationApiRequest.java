package com.agricarbonx.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ApplicationApiRequest {
	@DecimalMin(value = "0.1", message = "Land must be at least 0.1 acres")
	private double landAcres;
	@Min(value = 0, message = "Tree count cannot be negative")
	private int treeCount;
	@NotBlank(message = "Crop type is required")
	@Size(max = 60)
	private String cropType;
	@NotBlank(message = "Soil type is required")
	@Size(max = 60)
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
