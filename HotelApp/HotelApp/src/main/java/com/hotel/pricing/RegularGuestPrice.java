package com.hotel.pricing;

// Тариф «Постоянный гость»: скидка 10% на всю сумму
public class RegularGuestPrice implements PriceStrategy {

    @Override
    public String getName() {
        return "Постоянный гость";
    }

    @Override
    public String getDescription() {
        return "Скидка 10% на всё";
    }

    @Override
    public double calculate(double roomPrice, int nights, double servicesSum) {
        double total = roomPrice * nights + servicesSum;
        return total * 0.9;
    }
}
