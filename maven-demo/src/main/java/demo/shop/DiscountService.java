package demo.shop;

import org.springframework.stereotype.Service;

@Service
public class DiscountService {

    // CC = 6. Only one happy-path test exists.
    public double discount(boolean vip, int years, double amount) {
        if (amount <= 0) return 0;
        double d = 0;
        if (vip) d += 0.10;
        if (years > 5 && amount > 100) d += 0.05;
        if (amount > 1000) d += 0.02;
        return amount * d;
    }
}
