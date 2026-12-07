package es.upm.app.services;

import es.upm.app.data.model.Consent;
import es.upm.app.data.repositories.ConsentRepository;
import org.springframework.stereotype.Service;

@Service
public class ConsentService {
    private final ConsentRepository consentRepository;

    public ConsentService(ConsentRepository consentRepository) {
        this.consentRepository = consentRepository;
    }

    public Consent create(Consent consent) {
        consent.onCreate();
        return this.consentRepository.save(consent);
    }
}
