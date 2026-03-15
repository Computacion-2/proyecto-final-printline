package com.icesi.activity.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "spaces")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Space {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "space_name", nullable = false, length = 100)
    private String spaceName;

    @Column(name = "space_type", nullable = false, length = 50)
    private String spaceType;

    @Column(name = "space_location", nullable = false, length = 200)
    private String spaceLocation;

    @Column(name = "capacity_num")
    private Integer capacityNum;

    @Column(name = "equipment_desc", length = 500)
    private String equipmentDesc;

    @Column(name = "opening_time")
    private LocalTime openingTime;

    @Column(name = "closing_time")
    private LocalTime closingTime;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "requires_booking", nullable = false)
    private Boolean requiresBooking = false;

    // Relaciones
    @OneToMany(mappedBy = "space")
    private List<Event> events = new ArrayList<>();
}