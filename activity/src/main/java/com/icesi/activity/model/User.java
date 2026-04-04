package com.icesi.activity.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 200)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 200)
    private String passwordHash;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "registration_date", nullable = false)
    private LocalDateTime registrationDate;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "last_access")
    private LocalDateTime lastAccess;

    @Column(name = "profile_picture", length = 200)
    private String profilePicture;

    // Relaciones
    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<UserRole> userRoles = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "createdBy")
    private List<Exercise> createdExercises = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "owner")
    private List<Routine> ownedRoutines = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "createdBy")
    private List<Routine> createdRoutines = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<WorkoutSession> workoutSessions = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<Progress> progresses = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<EventRegistration> eventRegistrations = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "recipient")
    private List<Notification> receivedNotifications = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "sender")
    private List<Notification> sentNotifications = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "sender")
    private List<Message> sentMessages = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "receiver")
    private List<Message> receivedMessages = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "trainer")
    private List<TrainerAssignment> trainerAssignments = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<TrainerAssignment> userAssignments = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "trainer")
    private List<Recommendation> trainerRecommendations = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<Recommendation> userRecommendations = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<Report> reports = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "createdBy")
    private List<Report> generatedReports = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "createdBy")
    private List<Event> createdEvents = new ArrayList<>();
}