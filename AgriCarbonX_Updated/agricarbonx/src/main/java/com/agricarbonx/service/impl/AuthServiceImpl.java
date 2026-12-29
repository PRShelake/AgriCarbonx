package com.agricarbonx.service.impl;

import com.agricarbonx.dto.RegistrationDto;
import com.agricarbonx.entity.BankDetails;
import com.agricarbonx.entity.Role;
import com.agricarbonx.entity.User;
import com.agricarbonx.repository.UserRepository;
import com.agricarbonx.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

	private final UserRepository users;
	private final PasswordEncoder encoder;

	public AuthServiceImpl(UserRepository users, PasswordEncoder encoder) {
		this.users = users;
		this.encoder = encoder;
	}

	@Override
	@Transactional
	public User register(RegistrationDto dto) {
		if (!dto.getPassword().equals(dto.getConfirmPassword())) {
			throw new IllegalArgumentException("Passwords do not match.");
		}
		if (users.findByEmail(dto.getEmail()).isPresent()) {
			throw new IllegalArgumentException("Email is already registered.");
		}

		User user = new User();
		user.setFullName(dto.getFullName().trim());
		user.setEmail(dto.getEmail().trim().toLowerCase());
		user.setPassword(encoder.encode(dto.getPassword()));
		user.setRole(Role.FARMER);
		user.setPhone(dto.getPhone());
		user.setAadhaarNumber(dto.getAadhaarNumber());
		user.setAddress(dto.getAddress());
		user.setVillage(dto.getVillage());
		user.setDistrict(dto.getDistrict());
		user.setState(dto.getState());

		BankDetails bank = new BankDetails();
		bank.setBankName(dto.getBankName());
		bank.setAccountNumber(dto.getAccountNumber());
		bank.setIfscCode(dto.getIfscCode());
		bank.setUpiId(dto.getUpiId());
		user.setBankDetails(bank);

		return users.save(user);
	}
}
