package com.hotel.pricing;

// Обычный тариф: номер × ночи + услуги, без скидок
public class StandardPrice implements PriceStrategy {

    @Override
    public String getName() {
        return "Обычный";
    }

    @Override
    public String getDescription() {
        return "Без скидок";
    }

    @Override
    public double calculate(double roomPrice, int nights, double servicesSum) {
        return roomPrice * nights + servicesSum;
    }
}
