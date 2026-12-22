package com.carbongate.registry.api.dto;

import com.carbongate.registry.domain.ProductionRoute;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProcessRequest(
        @NotBlank @Size(max = 200) String name,
        @NotNull ProductionRoute route) {
}
