package com.barhop.backend.bar;

import com.barhop.backend.bar.dto.BarResponse;
import com.barhop.backend.bar.dto.CreateBarRequest;
import com.barhop.backend.bar.dto.UpdateBarRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/bars")
@Tag(name = "Bars", description = "Manage bars and nearby search")
public class BarController {

  private final BarService barService;

  public BarController(BarService barService) {
    this.barService = barService;
  }

  @Operation(summary = "List all bars")
  @GetMapping
  public List<BarResponse> getAll() {
    return barService.findAll();
  }

  @Operation(
      summary = "Find bars nearby",
      description = "Returns bars within the given radius (km), sorted by distance. " +
          "Declared before /{id} so \"nearby\" is not parsed as an id."
  )
  @GetMapping("/nearby")
  public List<BarResponse> getNearby(
      @Parameter(description = "Latitude of the search point")
      @RequestParam double lat,
      @Parameter(description = "Longitude of the search point")
      @RequestParam double lng,
      @Parameter(description = "Search radius in kilometres (default 5)")
      @RequestParam(defaultValue = "5") double radius) {
    return barService.findNearby(lat, lng, radius);
  }

  @Operation(summary = "Get bar details")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Bar found"),
      @ApiResponse(responseCode = "404", description = "Bar not found")
  })
  @GetMapping("/{id}")
  public BarResponse getById(@PathVariable Long id) {
    return barService.findById(id);
  }

  @Operation(summary = "Create a bar", description = "Requires authentication.")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Bar created"),
      @ApiResponse(responseCode = "400", description = "Invalid request body"),
      @ApiResponse(responseCode = "401", description = "Authentication required")
  })
  @PostMapping
  public ResponseEntity<BarResponse> create(@Valid @RequestBody CreateBarRequest request) {
    BarResponse created = barService.create(request);
    return ResponseEntity.created(URI.create("/api/bars/" + created.id())).body(created);
  }

  @Operation(summary = "Update a bar", description = "Requires authentication.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Bar updated"),
      @ApiResponse(responseCode = "400", description = "Invalid request body"),
      @ApiResponse(responseCode = "404", description = "Bar not found"),
      @ApiResponse(responseCode = "401", description = "Authentication required")
  })
  @PutMapping("/{id}")
  public BarResponse update(@PathVariable Long id, @Valid @RequestBody UpdateBarRequest request) {
    return barService.update(id, request);
  }

  @Operation(summary = "Delete a bar", description = "Requires authentication.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Bar deleted"),
      @ApiResponse(responseCode = "404", description = "Bar not found"),
      @ApiResponse(responseCode = "401", description = "Authentication required")
  })
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    barService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
