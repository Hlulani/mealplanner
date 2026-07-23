package com.hlulani.mealplanner.service;

import com.hlulani.mealplanner.domain.entity.MealType;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface MealPlanService {

    record GenerateMealPlanRequest(
            String duration,
            String fastingStyle,
            int firstMealHour,
            boolean fibroidFocus,
            boolean ironSupport
    ) {}

    record PlannedMeal(MealType mealType, java.util.UUID mealId, String name, String imageUrl) {}

    record DayPlan(LocalDate date, List<PlannedMeal> meals) {}

    record MealPlanResponse(int days, List<DayPlan> daysPlan) {}

    MealPlanResponse generate(GenerateMealPlanRequest req);
}
