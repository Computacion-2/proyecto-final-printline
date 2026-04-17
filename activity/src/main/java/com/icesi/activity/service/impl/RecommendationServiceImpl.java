package com.icesi.activity.service.impl;

import com.icesi.activity.model.Recommendation;
import com.icesi.activity.model.User;
import com.icesi.activity.repository.RecommendationRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.service.IRecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements IRecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public Recommendation create(Recommendation rec, Long trainerId, Long userId) {
        User trainer = userRepository.findById(trainerId)
                .orElseThrow(() -> new RuntimeException("Entrenador no encontrado"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Validate trainer role
        boolean isTrainer = trainer.getUserRoles().stream()
                .anyMatch(ur -> ur.getIsActive() && ur.getRole().getName().equals("TRAINER"));
        if (!isTrainer) {
            throw new RuntimeException("Solo los entrenadores pueden crear recomendaciones");
        }

        rec.setTrainer(trainer);
        rec.setUser(user);
        rec.setRecommendationDate(LocalDateTime.now());
        rec.setReadFlag(false);
        if (rec.getRecommendationType() == null || rec.getRecommendationType().isBlank()) {
            rec.setRecommendationType("GENERAL");
        }

        return recommendationRepository.save(rec);
    }

    @Override
    @Transactional
    public Recommendation update(Long id, Recommendation details) {
        Recommendation rec = recommendationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recomendación no encontrada"));

        if (details.getRecommendationTitle()   != null) rec.setRecommendationTitle(details.getRecommendationTitle());
        if (details.getRecommendationContent() != null) rec.setRecommendationContent(details.getRecommendationContent());
        if (details.getRecommendationType()    != null) rec.setRecommendationType(details.getRecommendationType());
        if (details.getValidUntilDate()        != null) rec.setValidUntilDate(details.getValidUntilDate());

        return recommendationRepository.save(rec);
    }

    @Override
    public Optional<Recommendation> findById(Long id) {
        return recommendationRepository.findById(id);
    }

    @Override
    public List<Recommendation> findAll() {
        return recommendationRepository.findAll();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!recommendationRepository.existsById(id)) {
            throw new RuntimeException("Recomendación no encontrada");
        }
        recommendationRepository.deleteById(id);
    }

    @Override
    public List<Recommendation> findByUser(Long userId) {
        return recommendationRepository.findByUserIdOrderByRecommendationDateDesc(userId);
    }

    @Override
    public List<Recommendation> findByTrainer(Long trainerId) {
        return recommendationRepository.findByTrainerIdOrderByRecommendationDateDesc(trainerId);
    }

    @Override
    public List<Recommendation> findUnreadByUser(Long userId) {
        return recommendationRepository.findByUserIdAndReadFlagFalse(userId);
    }

    @Override
    public long countUnreadByUser(Long userId) {
        return recommendationRepository.countByUserIdAndReadFlagFalse(userId);
    }

    @Override
    @Transactional
    public Recommendation markAsRead(Long id) {
        Recommendation rec = recommendationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recomendación no encontrada"));
        rec.setReadFlag(true);
        rec.setReadDate(LocalDateTime.now());
        return recommendationRepository.save(rec);
    }
}