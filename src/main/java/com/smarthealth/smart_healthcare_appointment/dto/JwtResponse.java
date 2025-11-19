package com.smarthealth.smart_healthcare_appointment.dto;

import java.util.List;

public record JwtResponse(
        String token,
        String tokenType,
        String username,
        List<String> roles
) {
}
