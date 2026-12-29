package com.agricarbonx.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "payments")
public class Payment {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@OneToOne
	@JoinColumn(name = "application_id", nullable = false, unique = true)
	private CarbonApplication application;
	@ManyToOne
	@JoinColumn(name = "farmer_id", nullable = false)
	private User farmer;
	private double amount;
	private LocalDate paidDate = LocalDate.now();
	private String paymentMode = "UPI";

	public Long getId() {
		return id;
	}

	public CarbonApplication getApplication() {
		return application;
	}

	public void setApplication(CarbonApplication v) {
		application = v;
	}

	public User getFarmer() {
		return farmer;
	}

	public void setFarmer(User v) {
		farmer = v;
	}

	public double getAmount() {
		return amount;
	}

	public void setAmount(double v) {
		amount = v;
	}

	public LocalDate getPaidDate() {
		return paidDate;
	}

	public String getPaymentMode() {
		return paymentMode;
	}
}
