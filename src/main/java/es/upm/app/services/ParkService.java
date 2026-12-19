package es.upm.app.services;

import es.upm.app.data.model.Park;
import es.upm.app.data.repositories.ParkRepository;
import org.springframework.stereotype.Service;

@Service
public class ParkService {
    private final ParkRepository parkRepository;

    public ParkService(ParkRepository parkRepository) {
        this.parkRepository = parkRepository;
    }

    public Park create(Park park) {
        return this.parkRepository.save(park);
    }
}
