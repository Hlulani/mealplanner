package com.hlulani.mealplanner.api.dto.response;

import com.hlulani.mealplanner.domain.entity.MealType;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record MealResponse(
        UUID id,
        String name,
        MealType mealType,
        int antiInflammatoryScore,
        int ironSupport,
        int fiberScore,
        Set<String> tags,
        List<IngredientResponse> ingredients,
        List<String> instructions,
        OffsetDateTime createdAt,
        String imageUrl
) {}

