package com.hotel.pricing;

// Паттерн Strategy: способ расчёта стоимости проживания (тариф).
// Каждый тариф — отдельный класс с этим интерфейсом, их можно подменять друг другом (LSP).
public interface PriceStrategy {

    // Название тарифа для списка в окне
    String getName();

    // Короткое описание тарифа
    String getDescription();

    // roomPrice — цена номера за ночь, nights — ночей, servicesSum — сумма услуг
    double calculate(double roomPrice, int nights, double servicesSum);
}
