package com.icesi.activity.service;

import com.icesi.activity.model.Recommendation;

import java.util.List;
import java.util.Optional;

public interface IRecommendationService {

    Recommendation create(Recommendation rec, Long trainerId, Long userId);
    Recommendation update(Long id, Recommendation details);
    Optional<Recommendation> findById(Long id);
    List<Recommendation> findAll();
    void delete(Long id);

    List<Recommendation> findByUser(Long userId);
    List<Recommendation> findByTrainer(Long trainerId);
    List<Recommendation> findUnreadByUser(Long userId);
    long countUnreadByUser(Long userId);
    Recommendation markAsRead(Long id);
}