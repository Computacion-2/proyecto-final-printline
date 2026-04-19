package com.icesi.activity.repository;

import com.icesi.activity.model.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    List<Recommendation> findByUserIdOrderByRecommendationDateDesc(Long userId);

    List<Recommendation> findByTrainerIdOrderByRecommendationDateDesc(Long trainerId);

    List<Recommendation> findByUserIdAndReadFlagFalse(Long userId);

    long countByUserIdAndReadFlagFalse(Long userId);

    List<Recommendation> findByRecommendationType(String type);
}