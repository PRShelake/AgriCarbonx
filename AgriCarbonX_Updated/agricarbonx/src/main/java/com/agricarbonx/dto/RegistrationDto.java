package com.agricarbonx.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistrationDto {

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Pattern(regexp = "^$|[A-Z](?=.*[^A-Za-z0-9\\s]).{7,71}",
             message = "Password must be 8 to 72 characters, start with a capital letter and have 1 special character")
    private String password;

    @NotBlank(message = "Please confirm your password")
    private String confirmPassword;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^$|[6-9][0-9]{9}", message = "Enter a valid 10-digit phone number")
    private String phone;

    @NotBlank(message = "Aadhaar number is required")
    @Pattern(regexp = "^$|[0-9]{12}", message = "Aadhaar must contain 12 digits")
    private String aadhaarNumber;

    @NotBlank(message = "Village is required")
    private String village;

    @NotBlank(message = "District is required")
    private String district;

    @NotBlank(message = "State is required")
    private String state;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "Bank name is required")
    private String bankName;

    @NotBlank(message = "Account number is required")
    @Pattern(regexp = "^$|[0-9]{9,18}", message = "Account number must be 9 to 18 digits")
    private String accountNumber;

    @NotBlank(message = "IFSC code is required")
    @Pattern(regexp = "^$|[A-Z]{4}0[A-Z0-9]{6}", message = "Enter a valid IFSC code")
    private String ifscCode;

    @Pattern(regexp = "^$|[A-Za-z0-9._-]+@[A-Za-z]+", message = "Enter a valid UPI ID")
    private String upiId;

    public String getFullName() { return fullName; }
    public void setFullName(String v) { fullName = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { password = v; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String v) { confirmPassword = v; }
    public String getPhone() { return phone; }
    public void setPhone(String v) { phone = v; }
    public String getAadhaarNumber() { return aadhaarNumber; }
    public void setAadhaarNumber(String v) { aadhaarNumber = v; }
    public String getVillage() { return village; }
    public void setVillage(String v) { village = v; }
    public String getDistrict() { return district; }
    public void setDistrict(String v) { district = v; }
    public String getState() { return state; }
    public void setState(String v) { state = v; }
    public String getAddress() { return address; }
    public void setAddress(String v) { address = v; }
    public String getBankName() { return bankName; }
    public void setBankName(String v) { bankName = v; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String v) { accountNumber = v; }
    public String getIfscCode() { return ifscCode; }
    public void setIfscCode(String v) { ifscCode = v; }
    public String getUpiId() { return upiId; }
    public void setUpiId(String v) { upiId = v; }
}