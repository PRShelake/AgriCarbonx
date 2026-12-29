package com.agricarbonx.service;

import com.agricarbonx.dto.RegistrationDto;
import com.agricarbonx.entity.User;

public interface AuthService {
	User register(RegistrationDto dto);
}
