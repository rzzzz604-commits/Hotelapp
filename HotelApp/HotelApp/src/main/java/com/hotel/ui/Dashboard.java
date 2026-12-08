package com.hotel.ui;

import com.hotel.controller.Controller;
import com.hotel.controller.DataListener;
import com.hotel.model.Model;
import com.hotel.service.BookingService;
import com.hotel.service.HotelService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Главное окно приложения: только интерфейс и обработчики кнопок.
// Работа с базой — в Controller, оформление — в AppStyle.
// Dashboard — подписчик (Observer): когда Controller загрузил данные, вызывается onDataChanged().
public class Dashboard extends JFrame implements DataListener {

    private final JTable table = new JTable();
    private final JLabel titleLabel = new JLabel();
    private final JLabel countLabel = new JLabel();
    private final JTextField searchField = new JTextField(18);
    private final JLabel[] statValues = new JLabel[4];
    private final JButton[] navButtons = new JButton[Model.ALL.length];
    private final JButton bookingButton = new JButton("Новое бронирование");
    private final JButton componentsButton = new JButton("Компоненты");

    // переключение страниц: таблицы, «Новое бронирование», «Компоненты»
    private final CardLayout pages = new CardLayout();
    private final JPanel pagesPanel = new JPanel(pages);

    private final Controller controller;

    public Dashboard(Controller controller, HotelService hotelService, BookingService bookingService) {
        this.controller = controller;

        setTitle("Отель — управление бронированиями");
        setSize(1150, 700);
        setMinimumSize(new Dimension(980, 600));
        setLocationRelativeTo(null); // по центру экрана
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        for (int i = 0; i < statValues.length; i++) {
            statValues[i] = new JLabel("0");
        }

        BookingPanel bookingPanel = new BookingPanel(controller, hotelService, bookingService);

        // подписываемся на изменения данных (Observer)
        controller.addListener(this);
        controller.addListener(bookingPanel);

        pagesPanel.add(createContent(), "table");
        pagesPanel.add(bookingPanel, "booking");
        pagesPanel.add(new ComponentsPanel(), "components");

        setLayout(new BorderLayout());
        add(createSidebar(), BorderLayout.WEST);
        add(pagesPanel, BorderLayout.CENTER);

        openTable(Model.ALL[0]);
    }

