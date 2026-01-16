package com.hlulani.mealplanner.api.dto.request;

import jakarta.validation.constraints.NotBlank;

public record IngredientRequest(
        @NotBlank String name,
        String amount
) {}
