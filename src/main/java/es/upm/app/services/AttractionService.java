package es.upm.app.services;

import es.upm.app.data.model.Attraction;
import es.upm.app.data.repositories.AttractionRepository;
import org.springframework.stereotype.Service;

@Service
public class AttractionService {
    private final AttractionRepository attractionRepository;

    public AttractionService(AttractionRepository attractionRepository) {
        this.attractionRepository = attractionRepository;
    }

    public Attraction create(Attraction attraction) {
        return this.attractionRepository.save(attraction);
    }
}
