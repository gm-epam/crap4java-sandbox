package demo.shop;

import org.springframework.stereotype.Service;

@Service
public class ShippingService {

    public double cost(String zone, double weight, boolean express, boolean fragile) {
        double price = baseRate(zone) + weightSurcharge(weight);
        if (express) price *= 2;
        return price + fragileSurcharge(fragile, weight);
    }

    private double baseRate(String zone) {
        switch (zone) {
            case "EU": return 5;
            case "US": return 10;
            case "ASIA": return 15;
            default: throw new IllegalArgumentException("Unknown zone: " + zone);
        }
    }

    private double weightSurcharge(double weight) {
        if (weight > 20) return 10;
        if (weight > 5) return 4;
        return 0;
    }

    private double fragileSurcharge(boolean fragile, double weight) {
        return fragile && weight < 10 ? 3 : 0;
    }
}
