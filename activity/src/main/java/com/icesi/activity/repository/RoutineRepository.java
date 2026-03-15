package com.icesi.activity.repository;

import com.icesi.activity.model.Routine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoutineRepository extends JpaRepository<Routine, Long> {

    List<Routine> findByOwnerId(Long ownerId);

    List<Routine> findByCreatedById(Long createdById);

    List<Routine> findByIsTemplateTrue();

    List<Routine> findByIsTemplateFalseAndOwnerId(Long ownerId);
}