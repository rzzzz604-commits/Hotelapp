package com.hotel.ui;

import com.hotel.controller.Controller;
import com.hotel.controller.DataListener;
import com.hotel.model.Booking;
import com.hotel.model.Guest;
import com.hotel.model.Room;
import com.hotel.model.Service;
import com.hotel.pricing.PriceStrategy;
import com.hotel.pricing.PriceStrategyFactory;
import com.hotel.service.BookingService;
import com.hotel.service.HotelService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// Страница «Новое бронирование»: выбрать гостя, тип номера, даты, услуги и тариф —
// программа покажет только свободные номера, посчитает цену и сохранит бронь в базу.
public class BookingPanel extends JPanel implements DataListener {

    private final Controller controller;
    private final HotelService hotelService;
    private final BookingService bookingService;

    // --- компоненты ---
    private final JTextField guestSearch = new JTextField(15);
    private final JComboBox<Guest> guestBox = new JComboBox<>();
    private final JComboBox<String> typeBox = new JComboBox<>();
    private final JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
    private final JSpinner nightsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JComboBox<Room> roomBox = new JComboBox<>();
    private final JLabel freeLabel = new JLabel(" ");
    private final JPanel servicesPanel = new JPanel();
    private final List<JCheckBox> serviceBoxes = new ArrayList<>(); // галочки услуг
    private final List<Service> serviceList = new ArrayList<>();    // услуги в том же порядке
    private final JComboBox<String> tariffBox = new JComboBox<>(PriceStrategyFactory.NAMES);
    private final JLabel tariffInfo = new JLabel(" ");
    private final JLabel detailsLabel = new JLabel(" ");
    private final JLabel totalLabel = new JLabel("Итого: 0 тг");
    private final JProgressBar loadingBar = new JProgressBar();
    private final JLabel statusLabel = new JLabel(" ");
    private final JButton bookBtn = new JButton("Забронировать");

    private boolean filling = false; // true — пока заполняем списки (чтобы не срабатывали слушатели)

    public BookingPanel(Controller controller, HotelService hotelService, BookingService bookingService) {
        this.controller = controller;
        this.hotelService = hotelService;
        this.bookingService = bookingService;

        setLayout(new BorderLayout(0, 15));
        setBackground(AppStyle.BACKGROUND);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(createTop(), BorderLayout.NORTH);
        add(createCenter(), BorderLayout.CENTER);
        add(createBottom(), BorderLayout.SOUTH);

        addListeners();
        refreshData(); // первая загрузка — в фоновом потоке
    }

    // ================= ИНТЕРФЕЙС =================

    private JPanel createTop() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Новое бронирование");
        AppStyle.styleTitle(title);
        top.add(title, BorderLayout.WEST);

