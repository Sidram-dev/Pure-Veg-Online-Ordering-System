package com.jsp.food.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.jsp.food.entity.Meal;

@Repository
public interface MealRepository extends JpaRepository<Meal, Long> {
    // Optional custom queries can go here
	
}
