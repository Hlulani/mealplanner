package com.hlulani.mealplanner.service;

import com.hlulani.mealplanner.api.dto.request.CreateMealRequest;
import com.hlulani.mealplanner.api.dto.response.MealResponse;
import com.hlulani.mealplanner.domain.entity.MealType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface MealService {
    MealResponse create(CreateMealRequest request);

    MealResponse createWithImage(CreateMealRequest request, MultipartFile image);

    List<MealResponse> findAll();
    MealResponse findById(UUID id);

    List<MealResponse> searchMeals(String name, MealType type, Integer minFiber);
}
