package es.upm.app.presentation;

import es.upm.app.data.model.Park;
import es.upm.app.data.model.Zone;
import es.upm.app.data.repositories.ParkRepository;
import es.upm.app.data.repositories.ZoneRepository;
import es.upm.app.presentation.cli.ParkCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ParkCommandTest {
    @Autowired
    private ParkCommand parkCommand;
    @Autowired
    private ParkRepository parkRepository;
    @Autowired
    private ZoneRepository zoneRepository;

    @Test
    void testCreateParkOk() {
        Park created = parkCommand.createPark(
                "Park Command",
                "Calle 1",
                LocalTime.of(9, 0),
                LocalTime.of(21, 0),
                "Fantasy",
                "FANTASY"
        );
        Zone zone = created.getZones().getFirst();

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals("Park Command", created.getName()),
                () -> assertEquals("Calle 1", created.getAddress()),
                () -> assertEquals(LocalTime.of(9, 0), created.getOpeningTime()),
                () -> assertEquals(LocalTime.of(21, 0), created.getClosingTime()),
                () -> assertEquals(1, created.getZones().size()),
                () -> assertEquals("Fantasy", zone.getName()),
                () -> assertEquals("FANTASY", zone.getTheme()),
                () -> assertNotNull(zone.getId()),
                () -> assertTrue(parkRepository.findById(created.getId()).isPresent()),
                () -> assertTrue(zoneRepository.findById(zone.getId()).isPresent())
        );
    }

    @Test
    void testCreateParkValidationFails() {
        long parkCount = parkRepository.count();

        assertThrows(IllegalArgumentException.class, () -> parkCommand.createPark(
                " ",
                "Calle 1",
                LocalTime.of(9, 0),
                LocalTime.of(21, 0),
                "Fantasy",
                "FANTASY"
        ));
        assertEquals(parkCount, parkRepository.count());
    }

    @Test
    void testCreateParkInvalidZoneValidationFails() {
        long parkCount = parkRepository.count();

        assertThrows(IllegalArgumentException.class, () -> parkCommand.createPark(
                "Park Command",
                "Calle 1",
                LocalTime.of(9, 0),
                LocalTime.of(21, 0),
                " ",
                "FANTASY"
        ));
        assertEquals(parkCount, parkRepository.count());
    }

    @Test
    void testListParksOk() {
        Park created = parkCommand.createPark(
                "Park Command List",
                "Calle 1",
                LocalTime.of(9, 0),
                LocalTime.of(21, 0),
                "Fantasy",
                "FANTASY"
        );

        String table = assertDoesNotThrow(() -> parkCommand.listParks());

        assertNotNull(table);
        assertFalse(table.isBlank());
        assertTrue(table.contains("Park Command List"));
        assertTrue(table.contains("Zone(id=" + created.getZones().getFirst().getId() + ")"));
    }
}
