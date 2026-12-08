# Отель — система управления бронированиями

Учебный проект на Java: настольное приложение для отеля.
Java 17 · Swing (FlatLaf) · JDBC · PostgreSQL · Maven

## Возможности

- **CRUD по 5 таблицам** (номера, гости, услуги, бронирования, услуги в бронировании): просмотр, поиск, добавление, изменение, удаление, сортировка.
- **Новое бронирование:** выбор гостя (с поиском), типа номера, даты заезда и количества ночей. Программа показывает только **свободные** номера на эти даты, считает стоимость по тарифу и сохраняет бронь вместе с услугами в базу (в одной транзакции).
- **Тарифы:** «Обычный», «Постоянный гость» (−10%), «Долгое проживание» (от 7 ночей −15% на номер).
- **Карточки статистики:** номеров, гостей, бронирований, доход от услуг.
- **Страница «Компоненты»:** демонстрация компонентов Swing (из прошлой работы).
- Данные хранятся в PostgreSQL и сохраняются между запусками.

## Структура проекта

```
src/main/java/com/hotel/
├── Main.java                 запуск, создание и связывание всех частей
├── db/                       работа с базой данных
│   ├── DBConnection.java     подключение (Singleton, настройки из db.properties)
│   ├── DAO.java              универсальные CRUD-запросы
│   └── BookingDAO.java       номера, гости, услуги как объекты, сохранение брони
├── model/                    данные
│   ├── Model.java            описание таблиц для CRUD-экрана
│   ├── Room.java, Guest.java, Service.java, Booking.java
├── service/                  бизнес-логика
│   ├── HotelService.java     коллекции List / Map / Set, поиск свободных номеров
│   └── BookingService.java   расчёт цены, проверки, сохранение брони
├── pricing/                  тарифы
│   ├── PriceStrategy.java    интерфейс (Strategy)
│   ├── StandardPrice.java, RegularGuestPrice.java, LongStayPrice.java
│   └── PriceStrategyFactory.java (Factory)
├── controller/
│   ├── Controller.java       CRUD-логика, оповещение подписчиков
│   ├── DataListener.java     интерфейс подписчика (Observer)
│   └── LoadTask.java         загрузка таблицы в отдельном потоке (Runnable)
└── ui/                       интерфейс
    ├── Dashboard.java        главное окно
    ├── BookingPanel.java     страница «Новое бронирование»
    ├── ComponentsPanel.java  страница «Компоненты»
    ├── RecordForm.java       форма добавления/изменения с проверкой
    └── AppStyle.java         единый стиль
```

## Что реализовано по требованиям

| Требование | Где в коде |
|---|---|
| **List** | `HotelService`: списки номеров, гостей, услуг; `Booking`: список услуг; `Controller`: список подписчиков |
| **Map** | `HotelService.roomsByType`: тип номера → номера этого типа (`TreeMap`) |
| **Set** | `HotelService.roomTypes`: типы без повторов (`TreeSet`); `BookingDAO.getBusyRoomIds`: занятые номера (`HashSet`) |
| Операции с коллекциями | заполнение (`fill`), поиск гостей (`findGuests`), поиск свободных номеров и удаление занятых (`getFreeRooms`) |
| for / for-each / Iterator | for-each в `fill`, `servicesSum`; обычный for в `BookingPanel.getChosenServices`; `Iterator.remove()` в `getFreeRooms` |
| **Многопоточность** | `LoadTask` (Runnable): загрузка таблицы и статистики в фоне; `BookingPanel.refreshData`: загрузка гостей/номеров/услуг в отдельном потоке. Результат передаётся в окно через `SwingUtilities.invokeLater` |
| **Strategy** | тарифы `PriceStrategy` — способ расчёта цены выбирается во время работы программы |
| **Factory** | `PriceStrategyFactory.create(name)` — создаёт тариф по названию из списка |
| **Observer** | `DataListener`: `Dashboard` и `BookingPanel` подписаны на `Controller`; после брони или CRUD обновляются таблица, статистика и списки на странице бронирования |
| **Singleton** | `DBConnection.getInstance()` — настройки базы читаются один раз |
| **SOLID** | S — каждый класс отвечает за одно (окно, логика, база, тарифы); O — новый тариф = новый класс, окно не меняется; L — любой тариф подставляется вместо `PriceStrategy`; I — небольшие интерфейсы `PriceStrategy`, `DataListener`; D — сервисы и контроллер создаются в `Main` и передаются через конструкторы |
| **База данных и CRUD** | `DAO`, `BookingDAO`, `Controller`; транзакция при сохранении брони |
| **GUI** | Swing: боковое меню, таблицы, формы, страница бронирования |
| **Секреты** | пароль в `db.properties`, файл исключён через `.gitignore` |

## Запуск

1. Установить PostgreSQL (pgAdmin), Java 17+, IntelliJ IDEA.
2. Скопировать `db.properties.example` → `db.properties` и вписать свой пароль от PostgreSQL.
3. Открыть папку проекта в IntelliJ (File → Open), дождаться загрузки Maven.
4. Запустить `Main.java`. База `hotel_db` и таблицы с тестовыми данными создаются автоматически при первом запуске.
   Можно создать их и вручную: выполнить `src/main/resources/schema.sql` в pgAdmin (Query Tool) в базе `hotel_db`.

## Команда

| Участник | Что сделал |
|---|---|
| Поворова Яна | |
| | |
