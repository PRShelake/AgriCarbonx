
package com.agricarbonx.service.impl;

import com.agricarbonx.service.CreditService; 
import com.agricarbonx.dto.CalculationDto;  
import com.agricarbonx.entity.AppSetting; 
import com.agricarbonx.repository.SettingRepository; 
import org.springframework.stereotype.Service; 


@Service

public class CreditServiceImpl implements CreditService {

    private final SettingRepository settings;

    public CreditServiceImpl(SettingRepository s) {
        settings = s;
    }

    public double calculatePoints(CalculationDto d) {
        double crop = switch (d.getCropType()) {

            case "Wheat" -> 1.0;
            case "Rice" -> 1.2;
            case "Sugarcane" -> 1.3;
            case "Maize" -> 1.05;
            case "Pulses" -> 0.9;
            case "Vegetables" -> 1.1;
            default -> throw new IllegalArgumentException("Select a valid crop.");
        };

        double soil = switch (d.getSoilType()) {

            case "Loamy" -> 1.0;
            case "Clay" -> 0.95;
            case "Sandy" -> 0.8;
            case "Black" -> 1.1;
            case "Red" -> 0.9;
            default -> throw new IllegalArgumentException("Select a valid soil type.");
        };
                                              
        return Math.round(
        		((d.getLandAcres() * crop * soil * 10) + (d.getTreeCount() * 1.5)) * 100.0) / 100.0;
    }

    public double calculateAmount(double points) {
        AppSetting s = settings.findById(1L).orElseGet(() -> {

            AppSetting x = new AppSetting();

            return settings.save(x);
        });

        return Math.round(
            points * s.getRatePerCreditPoint() * 100.0
        ) / 100.0;
    }
}