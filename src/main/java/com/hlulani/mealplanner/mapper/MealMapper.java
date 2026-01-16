package com.hlulani.mealplanner.mapper;

import com.hlulani.mealplanner.api.dto.request.CreateMealRequest;
import com.hlulani.mealplanner.api.dto.request.IngredientRequest;
import com.hlulani.mealplanner.api.dto.response.IngredientResponse;
import com.hlulani.mealplanner.api.dto.response.MealResponse;
import com.hlulani.mealplanner.domain.entity.Meal;
import com.hlulani.mealplanner.domain.valueobject.Ingredient;

import java.util.List;

public final class MealMapper {

    private MealMapper() {}

    public static Meal toEntity(CreateMealRequest req) {
        Meal meal = new Meal(
                req.name(),
                req.mealType(),
                req.antiInflammatoryScore(),
                req.ironSupport(),
                req.fiberScore(),
                req.tags()
        );

        // Ingredients
        if (req.ingredients() != null) {
            List<Ingredient> mappedIngredients = req.ingredients().stream()
                    .map(i -> new Ingredient(i.name(), i.amount()))
                    .toList();
            meal.getIngredients().addAll(mappedIngredients);
        }

        // Instructions
        if (req.instructions() != null) {
            meal.getInstructions().addAll(req.instructions());
        }

        return meal;
    }

    public static MealResponse toResponse(Meal meal) {
        return new MealResponse(
                meal.getId(),
                meal.getName(),
                meal.getMealType(),
                meal.getAntiInflammatoryScore(),
                meal.getIronSupport(),
                meal.getFiberScore(),
                meal.getTags(),
                meal.getIngredients().stream()
                        .map(i -> new IngredientResponse(i.getName(), i.getAmount()))
                        .toList(),
                meal.getInstructions(),
                meal.getCreatedAt(),
                meal.getImageUrl()
        );
    }
}
