package com.icesi.activity.controller;

import com.icesi.activity.model.Space;
import com.icesi.activity.service.ISpaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/spaces")
@RequiredArgsConstructor
public class SpaceApiController {

    private final ISpaceService spaceService;

    // GET /api/spaces
    @GetMapping
    public ResponseEntity<List<Space>> getAll(
            @RequestParam(required = false) String type,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly,
            @RequestParam(required = false, defaultValue = "false") boolean openAccess) {

        if (openAccess)   return ResponseEntity.ok(spaceService.findOpenAccess());
        if (type != null) return ResponseEntity.ok(spaceService.findByType(type));
        if (activeOnly)   return ResponseEntity.ok(spaceService.findActive());
        return ResponseEntity.ok(spaceService.findAll());
    }

    // GET /api/spaces/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Space> getById(@PathVariable Long id) {
        return spaceService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/spaces
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Space> create(@RequestBody Space space) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(spaceService.create(space));
    }

    // PUT /api/spaces/{id}
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Space> update(
            @PathVariable Long id,
            @RequestBody Space details) {
        return ResponseEntity.ok(spaceService.update(id, details));
    }

    // DELETE /api/spaces/{id}  — soft deactivate
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        spaceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}