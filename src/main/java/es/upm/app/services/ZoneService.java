package es.upm.app.services;

import es.upm.app.data.model.Zone;
import es.upm.app.data.model.Attraction;
import es.upm.app.data.repositories.AttractionRepository;
import es.upm.app.data.repositories.ZoneRepository;
import es.upm.app.services.exceptions.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ZoneService {
    private final ZoneRepository zoneRepository;
    private final AttractionRepository attractionRepository;

    public ZoneService(ZoneRepository zoneRepository, AttractionRepository attractionRepository) {
        this.zoneRepository = zoneRepository;
        this.attractionRepository = attractionRepository;
    }

    @Transactional
    public Zone create(Zone zone, List<Long> attractionIds) {
        List<Attraction> attractions =
                attractionRepository.findAttractionsById(attractionIds)
                        .orElseThrow(() -> new NotFoundException(
                                "attractions not found with ids: " + attractionIds
                        ));

        attractions.forEach(zone::addAttraction);
        return zoneRepository.save(zone);
    }
}
