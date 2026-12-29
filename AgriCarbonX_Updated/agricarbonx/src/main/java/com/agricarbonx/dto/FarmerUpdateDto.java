package com.agricarbonx.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class FarmerUpdateDto {
	@NotBlank(message = "Full name is required")
	@Size(max = 100)
	private String fullName;
	@Pattern(regexp = "^$|[0-9]{10}", message = "Phone must contain 10 digits")
	private String phone;
	private String address, village, district, state, bankName, accountNumber, ifscCode, upiId;

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String v) {
		fullName = v;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String v) {
		phone = v;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String v) {
		address = v;
	}

	public String getVillage() {
		return village;
	}

	public void setVillage(String v) {
		village = v;
	}

	public String getDistrict() {
		return district;
	}

	public void setDistrict(String v) {
		district = v;
	}

	public String getState() {
		return state;
	}

	public void setState(String v) {
		state = v;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String v) {
		bankName = v;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String v) {
		accountNumber = v;
	}

	public String getIfscCode() {
		return ifscCode;
	}

	public void setIfscCode(String v) {
		ifscCode = v;
	}

	public String getUpiId() {
		return upiId;
	}

	public void setUpiId(String v) {
		upiId = v;
	}
}
