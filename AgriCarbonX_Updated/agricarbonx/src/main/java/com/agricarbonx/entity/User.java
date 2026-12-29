package com.agricarbonx.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;



@Entity 
@Table(name = "users", indexes = @Index(name = "idx_user_email", columnList = "email", unique = true))

public class User {

    @Id  
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
  
    private Long id;

    @NotBlank
    @Column(name = "full_name", nullable = false)  
    private String fullName;

    @Email
    @NotBlank
    @Column(nullable = false)
    private String email;

    @NotBlank
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.FARMER;

    private String phone;

    @Column(name = "aadhaar_number")
    private String aadhaarNumber;

    @Column(name = "photo_path")
    private String photoPath;

    private String address, village, district, state;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "wallet_balance", nullable = false)
    private BigDecimal walletBalance = BigDecimal.ZERO;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private BankDetails bankDetails;

    @OneToMany(mappedBy = "farmer")
    private List<CarbonApplication> applications = new ArrayList<>();

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public void setFullName(String v) { fullName = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { password = v; }
    public Role getRole() { return role; }
    public void setRole(Role v) { role = v; }
    public String getPhone() { return phone; }
    public void setPhone(String v) { phone = v; }
    public String getAadhaarNumber() { return aadhaarNumber; }
    public void setAadhaarNumber(String v) { aadhaarNumber = v; }
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String v) { photoPath = v; }
    public String getAddress() { return address; }
    public void setAddress(String v) { address = v; }
    public String getVillage() { return village; }
    public void setVillage(String v) { village = v; }
    public String getDistrict() { return district; }
    public void setDistrict(String v) { district = v; }
    public String getState() { return state; }
    public void setState(String v) { state = v; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { active = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public BigDecimal getWalletBalance() { return walletBalance; }
    public void setWalletBalance(BigDecimal v) { walletBalance = v; }

    public BankDetails getBankDetails() {
        if (bankDetails == null) {
            setBankDetails(new BankDetails());
        }
        return bankDetails;
    }

    public void setBankDetails(BankDetails v) {
        bankDetails = v;
        if (v != null) {
            v.setUser(this);
        }
    }
}