package com.agricarbonx.repository;

import com.agricarbonx.entity.Role;
import com.agricarbonx.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository 
		extends JpaRepository<User, Long> {
	
	Optional<User> findByEmail(String email);
	
	List<User> findByFullNameContainingIgnoreCase(String name);
	List<User> findByRole(Role role);
}
