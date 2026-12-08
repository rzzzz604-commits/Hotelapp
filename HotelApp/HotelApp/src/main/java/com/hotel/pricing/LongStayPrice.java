package com.hotel.pricing;

// Тариф «Долгое проживание»: от 7 ночей — скидка 15% на номер (услуги без скидки)
public class LongStayPrice implements PriceStrategy {

    @Override
    public String getName() {
        return "Долгое проживание";
    }

    @Override
    public String getDescription() {
        return "От 7 ночей — скидка 15% на номер";
    }

    @Override
    public double calculate(double roomPrice, int nights, double servicesSum) {
        double roomSum = roomPrice * nights;
        if (nights >= 7) {
            roomSum = roomSum * 0.85;
        }
        return roomSum + servicesSum;
    }
}
