package com.mycompany.tailorpro;

import exception.InvalidOrderDataException;
import java.sql.SQLException;
import java.util.List;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import manager.OrderManager;
import model.*;
import persistence.OrderDatabaseStorage;

public class TailorProFX extends Application {

    public static class OrderSummaryRow {
        private final String orderId;
        private final String customerName;
        private final String tailorName;
        private final String status;
        private final String priority;
        private final String days;
        private final String totalPrice;
        private final Order orderRef;

        public OrderSummaryRow(Order order) throws InvalidOrderDataException {
            this.orderRef = order;
            this.orderId = order.getOrderId();
            this.customerName = order.getCustomer().getName();
            this.tailorName = order.getAssignedTailor() != null
                    ? order.getAssignedTailor().getName()
                    : "Unassigned";
            this.status = order.getStatus();
            this.priority = order.isUrgent() ? "URGENT (+25%)" : "NORMAL";
            this.days = order.getTotalEstimatedDays() + " days";
            this.totalPrice = String.valueOf(order.calculateTotalPrice());
        }

        public String getOrderId() { return orderId; }
        public String getCustomerName() { return customerName; }
        public String getTailorName() { return tailorName; }
        public String getStatus() { return status; }
        public String getPriority() { return priority; }
        public String getDays() { return days; }
        public String getTotalPrice() { return totalPrice; }
        public Order getOrderRef() { return orderRef; }
    }

    private final OrderDatabaseStorage dbStorage = new OrderDatabaseStorage();
    private final OrderManager orderManager = new OrderManager();

    private final TableView<OrderSummaryRow> table = new TableView<>();
    private final ObservableList<OrderSummaryRow> rows = FXCollections.observableArrayList();
    private final TextArea detailsArea = new TextArea();
    private final Label summaryLabel = new Label();

