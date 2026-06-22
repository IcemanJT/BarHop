package com.barhop.backend.bar;

import com.barhop.backend.auth.AuthPrincipal;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

  @Operation(
      summary = "List bars managed by the current user",
      description = "Returns bars owned by the authenticated bar owner, or all bars for admins."
  )
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "OK"),
      @ApiResponse(responseCode = "401", description = "Authentication required"),
      @ApiResponse(responseCode = "403", description = "Insufficient permissions")
  })
  @GetMapping("/mine")
  public List<BarResponse> getManaged(
      @AuthenticationPrincipal AuthPrincipal principal) {
    return barService.findManagedBy(principal);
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
  public ResponseEntity<BarResponse> create(
      @Valid @RequestBody CreateBarRequest request,
      @AuthenticationPrincipal AuthPrincipal principal) {
    BarResponse created = barService.create(request, principal);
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
  public BarResponse update(
      @PathVariable Long id,
      @Valid @RequestBody UpdateBarRequest request,
      @AuthenticationPrincipal AuthPrincipal principal) {
    return barService.update(id, request, principal);
  }

  @Operation(summary = "Delete a bar", description = "Requires authentication.")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Bar deleted"),
      @ApiResponse(responseCode = "404", description = "Bar not found"),
      @ApiResponse(responseCode = "401", description = "Authentication required")
  })
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(
      @PathVariable Long id,
      @AuthenticationPrincipal AuthPrincipal principal) {
    barService.delete(id, principal);
    return ResponseEntity.noContent().build();
  }
}
