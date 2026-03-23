package com.icesi.activity.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "system_permissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "permission_name", unique = true, nullable = false, length = 100)
    private String permissionName;

    @Column(name = "resource_name", nullable = false, length = 100)
    private String resourceName;

    @Column(name = "action_name", nullable = false, length = 50)
    private String actionName;

    @Column(name = "description_text", length = 200)
    private String descriptionText;

    // Relaciones
    @JsonIgnore
    @OneToMany(mappedBy = "permission", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RolePermission> rolePermissions = new ArrayList<>();
}