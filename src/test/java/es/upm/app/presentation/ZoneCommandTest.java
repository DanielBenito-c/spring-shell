package es.upm.app.presentation;

import es.upm.app.data.model.Attraction;
import es.upm.app.data.model.Park;
import es.upm.app.data.model.Zone;
import es.upm.app.data.repositories.AttractionRepository;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.ZoneRepository;
import es.upm.app.presentation.cli.ZoneCommand;
import es.upm.app.services.exceptions.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ZoneCommandTest {
    @Autowired
    private ZoneCommand zoneCommand;
    @Autowired
    private ZoneRepository zoneRepository;
    @Autowired
    private ParkRepository parkRepository;
    @Autowired
    private AttractionRepository attractionRepository;

    private Park persistPark(String name) {
        return parkRepository.saveAndFlush(Park.builder()
                .name(name)
                .address("Address")
                .openingTime(LocalTime.of(9, 0))
                .closingTime(LocalTime.of(21, 0))
                .zoneName("Initial Zone")
                .zoneTheme("Initial Theme")
                .build());
    }

    private Attraction persistAttraction(String name) {
        return attractionRepository.saveAndFlush(Attraction.builder()
                .name(name)
                .minHeightCm(100)
                .capacity(20)
                .build());
    }

    private Zone persistedZone(Park park, String name) {
        return parkRepository.findById(park.getId()).orElseThrow().getZones().stream()
                .filter(zone -> zone.getName().equals(name))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void testCreateZoneOk() {
        Park park = persistPark("Zone Command Park");
        Attraction first = persistAttraction("Attraction 1");
        Attraction second = persistAttraction("Attraction 2");

        Zone created = zoneCommand.createZone(
                park.getId(),
                List.of(first.getId(), second.getId()),
                "Fantasy Land",
                "FANTASY"
        );
        Zone persisted = persistedZone(park, "Fantasy Land");

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals(persisted.getId(), created.getId()),
                () -> assertEquals("Fantasy Land", created.getName()),
                () -> assertEquals("FANTASY", created.getTheme()),
                () -> assertEquals(2, created.getAttractions().size()),
                () -> assertEquals(2, persisted.getAttractions().size()),
                () -> assertTrue(zoneRepository.findById(persisted.getId()).isPresent()),
                () -> assertEquals(2, parkRepository.findById(park.getId()).orElseThrow().getZones().size())
        );
    }

    @Test
    void testCreateZoneWithoutAttractionsOk() {
        Park park = persistPark("Zone Command No Attractions");

        Zone created = zoneCommand.createZone(
                park.getId(),
                List.of(),
                "Empty Zone",
                "Theme"
        );
        Zone persisted = persistedZone(park, "Empty Zone");

        assertAll(
                () -> assertNotNull(persisted.getId()),
                () -> assertTrue(created.getAttractions().isEmpty()),
                () -> assertTrue(persisted.getAttractions().isEmpty()),
                () -> assertTrue(zoneRepository.findById(persisted.getId()).isPresent())
        );
    }

    @Test
    void testCreateZoneValidationFails() {
        Park park = persistPark("Zone Command Invalid Zone");
        long zoneCount = zoneRepository.count();

        assertThrows(IllegalArgumentException.class, () -> zoneCommand.createZone(
                park.getId(),
                List.of(),
                " ",
                "Theme"
        ));
        assertEquals(zoneCount, zoneRepository.count());
    }

    @Test
    void testCreateZoneParkNotFound() {
        assertThrows(NotFoundException.class, () -> zoneCommand.createZone(
                -1L,
                List.of(),
                "Zone",
                "Theme"
        ));
    }

    @Test
    void testCreateZoneAttractionNotFound() {
        Park park = persistPark("Zone Command Missing Attraction");
        long zoneCount = zoneRepository.count();

        assertThrows(NotFoundException.class, () -> zoneCommand.createZone(
                park.getId(),
                List.of(-1L),
                "Zone",
                "Theme"
        ));
        assertEquals(zoneCount, zoneRepository.count());
    }

    @Test
    void testListZonesOk() {
        Park park = persistPark("Zone Command List Park");
        Attraction attraction = persistAttraction("Listed Attraction");
        zoneCommand.createZone(park.getId(), List.of(attraction.getId()), "Listed Zone", "Listed Theme");

        String table = assertDoesNotThrow(() -> zoneCommand.listZones());

        assertNotNull(table);
        assertFalse(table.isBlank());
        assertTrue(table.contains("Listed Zone"));
        assertTrue(table.contains("Listed Theme"));
        assertTrue(table.contains("Attraction(id=" + attraction.getId() + ")"));
    }
}