    // ================= БОКОВАЯ ПАНЕЛЬ =================

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AppStyle.SIDEBAR);
        sidebar.setBorder(new EmptyBorder(20, 15, 20, 15));
        sidebar.setPreferredSize(new Dimension(230, 0));

        JLabel logo = new JLabel("Отель");
        logo.setFont(AppStyle.LOGO_FONT);
        logo.setForeground(AppStyle.WHITE);
        sidebar.add(logo);

        JLabel subtitle = new JLabel("CRUD-приложение");
        subtitle.setFont(AppStyle.TEXT_FONT);
        subtitle.setForeground(AppStyle.TEXT_LIGHT);
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(25));

        // кнопка для каждой таблицы
        for (int i = 0; i < Model.ALL.length; i++) {
            Model m = Model.ALL[i];
            JButton b = new JButton(m.title);
            navButtons[i] = b;
            AppStyle.styleMenuButton(b);
            b.addActionListener(e -> openTable(m));
            sidebar.add(b);
            sidebar.add(Box.createVerticalStrut(5));
        }

        // страницы, не связанные с одной таблицей
        sidebar.add(Box.createVerticalStrut(15));
        AppStyle.styleMenuButton(bookingButton);
        bookingButton.addActionListener(e -> openPage("booking", bookingButton));
        sidebar.add(bookingButton);
        sidebar.add(Box.createVerticalStrut(5));

        AppStyle.styleMenuButton(componentsButton);
        componentsButton.addActionListener(e -> openPage("components", componentsButton));
        sidebar.add(componentsButton);

        sidebar.add(Box.createVerticalGlue()); // всё остальное — вниз

        JButton reset = new JButton("Сбросить данные");
        reset.setToolTipText("Вернуть базу к тестовым данным");
        reset.setFont(AppStyle.SMALL_FONT);
        reset.setBackground(AppStyle.LIGHT_PINK);
        reset.setForeground(AppStyle.SIDEBAR);
        reset.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        reset.addActionListener(e -> resetData());
        sidebar.add(reset);
        sidebar.add(Box.createVerticalStrut(10));

        JLabel about = new JLabel("<html>Тема 5 «Отель»<br>Java Swing + JDBC + PostgreSQL</html>");
        about.setFont(AppStyle.SMALL_FONT);
        about.setForeground(AppStyle.TEXT_LIGHT);
        sidebar.add(about);

        return sidebar;
    }

    // ================= СТРАНИЦА С ТАБЛИЦЕЙ =================

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(0, 15));
        content.setBackground(AppStyle.BACKGROUND);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- верх: заголовок + поиск + карточки ---
        JPanel top = new JPanel(new BorderLayout(0, 15));
        top.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        AppStyle.styleTitle(titleLabel);
        titleRow.add(titleLabel, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        JLabel searchLabel = new JLabel("Поиск:");
        AppStyle.styleLabel(searchLabel);
        AppStyle.styleTextField(searchField);
        searchField.addActionListener(e -> controller.load(searchField.getText())); // Enter
        JButton searchBtn = new JButton("Найти");
        AppStyle.styleButton(searchBtn, AppStyle.ACCENT);
        searchBtn.addActionListener(e -> controller.load(searchField.getText()));
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        titleRow.add(searchPanel, BorderLayout.EAST);
        top.add(titleRow, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setOpaque(false);
        String[] cardNames = {"Номеров", "Гостей", "Бронирований", "Доход от услуг, тг"};
        for (int i = 0; i < 4; i++) {
            cards.add(AppStyle.createCard(cardNames[i], statValues[i]));
        }
        top.add(cards, BorderLayout.CENTER);
        content.add(top, BorderLayout.NORTH);

        // --- центр: таблица с прокруткой ---
        AppStyle.styleTable(table);
        table.setAutoCreateRowSorter(true); // сортировка по клику на заголовок
        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScrollPane(scroll);
        content.add(scroll, BorderLayout.CENTER);

        // --- низ: количество записей + кнопки CRUD ---
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        countLabel.setFont(AppStyle.TEXT_FONT);
        countLabel.setForeground(AppStyle.TEXT_GRAY);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");
        AppStyle.styleButton(addBtn, AppStyle.ACCENT);
        AppStyle.styleButton(editBtn, AppStyle.ACCENT);
        AppStyle.styleButton(deleteBtn, AppStyle.DANGER);
        AppStyle.styleButton(refreshBtn, AppStyle.TEXT_GRAY);

        // обработчики кнопок: показать форму -> передать данные контроллеру
        addBtn.addActionListener(e -> addRecord());
        editBtn.addActionListener(e -> editRecord());
        deleteBtn.addActionListener(e -> deleteRecord());
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            controller.load("");
        });

        buttons.add(addBtn);
        buttons.add(editBtn);
        buttons.add(deleteBtn);
        buttons.add(refreshBtn);

        bottom.add(countLabel, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);
        content.add(bottom, BorderLayout.SOUTH);

        return content;
    }

    // ================= ОБРАБОТЧИКИ КНОПОК =================

    private void addRecord() {
        Model m = controller.getCurrent();
        Object[] values = RecordForm.show(this, m, "Добавить: " + m.title, null);
        if (values != null && controller.add(values)) {
            showInfo("Запись добавлена.");
        }
    }

    private void editRecord() {
        int id = getSelectedId();
        if (id == -1) return;
        Object[] old = controller.findById(id);
        if (old == null) {
            showError("Запись не найдена. Нажмите Refresh.");
            return;
        }
        Model m = controller.getCurrent();
        Object[] values = RecordForm.show(this, m, "Изменить: " + m.title + " (ID " + id + ")", old);
        if (values != null && controller.edit(id, values)) {
            showInfo("Запись изменена.");
        }
    }

    private void deleteRecord() {
        int id = getSelectedId();
        if (id == -1) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Удалить запись с ID " + id + "?\nСвязанные записи тоже будут удалены.",
                "Подтверждение удаления", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION && controller.delete(id)) {
            showInfo("Запись удалена.");
        }
    }

    private void resetData() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Все изменения будут удалены, и база вернётся к тестовым данным. Продолжить?",
                "Сброс данных", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        searchField.setText("");
        if (controller.reset()) {
            showInfo("База пересоздана с тестовыми данными.");
        }
    }

    // ID выбранной строки (первая колонка). -1 — если ничего не выбрано
    private int getSelectedId() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            showError("Сначала выберите строку в таблице.");
            return -1;
        }
        int row = table.convertRowIndexToModel(viewRow); // учитываем сортировку
        return (Integer) table.getModel().getValueAt(row, 0);
    }

    // ================= OBSERVER: реакция на изменения данных =================

    @Override
    public void onLoadingStarted() {
        countLabel.setText("Загрузка...");
    }

    @Override
    public void onDataChanged(DefaultTableModel model, String[] stats) {
        table.setModel(model);
        countLabel.setText("Записей: " + model.getRowCount());
        for (int i = 0; i < statValues.length; i++) {
            statValues[i].setText(stats[i]);
        }
    }

    @Override
    public void onError(String message) {
        countLabel.setText("Ошибка загрузки");
        showError(message);
    }

    // ================= ПЕРЕКЛЮЧЕНИЕ СТРАНИЦ =================

    // Открыть таблицу из бокового меню
    private void openTable(Model m) {
        controller.setCurrent(m);
        titleLabel.setText(m.title);
        searchField.setText("");
        highlightMenu(null);
        for (int i = 0; i < Model.ALL.length; i++) {
            AppStyle.setMenuButtonActive(navButtons[i], Model.ALL[i] == m);
        }
        pages.show(pagesPanel, "table");
        controller.load("");
    }

    // Открыть страницу «Новое бронирование» или «Компоненты»
    private void openPage(String name, JButton button) {
        for (JButton b : navButtons) {
            AppStyle.setMenuButtonActive(b, false);
        }
        highlightMenu(button);
        pages.show(pagesPanel, name);
    }

    // Подсветка кнопок «Новое бронирование» / «Компоненты» (null — ни одна)
    private void highlightMenu(JButton active) {
        AppStyle.setMenuButtonActive(bookingButton, bookingButton == active);
        AppStyle.setMenuButtonActive(componentsButton, componentsButton == active);
    }

    // ================= СООБЩЕНИЯ =================

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Готово", JOptionPane.INFORMATION_MESSAGE);
    }
}
