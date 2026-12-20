package es.upm.app.presentation;

import es.upm.app.data.model.Attraction;
import es.upm.app.data.repositories.AttractionRepository;
import es.upm.app.presentation.cli.AttractionCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AttractionCommandTest {
    @Autowired
    private AttractionCommand attractionCommand;
    @Autowired
    private AttractionRepository attractionRepository;

    @Test
    void testCreateAttractionOk() {
        Attraction created = attractionCommand.createAttraction("Montaña rusa", 120, 24);

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals("Montaña rusa", created.getName()),
                () -> assertEquals(120, created.getMinHeightCm()),
                () -> assertEquals(24, created.getCapacity()),
                () -> assertTrue(attractionRepository.findById(created.getId()).isPresent())
        );
    }

    @Test
    void testCreateAttractionWithoutMinHeightOk() {
        Attraction created = attractionCommand.createAttraction("Noria", null, 40);

        assertAll(
                () -> assertNotNull(created.getId()),
                () -> assertEquals("Noria", created.getName()),
                () -> assertNull(created.getMinHeightCm()),
                () -> assertEquals(40, created.getCapacity()),
                () -> assertTrue(attractionRepository.findById(created.getId()).isPresent())
        );
    }

    @Test
    void testCreateAttractionBlankNameValidationFails() {
        long attractionCount = attractionRepository.count();

        assertThrows(IllegalArgumentException.class,
                () -> attractionCommand.createAttraction(" ", 120, 24));
        assertEquals(attractionCount, attractionRepository.count());
    }

    @Test
    void testCreateAttractionNegativeMinHeightValidationFails() {
        long attractionCount = attractionRepository.count();

        assertThrows(IllegalArgumentException.class,
                () -> attractionCommand.createAttraction("Attraction", -1, 24));
        assertEquals(attractionCount, attractionRepository.count());
    }

    @Test
    void testCreateAttractionNullCapacityValidationFails() {
        long attractionCount = attractionRepository.count();

        assertThrows(IllegalArgumentException.class,
                () -> attractionCommand.createAttraction("Attraction", 120, null));
        assertEquals(attractionCount, attractionRepository.count());
    }

    @Test
    void testCreateAttractionNonPositiveCapacityValidationFails() {
        long attractionCount = attractionRepository.count();

        assertThrows(IllegalArgumentException.class,
                () -> attractionCommand.createAttraction("Attraction", 120, 0));
        assertEquals(attractionCount, attractionRepository.count());
    }

    @Test
    void testListAttractionsOk() {
        attractionCommand.createAttraction("Listed Attraction", 120, 24);

        String table = assertDoesNotThrow(() -> attractionCommand.listAttractions());

        assertNotNull(table);
        assertFalse(table.isBlank());
        assertTrue(table.contains("Listed Attraction"));
    }
}
