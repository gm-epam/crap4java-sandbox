package demo.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DiscountServiceTest {

    private final DiscountService service = new DiscountService();

    @Test
    void vipWithLongHistoryGetsDiscount() {
        assertEquals(30.0, service.discount(true, 10, 200), 0.0001);
    }
}
