package com.hlulani.mealplanner.repository.spec;

import com.hlulani.mealplanner.domain.entity.Meal;
import org.springframework.data.jpa.domain.Specification;

public class MealPlanSpecifications {

    private MealPlanSpecifications() {}

    public static Specification<Meal> withMinimumScores(Integer minAntiInflammatory, Integer minIronSupport) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();

            if (minAntiInflammatory != null) {
                predicates = cb.and(predicates, cb.greaterThanOrEqualTo(root.get("antiInflammatoryScore"), minAntiInflammatory));
            }

            if (minIronSupport != null) {
                predicates = cb.and(predicates, cb.greaterThanOrEqualTo(root.get("ironSupport"), minIronSupport));
            }

            return predicates;
        };
    }
}
