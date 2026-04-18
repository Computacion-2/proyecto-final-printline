package com.icesi.activity.service;

import com.icesi.activity.model.Space;

import java.util.List;
import java.util.Optional;

public interface ISpaceService {

    Space create(Space space);
    Space update(Long id, Space details);
    Optional<Space> findById(Long id);
    List<Space> findAll();
    void delete(Long id);

    List<Space> findActive();
    List<Space> findByType(String type);
    List<Space> findOpenAccess();
}
