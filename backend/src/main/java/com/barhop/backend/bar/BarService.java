package com.barhop.backend.bar;

import com.barhop.backend.bar.dto.BarResponse;
import com.barhop.backend.bar.dto.CreateBarRequest;
import com.barhop.backend.bar.dto.UpdateBarRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;

@Service
public class BarService {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private final BarRepository barRepository;

    public BarService(BarRepository barRepository) {
        this.barRepository = barRepository;
    }

    @Transactional(readOnly = true)
    public List<BarResponse> findAll() {
        return barRepository.findAll().stream().map(BarResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BarResponse findById(Long id) {
        return BarResponse.from(getBarOrThrow(id));
    }

    /**
     * Returns bars within {@code radiusKm} of the given point, nearest first.
     * Distance is computed with the Haversine formula so no database
     * extension (PostGIS / earthdistance) is required.
     */
    @Transactional(readOnly = true)
    public List<BarResponse> findNearby(double lat, double lng, double radiusKm) {
        return barRepository.findAllWithCoordinates().stream()
                .map(bar -> new BarDistance(bar, haversineKm(
                        lat, lng,
                        bar.getLatitude().doubleValue(),
                        bar.getLongitude().doubleValue())))
                .filter(bd -> bd.distanceKm() <= radiusKm)
                .sorted(Comparator.comparingDouble(BarDistance::distanceKm))
                .map(bd -> BarResponse.from(bd.bar()))
                .toList();
    }

    @Transactional
    public BarResponse create(CreateBarRequest req) {
        Bar bar = new Bar();
        bar.setName(req.name());
        bar.setDescription(req.description());
        bar.setAddress(req.address());
        bar.setLatitude(req.latitude());
        bar.setLongitude(req.longitude());
        bar.setOpeningHours(req.openingHours());
        bar.setOwnerId(req.ownerId());
        return BarResponse.from(barRepository.save(bar));
    }

    @Transactional
    public BarResponse update(Long id, UpdateBarRequest req) {
        Bar bar = getBarOrThrow(id);
        bar.setName(req.name());
        bar.setDescription(req.description());
        bar.setAddress(req.address());
        bar.setLatitude(req.latitude());
        bar.setLongitude(req.longitude());
        bar.setOpeningHours(req.openingHours());
        return BarResponse.from(barRepository.save(bar));
    }

    @Transactional
    public void delete(Long id) {
        if (!barRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bar not found with id: " + id);
        }
        barRepository.deleteById(id);
    }

    private Bar getBarOrThrow(Long id) {
        return barRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bar not found with id: " + id));
    }

    private static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private record BarDistance(Bar bar, double distanceKm) {
    }
}
