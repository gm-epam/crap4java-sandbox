package demo.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GradeServiceTest {

    private final GradeService service = new GradeService();

    @Test
    void returnsAForHighScore() {
        assertEquals("A", service.grade(95));
    }

    @Test
    void returnsBForMediumScore() {
        assertEquals("B", service.grade(70));
    }
}
