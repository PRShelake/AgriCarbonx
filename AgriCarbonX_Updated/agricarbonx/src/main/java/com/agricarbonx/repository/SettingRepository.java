package com.agricarbonx.repository;

import com.agricarbonx.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface SettingRepository extends JpaRepository<AppSetting, Long> {
}
