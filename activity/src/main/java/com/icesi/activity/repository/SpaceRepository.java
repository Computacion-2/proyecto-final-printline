package com.icesi.activity.repository;

import com.icesi.activity.model.Space;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpaceRepository extends JpaRepository<Space, Long> {

    List<Space> findByIsActiveTrue();

    List<Space> findBySpaceType(String spaceType);

    List<Space> findByRequiresBookingFalseAndIsActiveTrue();
}