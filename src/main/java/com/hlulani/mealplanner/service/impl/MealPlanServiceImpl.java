package com.hlulani.mealplanner.service.impl;

import com.hlulani.mealplanner.domain.entity.Meal;
import com.hlulani.mealplanner.domain.entity.MealType;
import com.hlulani.mealplanner.repository.MealRepository;
import com.hlulani.mealplanner.repository.spec.MealPlanSpecifications;
import com.hlulani.mealplanner.service.MealPlanService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class MealPlanServiceImpl implements MealPlanService {

    private final MealRepository mealRepository;
    private final Random random = new Random();

    public MealPlanServiceImpl(MealRepository mealRepository) {
        this.mealRepository = mealRepository;
    }

    @Override
    public MealPlanResponse generate(GenerateMealPlanRequest req) {
        int days = switch (req.duration()) {
            case "DAYS_7" -> 7;
            case "DAYS_14" -> 14;
            case "DAYS_30" -> 30;
            default -> 7;
        };

        Integer minAnti = req.fibroidFocus() ? 4 : null;
        Integer minIron = req.ironSupport() ? 4 : null;

        // 1) Load ALL meals (fallback pool)
        List<Meal> allMeals = mealRepository.findAll();

        // 2) Load FILTERED meals (preferred pool)
        Specification<Meal> spec = MealPlanSpecifications.withMinimumScores(minAnti, minIron);
        List<Meal> filteredMeals = mealRepository.findAll(spec);

        // If filters are too strict for EVERYTHING, fallback to all
        if (filteredMeals.isEmpty()) {
            filteredMeals = allMeals;
        }

        // Build maps by type
        Map<MealType, List<Meal>> allByType = groupByType(allMeals);
        Map<MealType, List<Meal>> filteredByType = groupByType(filteredMeals);

        List<MealType> typesPerDay = switch (req.fastingStyle()) {
            case "NO_FASTING_3_MEALS" -> List.of(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER);
            case "FASTING_16_8", "FASTING_18_6" -> List.of(MealType.LUNCH, MealType.DINNER);
            default -> List.of(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER);
        };

        List<DayPlan> daysPlan = new ArrayList<>();
        LocalDate start = LocalDate.now();

        for (int i = 0; i < days; i++) {
            LocalDate date = start.plusDays(i);

            List<PlannedMeal> plannedMeals = new ArrayList<>();
            for (MealType t : typesPerDay) {

                // ✅ Prefer filtered pool, but fallback to all meals of that type
                List<Meal> preferred = filteredByType.getOrDefault(t, List.of());
                List<Meal> fallback = allByType.getOrDefault(t, List.of());

                Meal picked = pickRandom(!preferred.isEmpty() ? preferred : fallback);

                if (picked != null) {
                    plannedMeals.add(new PlannedMeal(t, picked.getId(), picked.getName(), picked.getImageUrl()));
                }
            }

            daysPlan.add(new DayPlan(date, plannedMeals));
        }

        return new MealPlanResponse(days, daysPlan);
    }

    private Map<MealType, List<Meal>> groupByType(List<Meal> meals) {
        Map<MealType, List<Meal>> byType = new EnumMap<>(MealType.class);
        for (MealType t : MealType.values()) byType.put(t, new ArrayList<>());
        for (Meal m : meals) byType.get(m.getMealType()).add(m);
        return byType;
    }


    private Meal pickRandom(List<Meal> list) {
        if (list == null || list.isEmpty()) return null;
        return list.get(random.nextInt(list.size()));
    }
}
