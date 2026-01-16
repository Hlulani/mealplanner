package com.hlulani.mealplanner.domain.entity;

import com.hlulani.mealplanner.domain.valueobject.Ingredient;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.*;

@Entity
@Table(name = "meals")
public class Meal {

    // --------------------
    // Identifiers
    // --------------------

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // --------------------
    // Core fields
    // --------------------

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MealType mealType;

    @Column(nullable = false)
    private int antiInflammatoryScore;

    @Column(nullable = false)
    private int ironSupport;

    @Column(nullable = false)
    private int fiberScore;

    @Column(name = "image_url")
    private String imageUrl;

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // --------------------
    // Collections
    // --------------------

    @ElementCollection
    @CollectionTable(
            name = "meal_tags",
            joinColumns = @JoinColumn(name = "meal_id")
    )
    @Column(name = "tag", nullable = false)
    private Set<String> tags = new HashSet<>();

    @ElementCollection
    @CollectionTable(
            name = "meal_ingredients",
            joinColumns = @JoinColumn(name = "meal_id")
    )
    @AttributeOverrides({
            @AttributeOverride(name = "name", column = @Column(name = "name", nullable = false)),
            @AttributeOverride(name = "amount", column = @Column(name = "amount"))
    })
    private Set<Ingredient> ingredients = new HashSet<>();

    @ElementCollection
    @CollectionTable(
            name = "meal_instructions",
            joinColumns = @JoinColumn(name = "meal_id")
    )
    @OrderColumn(name = "step_order")
    @Column(name = "instruction", nullable = false)
    private List<String> instructions = new ArrayList<>();

    // --------------------
    // Audit
    // --------------------

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    // --------------------
    // Constructors
    // --------------------

    protected Meal() {
        // for JPA
    }

    public Meal(
            String name,
            MealType mealType,
            int antiInflammatoryScore,
            int ironSupport,
            int fiberScore,
            List<String> tags
    ) {
        this.name = name;
        this.mealType = mealType;
        this.antiInflammatoryScore = antiInflammatoryScore;
        this.ironSupport = ironSupport;
        this.fiberScore = fiberScore;
        if (tags != null) {
            this.tags.addAll(tags);
        }
    }

    // --------------------
    // Lifecycle hooks
    // --------------------

    @PrePersist
    void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }

    // --------------------
    // Getters
    // --------------------

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public MealType getMealType() {
        return mealType;
    }

    public int getAntiInflammatoryScore() {
        return antiInflammatoryScore;
    }

    public int getIronSupport() {
        return ironSupport;
    }

    public int getFiberScore() {
        return fiberScore;
    }

    public Set<String> getTags() {
        return tags;
    }

    public Set<Ingredient> getIngredients() {
        return ingredients;
    }

    public List<String> getInstructions() {
        return instructions;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
