package com.agricarbonx.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "applications", indexes = @Index(name = "idx_application_status", columnList = "status"))
public class CarbonApplication {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(optional = false)
	@JoinColumn(name = "farmer_id")
	private User farmer;
	private double landAcres;
	private int treeCount;
	private String cropType, soilType;
	private double creditPoints, amount;
	@Enumerated(EnumType.STRING)
	private ApplicationStatus status = ApplicationStatus.PENDING;
	@Column(length = 1000)
	private String rejectionReason;
	@Enumerated(EnumType.STRING)
	private PaymentStatus paymentStatus = PaymentStatus.UNPAID;
	private LocalDate appliedDate = LocalDate.now(), reviewedDate;
	@OneToOne(mappedBy = "application")
	private Payment payment;

	public Payment getPayment() {
		return payment;
	}

	public void setPayment(Payment payment) {
		this.payment = payment;
	}

	public Long getId() {
		return id;
	}

	public User getFarmer() {
		return farmer;
	}

	public void setFarmer(User v) {
		farmer = v;
	}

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

	public double getCreditPoints() {
		return creditPoints;
	}

	public void setCreditPoints(double v) {
		creditPoints = v;
	}

	public double getAmount() {
		return amount;
	}

	public void setAmount(double v) {
		amount = v;
	}

	public ApplicationStatus getStatus() {
		return status;
	}

	public void setStatus(ApplicationStatus v) {
		status = v;
	}

	public String getRejectionReason() {
		return rejectionReason;
	}

	public void setRejectionReason(String v) {
		rejectionReason = v;
	}

	public PaymentStatus getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(PaymentStatus v) {
		paymentStatus = v;
	}

	public LocalDate getAppliedDate() {
		return appliedDate;
	}

	public LocalDate getReviewedDate() {
		return reviewedDate;
	}

	public void setReviewedDate(LocalDate v) {
		reviewedDate = v;
	}
}
