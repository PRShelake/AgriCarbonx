package com.agricarbonx.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bank_details")
public class BankDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String bankName;
    private String accountNumber;
    private String ifscCode;
    private String upiId;

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User v) { user = v; }
    public String getBankName() { return bankName; }
    public void setBankName(String v) { bankName = v; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String v) { accountNumber = v; }
    public String getIfscCode() { return ifscCode; }
    public void setIfscCode(String v) { ifscCode = v; }
    public String getUpiId() { return upiId; }
    public void setUpiId(String v) { upiId = v; }
}