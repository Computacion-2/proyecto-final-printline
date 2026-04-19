package com.icesi.activity.service.impl;

import com.icesi.activity.model.Space;
import com.icesi.activity.repository.SpaceRepository;
import com.icesi.activity.service.ISpaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SpaceServiceImpl implements ISpaceService {

    private final SpaceRepository spaceRepository;

    @Override
    @Transactional
    public Space create(Space space) {
        if (space.getIsActive() == null) space.setIsActive(true);
        if (space.getRequiresBooking() == null) space.setRequiresBooking(false);
        return spaceRepository.save(space);
    }

    @Override
    @Transactional
    public Space update(Long id, Space details) {
        Space space = spaceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Espacio no encontrado"));

        if (details.getSpaceName()     != null) space.setSpaceName(details.getSpaceName());
        if (details.getSpaceType()     != null) space.setSpaceType(details.getSpaceType());
        if (details.getSpaceLocation() != null) space.setSpaceLocation(details.getSpaceLocation());
        if (details.getCapacityNum()   != null) space.setCapacityNum(details.getCapacityNum());
        if (details.getEquipmentDesc() != null) space.setEquipmentDesc(details.getEquipmentDesc());
        if (details.getOpeningTime()   != null) space.setOpeningTime(details.getOpeningTime());
        if (details.getClosingTime()   != null) space.setClosingTime(details.getClosingTime());
        if (details.getIsActive()      != null) space.setIsActive(details.getIsActive());
        if (details.getRequiresBooking() != null) space.setRequiresBooking(details.getRequiresBooking());

        return spaceRepository.save(space);
    }

    @Override
    public Optional<Space> findById(Long id) {
        return spaceRepository.findById(id);
    }

    @Override
    public List<Space> findAll() {
        return spaceRepository.findAll();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Space space = spaceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Espacio no encontrado"));
        space.setIsActive(false);
        spaceRepository.save(space);
    }

    @Override
    public List<Space> findActive() {
        return spaceRepository.findByIsActiveTrue();
    }

    @Override
    public List<Space> findByType(String type) {
        return spaceRepository.findBySpaceType(type);
    }

    @Override
    public List<Space> findOpenAccess() {
        return spaceRepository.findByRequiresBookingFalseAndIsActiveTrue();
    }
}
