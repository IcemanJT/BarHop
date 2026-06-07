package com.barhop.backend.bar;

import com.barhop.backend.bar.dto.BarResponse;
import com.barhop.backend.bar.dto.CreateBarRequest;
import com.barhop.backend.bar.dto.UpdateBarRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/bars")
public class BarController {

    private final BarService barService;

    public BarController(BarService barService) {
        this.barService = barService;
    }

    @GetMapping
    public List<BarResponse> getAll() {
        return barService.findAll();
    }

    /**
     * Nearby search. Declared before {@code /{id}} so "nearby" is not parsed
     * as a path variable. {@code radius} is in kilometres (default 5).
     */
    @GetMapping("/nearby")
    public List<BarResponse> getNearby(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "5") double radius) {
        return barService.findNearby(lat, lng, radius);
    }

    @GetMapping("/{id}")
    public BarResponse getById(@PathVariable Long id) {
        return barService.findById(id);
    }

    @PostMapping
    public ResponseEntity<BarResponse> create(@Valid @RequestBody CreateBarRequest request) {
        BarResponse created = barService.create(request);
        return ResponseEntity.created(URI.create("/api/bars/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public BarResponse update(@PathVariable Long id, @Valid @RequestBody UpdateBarRequest request) {
        return barService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        barService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