        JButton refreshBtn = new JButton("Обновить");
        AppStyle.styleButton(refreshBtn, AppStyle.TEXT_GRAY);
        refreshBtn.addActionListener(e -> refreshData());
        top.add(refreshBtn, BorderLayout.EAST);
        return top;
    }

    private JPanel createCenter() {
        JPanel center = new JPanel(new GridLayout(2, 2, 15, 15));
        center.setOpaque(false);

        // 1. Гость
        AppStyle.styleTextField(guestSearch);
        guestSearch.setToolTipText("Введите часть ФИО или телефона");
        AppStyle.styleComboBox(guestBox);
        center.add(card("1. Гость",
                row("Поиск:", guestSearch),
                row("Гость:", guestBox)));

        // 2. Номер и даты
        AppStyle.styleComboBox(typeBox);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        dateSpinner.setValue(new Date()); // сегодня
        AppStyle.styleSpinner(dateSpinner);
        AppStyle.styleSpinner(nightsSpinner);
        AppStyle.styleComboBox(roomBox);
        freeLabel.setFont(AppStyle.SMALL_FONT);
        freeLabel.setForeground(AppStyle.TEXT_GRAY);
        center.add(card("2. Номер и даты",
                row("Тип номера:", typeBox),
                row("Дата заезда:", dateSpinner),
                row("Ночей:", nightsSpinner),
                row("Свободный номер:", roomBox),
                freeLabel));

        // 3. Услуги (галочки создаются после загрузки из базы)
        servicesPanel.setOpaque(false);
        servicesPanel.setLayout(new BoxLayout(servicesPanel, BoxLayout.Y_AXIS)); // галочки друг под другом
        JPanel servicesCard = card("3. Дополнительные услуги");
        servicesCard.add(servicesPanel, BorderLayout.CENTER); // галочки — под заголовком
        center.add(servicesCard);

        // 4. Тариф и стоимость
        AppStyle.styleComboBox(tariffBox);
        tariffInfo.setFont(AppStyle.SMALL_FONT);
        tariffInfo.setForeground(AppStyle.TEXT_GRAY);
        detailsLabel.setFont(AppStyle.SMALL_FONT);
        detailsLabel.setForeground(AppStyle.TEXT);
        totalLabel.setFont(AppStyle.BIG_NUMBER_FONT);
        totalLabel.setForeground(AppStyle.SIDEBAR);
        center.add(card("4. Тариф и стоимость",
                row("Тариф:", tariffBox),
                tariffInfo,
                detailsLabel,
                totalLabel));

        return center;
    }

    private JPanel createBottom() {
        JPanel bottom = new JPanel(new BorderLayout(15, 0));
        bottom.setOpaque(false);

        JPanel status = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        status.setOpaque(false);
        AppStyle.styleProgressBar(loadingBar);
        loadingBar.setStringPainted(false);
        loadingBar.setPreferredSize(new Dimension(120, 12));
        loadingBar.setVisible(false);
        AppStyle.styleLabel(statusLabel);
        status.add(loadingBar);
        status.add(statusLabel);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton clearBtn = new JButton("Очистить");
        AppStyle.styleButton(clearBtn, AppStyle.TEXT_GRAY);
        AppStyle.styleButton(bookBtn, AppStyle.ACCENT);
        bookBtn.setPreferredSize(new Dimension(160, 34));
        clearBtn.addActionListener(e -> clearForm());
        bookBtn.addActionListener(e -> book());
        buttons.add(clearBtn);
        buttons.add(bookBtn);

        bottom.add(status, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);
        return bottom;
    }

    // ================= СЛУШАТЕЛИ =================

    private void addListeners() {
        // поиск гостя при каждом отпускании клавиши
        guestSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                fillGuests(hotelService.findGuests(guestSearch.getText()));
            }
        });
        // изменились тип, дата или ночи — заново ищем свободные номера
        typeBox.addActionListener(e -> updateRooms());
        dateSpinner.addChangeListener(e -> updateRooms());
        nightsSpinner.addChangeListener(e -> updateRooms());
        // изменились номер или тариф — пересчитываем цену
        roomBox.addActionListener(e -> updatePrice());
        tariffBox.addActionListener(e -> updatePrice());
    }

    // ================= МНОГОПОТОЧНОСТЬ: загрузка данных в фоне =================

    private void refreshData() {
        loadingBar.setIndeterminate(true); // «бегущая» полоска
        loadingBar.setVisible(true);
        statusLabel.setText("Загрузка данных из базы...");
        bookBtn.setEnabled(false);

        // Runnable в виде лямбды: выполняется в отдельном потоке
        Thread thread = new Thread(() -> {
            try {
                hotelService.reload(); // долгая операция — запросы к базе
                SwingUtilities.invokeLater(this::showLoadedData); // обратно в поток Swing
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    stopLoading("Ошибка загрузки: " + e.getMessage());
                });
            }
        }, "BookingDataLoader");
        thread.setDaemon(true);
        thread.start();
    }

    // Показываем загруженные коллекции в компонентах
    private void showLoadedData() {
        filling = true;

        // типы номеров из Set (сохраняем выбранный тип, если он есть)
        Object oldType = typeBox.getSelectedItem();
        typeBox.removeAllItems();
        for (String type : hotelService.getRoomTypes()) {
            typeBox.addItem(type);
        }
        if (oldType != null) {
            typeBox.setSelectedItem(oldType);
        }

        // гости из List
        fillGuests(hotelService.findGuests(guestSearch.getText()));

        // галочки услуг из List
        servicesPanel.removeAll();
        serviceBoxes.clear();
        serviceList.clear();
        for (Service s : hotelService.getServices()) {
            JCheckBox box = new JCheckBox(s.toString());
            AppStyle.styleCheckBox(box);
            box.addActionListener(e -> updatePrice());
            servicesPanel.add(box);
            servicesPanel.add(Box.createVerticalStrut(6));
            serviceBoxes.add(box);
            serviceList.add(s);
        }
        servicesPanel.revalidate();
        servicesPanel.repaint();

        filling = false;
        updateRooms();
        stopLoading("Данные загружены");
        bookBtn.setEnabled(true);
    }

    private void stopLoading(String text) {
        loadingBar.setIndeterminate(false);
        loadingBar.setVisible(false);
        statusLabel.setText(text);
    }

    // Заполнить список гостей (выбранный гость остаётся выбранным, если он есть в списке)
    private void fillGuests(List<Guest> guests) {
        Guest old = (Guest) guestBox.getSelectedItem();
        guestBox.removeAllItems();
        for (Guest g : guests) {
            guestBox.addItem(g);
            if (old != null && g.getId() == old.getId()) {
                guestBox.setSelectedItem(g);
            }
        }
    }

    // ================= ЛОГИКА СТРАНИЦЫ =================

    private LocalDate getCheckIn() {
        Date date = (Date) dateSpinner.getValue();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private int getNights() {
        return (int) nightsSpinner.getValue();
    }

    // Список свободных номеров выбранного типа на выбранные даты
    private void updateRooms() {
        if (filling || typeBox.getSelectedItem() == null) return;
        try {
            List<Room> free = hotelService.getFreeRooms(
                    (String) typeBox.getSelectedItem(), getCheckIn(), getNights());
            filling = true;
            roomBox.removeAllItems();
            for (Room r : free) {
                roomBox.addItem(r);
            }
            filling = false;
            freeLabel.setText(free.isEmpty()
                    ? "Нет свободных номеров на эти даты"
                    : "Свободно номеров: " + free.size() + ", выезд " + getCheckIn().plusDays(getNights()));
        } catch (Exception e) {
            filling = false;
            freeLabel.setText("Ошибка: " + e.getMessage());
        }
        updatePrice();
    }

    // Выбранные услуги
    private List<Service> getChosenServices() {
        List<Service> chosen = new ArrayList<>();
        for (int i = 0; i < serviceBoxes.size(); i++) { // обычный for — нужен индекс
            if (serviceBoxes.get(i).isSelected()) {
                chosen.add(serviceList.get(i));
            }
        }
        return chosen;
    }

    // Пересчёт стоимости по выбранному тарифу (Strategy + Factory)
    private void updatePrice() {
        if (filling) return;
        PriceStrategy strategy = PriceStrategyFactory.create((String) tariffBox.getSelectedItem());
        tariffInfo.setText(strategy.getDescription());

        Room room = (Room) roomBox.getSelectedItem();
        if (room == null) {
            detailsLabel.setText("Номер не выбран");
            totalLabel.setText("Итого: 0 тг");
            return;
        }
        List<Service> chosen = getChosenServices();
        double roomSum = room.getPrice() * getNights();
        double servicesSum = bookingService.servicesSum(chosen);
        double total = bookingService.calculatePrice(room, getNights(), chosen, strategy);

        detailsLabel.setText("Номер: " + (int) room.getPrice() + " × " + getNights() + " = " + (int) roomSum
                + " тг,  услуги: " + (int) servicesSum + " тг");
        totalLabel.setText("Итого: " + Math.round(total) + " тг");
    }

    // Кнопка «Забронировать»
    private void book() {
        Guest guest = (Guest) guestBox.getSelectedItem();
        Room room = (Room) roomBox.getSelectedItem();
        Booking booking = new Booking(guest, room, getCheckIn(), getNights(), getChosenServices());

        // проверка до подтверждения (гость выбран, номер есть, дата не в прошлом)
        try {
            bookingService.check(booking);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return;
        }

        // подтверждение со всеми данными
        String services = "";
        for (Service s : booking.getServices()) {
            services += s.getName() + "; ";
        }
        if (services.isEmpty()) services = "нет";

        String message = "Гость: " + guest.getFullName() + "\n"
                + "Номер: №" + room.getNumber() + " (" + room.getType() + ")\n"
                + "Заезд: " + booking.getCheckIn() + "\n"
                + "Выезд: " + booking.getCheckOut() + " (ночей: " + booking.getNights() + ")\n"
                + "Услуги: " + services + "\n"
                + "Тариф: " + tariffBox.getSelectedItem() + "\n"
                + totalLabel.getText() + "\n\nСохранить бронирование?";
        int answer = JOptionPane.showConfirmDialog(this, message, "Подтверждение бронирования",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;

        try {
            int id = bookingService.book(booking);
            JOptionPane.showMessageDialog(this, "Бронирование №" + id + " сохранено!",
                    "Готово", JOptionPane.INFORMATION_MESSAGE);
            clearServices();
            controller.reload(); // Observer: обновятся таблица, карточки и эта страница
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Не удалось сохранить бронирование:\n" + e.getMessage());
        }
    }

    private void clearServices() {
        for (JCheckBox box : serviceBoxes) {
            box.setSelected(false);
        }
    }

    // Кнопка «Очистить»
    private void clearForm() {
        guestSearch.setText("");
        fillGuests(hotelService.getGuests());
        if (typeBox.getItemCount() > 0) typeBox.setSelectedIndex(0);
        dateSpinner.setValue(new Date());
        nightsSpinner.setValue(1);
        tariffBox.setSelectedIndex(0);
        clearServices();
        updateRooms();
    }

    // ================= OBSERVER =================

    // Данные в базе изменились (добавили гостя, номер, бронь...) — обновляем списки
    @Override
    public void onDataChanged(DefaultTableModel model, String[] stats) {
        refreshData();
    }

    // ================= ВСПОМОГАТЕЛЬНЫЕ =================

    // Карточка: заголовок и строки сверху вниз (строки не растягиваются по высоте)
    private JPanel card(String title, JComponent... rows) {
        JPanel list = new JPanel(new GridLayout(0, 1, 0, 8));
        list.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setFont(AppStyle.BOLD_FONT);
        label.setForeground(AppStyle.SIDEBAR);
        list.add(label);
        for (JComponent r : rows) {
            list.add(r);
        }

        JPanel card = new JPanel(new BorderLayout(0, 8));
        AppStyle.styleCard(card);
        card.add(list, BorderLayout.NORTH);
        return card;
    }

    // Строка «подпись — компонент»
    private JPanel row(String text, JComponent component) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        JLabel label = new JLabel(text);
        AppStyle.styleLabel(label);
        label.setPreferredSize(new Dimension(130, 28));
        row.add(label, BorderLayout.WEST);
        row.add(component, BorderLayout.CENTER);
        return row;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
