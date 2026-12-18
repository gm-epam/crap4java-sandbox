package demo.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ShippingServiceTest {

    private final ShippingService service = new ShippingService();

    @Test
    void euLightParcel() {
        assertEquals(5.0, service.cost("EU", 1, false, false), 0.0001);
    }

    @Test
    void usMediumParcel() {
        assertEquals(14.0, service.cost("US", 10, false, false), 0.0001);
    }

    @Test
    void asiaHeavyParcel() {
        assertEquals(25.0, service.cost("ASIA", 25, false, false), 0.0001);
    }

    @Test
    void expressDoublesPrice() {
        assertEquals(10.0, service.cost("EU", 3, true, false), 0.0001);
    }

    @Test
    void expressAppliesAfterWeightSurcharge() {
        assertEquals(40.0, service.cost("US", 25, true, false), 0.0001);
    }

    @Test
    void fragileLightParcelAddsSurcharge() {
        assertEquals(8.0, service.cost("EU", 3, false, true), 0.0001);
    }

    @Test
    void fragileHeavyParcelHasNoFragileSurcharge() {
        assertEquals(9.0, service.cost("EU", 15, false, true), 0.0001);
    }

    @Test
    void unknownZoneIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.cost("MARS", 1, false, false));
    }
}