    @Override
    public void start(Stage stage) {
        loadOrdersFromDatabaseOrSample();
        setupTable();

        detailsArea.setEditable(false);
        detailsArea.setPrefRowCount(8);
        detailsArea.setPromptText("Select an order row to view garments and measurements...");

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                detailsArea.setText(formatOrderDetails(newVal.getOrderRef()));
            }
        });

        if (!rows.isEmpty()) {
            table.getSelectionModel().selectFirst();
        }

        VBox root = new VBox(10, summaryLabel, table, new Label("Selected Order Details:"), detailsArea);
        root.setPadding(new Insets(12));
        VBox.setVgrow(table, Priority.ALWAYS);

        Scene scene = new Scene(root, 820, 540);
        stage.setTitle("TailorPro - JavaFX Orders View");
        stage.setScene(scene);
        stage.show();
    }

    private void loadOrdersFromDatabaseOrSample() {
        try {
            List<Order> loadedOrders = dbStorage.loadOrders();
            if (loadedOrders != null && !loadedOrders.isEmpty()) {
                for (Order order : loadedOrders) {
                    orderManager.addOrder(order);
                }
                populateOrders(orderManager);
                updateSummaryLabel(orderManager);
                return;
            }
        } catch (SQLException | InvalidOrderDataException ex) {
            detailsArea.setText("Could not load from database, using sample data: " + ex.getMessage());
        }

        buildSampleManager();
        populateOrders(orderManager);
    }

    private void saveOrdersToDatabase() {
        try {
            dbStorage.saveOrders(orderManager.getAllOrders());
        } catch (SQLException ex) {
            showErrorAlert("Database Save Error", "Failed to save orders to database:\n" + ex.getMessage());
        }
    }

    public void addOrderAndSave(Order newOrder) {
        try {
            orderManager.addOrder(newOrder);
            dbStorage.saveOrders(orderManager.getAllOrders());
            populateOrders(orderManager);
            updateSummaryLabel(orderManager);
        } catch (SQLException | InvalidOrderDataException ex) {
            showErrorAlert("Error Adding Order", ex.getMessage());
        }
    }

    public void updateOrderStatusAndSave(String orderId, String newStatus) {
        try {
            orderManager.updateOrderStatus(orderId, newStatus);
            dbStorage.saveOrders(orderManager.getAllOrders());
            populateOrders(orderManager);
            updateSummaryLabel(orderManager);
        } catch (SQLException | InvalidOrderDataException ex) {
            showErrorAlert("Error Updating Status", ex.getMessage());
        }
    }

    private void updateSummaryLabel(OrderManager manager) {
        try {
            summaryLabel.setText("Total Orders: " + manager.getAllOrders().size()
                    + " | Urgent: " + manager.getUrgentOrders().size()
                    + " | Total Revenue: " + manager.calculateTotalRevenue());
        } catch (InvalidOrderDataException ex) {
            summaryLabel.setText("Summary error: " + ex.getMessage());
        }
    }

    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private OrderManager buildSampleManager() {
        try {
            Tailor raghad = new Tailor("Raghad", "01001122334", 1, "Dresses & Evening Wear", 0);
            Tailor sara = new Tailor("Sara", "01005566778", 2, "Suits & Alterations", 0);

            Measurements mNada = new Measurements(90, 72, 96, 60, 140);
            Measurements mDoha = new Measurements(86, 68, 94, 58, 135);
            Measurements mMariam = new Measurements(94, 76, 100, 62, 145);
            Measurements mSalma = new Measurements(88, 70, 95, 59, 138);

            Customer nada = new Customer(mNada, "Nada", "01112233445", 1);
            Customer doha = new Customer(mDoha, "Doha", "01223344556", 2);
            Customer mariam = new Customer(mMariam, "Mariam", "01098765432", 3);
            Customer salma = new Customer(mSalma, "Salma", "01554433221", 4);

            Order ord1 = new Order("ORD1", nada, mNada, false);
            ord1.addItem(new DressItem(true, "ITM-101", 400, true));
            ord1.assignTailor(raghad);

            Order ord2 = new Order("ORD2", doha, mDoha, true);
            ord2.addItem(new EveningDress(true, true, "ITM-102", 800, true));
            ord2.addItem(new DressItem(false, "ITM-103", 350, false));
            ord2.assignTailor(raghad);

            Order ord3 = new Order("ORD3", mariam, mMariam, false);
            ord3.addItem(new SuitItem(true, "ITM-104", 650, true));
            ord3.assignTailor(sara);

            Order ord4 = new Order("ORD4", salma, mSalma, true);
            ord4.addItem(new AlterationItem("shortening", "ITM-105", 50, false));
            ord4.addItem(new AlterationItem("waist fitting", "ITM-106", 70, false));
            ord4.addItem(new SuitItem(false, "ITM-107", 500, true));
            ord4.assignTailor(sara);

            orderManager.addOrder(ord1);
            orderManager.addOrder(ord2);
            orderManager.addOrder(ord3);
            orderManager.addOrder(ord4);

            orderManager.updateOrderStatus("ORD2", "Delivered");
            orderManager.updateOrderStatus("ORD3", "In Progress");

            updateSummaryLabel(orderManager);
        } catch (InvalidOrderDataException ex) {
            detailsArea.setText("Error initializing sample data: " + ex.getMessage());
        }
        return orderManager;
    }

    private void populateOrders(OrderManager manager) {
        rows.clear();
        try {
            List<Order> all = manager.getAllOrders();
            for (Order order : all) {
                rows.add(new OrderSummaryRow(order));
            }
        } catch (InvalidOrderDataException ex) {
            detailsArea.setText("Error loading rows: " + ex.getMessage());
        }
    }

    private void setupTable() {
        TableColumn<OrderSummaryRow, String> idCol = new TableColumn<>("Order ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOrderId()));

        TableColumn<OrderSummaryRow, String> custCol = new TableColumn<>("Customer");
        custCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCustomerName()));

        TableColumn<OrderSummaryRow, String> tailorCol = new TableColumn<>("Tailor");
        tailorCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTailorName()));

        TableColumn<OrderSummaryRow, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        TableColumn<OrderSummaryRow, String> prioCol = new TableColumn<>("Priority");
        prioCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPriority()));

        TableColumn<OrderSummaryRow, String> daysCol = new TableColumn<>("Duration");
        daysCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDays()));

        TableColumn<OrderSummaryRow, String> priceCol = new TableColumn<>("Total Price");
        priceCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTotalPrice()));

        table.getColumns().addAll(idCol, custCol, tailorCol, statusCol, prioCol, daysCol, priceCol);
        table.setItems(rows);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    private String formatOrderDetails(Order order) {
        StringBuilder sb = new StringBuilder();
        try {
            sb.append("Order: ").append(order.getOrderId())
              .append(" | Customer: ").append(order.getCustomer().getName())
              .append(" (").append(order.getCustomer().getPhoneNum()).append(")\n");
            sb.append("Tailor: ").append(order.getAssignedTailor() != null ? order.getAssignedTailor().getName() : "Unassigned")
              .append(" | Status: ").append(order.getStatus())
              .append(" | Duration: ").append(order.getTotalEstimatedDays()).append(" days\n");
            sb.append("Measurements: ").append(order.getMeasurements()).append("\n");
            sb.append("Items:\n");
            for (GarmentItem item : order.getItems()) {
                sb.append("  - [").append(item.getClass().getSimpleName()).append("] ")
                  .append(item.getItemInfo())
                  .append(" | Days: ").append(item.estimatedDays())
                  .append(" | Price: ").append(item.calculatePrice()).append("\n");
            }
            sb.append("Subtotal: ").append(order.calculateSubtotal())
              .append(" | Final Price: ").append(order.calculateTotalPrice());
        } catch (InvalidOrderDataException ex) {
            sb.append("Error formatting order: ").append(ex.getMessage());
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        launch(args);
    }
}