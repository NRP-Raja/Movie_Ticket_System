package com.mtbs.view;

import com.mtbs.controller.MainController;
import com.mtbs.exception.MTBSException;
import com.mtbs.model.Booking;
import com.mtbs.model.Movie;
import com.mtbs.model.Role;
import com.mtbs.model.Showtime;
import com.mtbs.model.Snack;
import com.mtbs.model.User;
import com.mtbs.service.AuthenticationService;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.Node;

public class MainApp extends Application {
    private MainController controller;
    private BorderPane root;
    private User currentUser;
    private AuthenticationService authService;

    // UI Components for refresh
    private TableView<Movie> movieTable;
    private TableView<Showtime> showtimeTable;
    private TableView<Snack> snackTable;
    private ComboBox<Movie> bookingMovieCombo;
    private ComboBox<Showtime> bookingShowtimeCombo;
    private Label totalRevenueLabel;
    private Label totalBookingsLabel;
    private Label totalTicketsLabel;
    private Map<Snack, Integer> selectedSnacksForBooking = new HashMap<>();
    private Label snacksSummaryLabel;

    @Override
    public void start(Stage primaryStage) {
        try {
            // Show login dialog first
            authService = AuthenticationService.getInstance();
            LoginDialog loginDialog = new LoginDialog();
            currentUser = loginDialog.showLoginDialog();

            if (currentUser == null) {
                System.exit(0);
                return;
            }

            controller = new MainController();
            root = new BorderPane();

            // Top bar with user info and logout
            HBox topBar = new HBox(15);
            topBar.setPadding(new Insets(10));
            topBar.setAlignment(Pos.CENTER_LEFT);
            topBar.getStyleClass().add("top-bar");

            Label userLabel = new Label("👤 Logged in as: " + currentUser.getFullName());
            userLabel.getStyleClass().add("user-info-label");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button logoutBtn = new Button("🚪 Logout");
            logoutBtn.getStyleClass().add("logout-button");
            logoutBtn.setOnAction(e -> {
                authService.logout();
                primaryStage.close();
                try {
                    start(new Stage());
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            topBar.getChildren().addAll(userLabel, spacer, logoutBtn);
            root.setTop(topBar);

            TabPane tabPane = new TabPane();
            tabPane.getTabs().addAll(
                    createMoviesTab(),
                    createShowtimesTab(),
                    createSnacksTab(),
                    createBookingTab(),
                    createReportsTab());
            tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

            root.setCenter(tabPane);

            Scene scene = new Scene(root, 900, 650);
            try {
                scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
            } catch (Exception e) {
                System.err.println("Could not load style.css: " + e.getMessage());
            }
            
            primaryStage.setTitle("Movie Ticket Booking System - " + currentUser.getFullName());
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (MTBSException e) {
            showAlert(Alert.AlertType.ERROR, "Initialization Error", e.getMessage());
            System.exit(1);
        }
    }

    private Tab createMoviesTab() {
        // Search
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = new TextField();
        searchField.setPromptText("Search movies...");
        Button searchBtn = new Button("Search");
        searchBox.getChildren().addAll(new Label("Search:"), searchField, searchBtn);

        searchBtn.setOnAction(e -> refreshMovies(searchField.getText()));
        searchField.setOnAction(e -> refreshMovies(searchField.getText()));

        // Table
        movieTable = new TableView<>();
        TableColumn<Movie, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTitle()));

        TableColumn<Movie, String> genreCol = new TableColumn<>("Genre");
        genreCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGenre()));

        TableColumn<Movie, String> durationCol = new TableColumn<>("Duration (min)");
        durationCol
                .setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getDuration())));

        TableColumn<Movie, String> ratingCol = new TableColumn<>("Rating");
        ratingCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRating()));

        TableColumn<Movie, String> priceCol = new TableColumn<>("Price ($)");
        priceCol.setCellValueFactory(
                data -> new SimpleStringProperty(String.format("%.2f", data.getValue().getPrice())));

        movieTable.getColumns().addAll(titleCol, genreCol, durationCol, ratingCol, priceCol);

        // Form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        TextField titleInput = new TextField();
        TextField genreInput = new TextField();
        TextField durationInput = new TextField();
        TextField ratingInput = new TextField();
        TextField priceInput = new TextField();

        form.addRow(0, new Label("Title:"), titleInput, new Label("Genre:"), genreInput);
        form.addRow(1, new Label("Duration:"), durationInput, new Label("Rating:"), ratingInput);
        form.addRow(2, new Label("Price:"), priceInput);

        Button addBtn = new Button("➕ Add Movie");
        addBtn.setOnAction(e -> {
            try {
                controller.addMovie(titleInput.getText(), genreInput.getText(), durationInput.getText(),
                        ratingInput.getText(), priceInput.getText());
                refreshMovies();
                clearFields(titleInput, genreInput, durationInput, ratingInput, priceInput);
                showAlert(Alert.AlertType.INFORMATION, "Success", "Movie added successfully!");
            } catch (MTBSException ex) {
                showAlert(Alert.AlertType.ERROR, "Error", ex.getMessage());
            }
        });

        Runnable onAdminSetup = () -> {
            movieTable.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && movieTable.getSelectionModel().getSelectedItem() != null) {
                    showEditDeleteDialog(movieTable.getSelectionModel().getSelectedItem());
                }
            });
            setupFormNavigation(titleInput, genreInput, durationInput, ratingInput, priceInput, addBtn);
        };

        refreshMovies();
        return buildManagementTab("🎬 Movies", searchBox, movieTable, form, addBtn, "Movie", onAdminSetup);
    }

    private void applyTheme(Dialog<?> dialog) {
        try {
            dialog.getDialogPane().getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("Could not load style.css for dialog: " + e.getMessage());
        }
    }

    private void showEditDeleteDialog(Movie movie) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        applyTheme(alert);
        alert.setTitle("Manage Movie");
        alert.setHeaderText("Manage: " + movie.getTitle());
        alert.setContentText("Choose an action:");

        ButtonType editBtn = new ButtonType("✏️ Edit");
        ButtonType deleteBtn = new ButtonType("🗑️ Delete");
        ButtonType cancelBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(editBtn, deleteBtn, cancelBtn);

        alert.showAndWait().ifPresent(type -> {
            if (type == editBtn) {
                showEditMovieDialog(movie);
            } else if (type == deleteBtn) {
                confirmDeleteMovie(movie);
            }
        });
    }

    private void showEditMovieDialog(Movie movie) {
        Dialog<Movie> dialog = new Dialog<>();
        applyTheme(dialog);
        dialog.setTitle("Edit Movie");
        dialog.setHeaderText("Edit details for " + movie.getTitle());

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField title = new TextField(movie.getTitle());
        TextField genre = new TextField(movie.getGenre());
        TextField duration = new TextField(String.valueOf(movie.getDuration()));
        TextField rating = new TextField(movie.getRating());
        TextField price = new TextField(String.valueOf(movie.getPrice()));

        grid.add(new Label("Title:"), 0, 0);
        grid.add(title, 1, 0);
        grid.add(new Label("Genre:"), 0, 1);
        grid.add(genre, 1, 1);
        grid.add(new Label("Duration:"), 0, 2);
        grid.add(duration, 1, 2);
        grid.add(new Label("Rating:"), 0, 3);
        grid.add(rating, 1, 3);
        grid.add(new Label("Price:"), 0, 4);
        grid.add(price, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    movie.setTitle(title.getText());
                    movie.setGenre(genre.getText());
                    movie.setDuration(Integer.parseInt(duration.getText()));
                    movie.setRating(rating.getText());
                    movie.setPrice(Double.parseDouble(price.getText()));
                    return movie;
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Please check your inputs.");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(updatedMovie -> {
            try {
                controller.updateMovie(updatedMovie);
                refreshMovies();
                refreshShowtimes();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Movie updated successfully!");
            } catch (MTBSException e) {
                showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
            }
        });
    }

    private void confirmDeleteMovie(Movie movie) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        applyTheme(alert);
        alert.setTitle("Delete Movie");
        alert.setHeaderText("Delete " + movie.getTitle() + "?");
        alert.setContentText("Are you sure? This will also delete all associated showtimes!");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    controller.deleteMovie(movie.getId());
                    refreshMovies();
                    refreshShowtimes();
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Movie deleted successfully!");
                } catch (MTBSException e) {
                    showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
                }
            }
        });
    }

    private Tab createShowtimesTab() {
        showtimeTable = new TableView<>();
        TableColumn<Showtime, String> movieCol = new TableColumn<>("Movie");
        movieCol.setCellValueFactory(data -> {
            try {
                Movie m = controller.getAllMovies().stream()
                        .filter(mov -> mov.getId().equals(data.getValue().getMovieId())).findFirst().orElse(null);
                return new SimpleStringProperty(m != null ? m.getTitle() : "Unknown");
            } catch (MTBSException e) {
                return new SimpleStringProperty("Error");
            }
        });

        TableColumn<Showtime, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate().toString()));

        TableColumn<Showtime, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTime()));

        TableColumn<Showtime, String> seatsCol = new TableColumn<>("Available Seats");
        seatsCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getAvailableSeats() + "/" + data.getValue().getTotalSeats()));

        showtimeTable.getColumns().addAll(movieCol, dateCol, timeCol, seatsCol);

        // Form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        ComboBox<Movie> movieCombo = new ComboBox<>();
        DatePicker datePicker = new DatePicker();
        ComboBox<String> timeCombo = new ComboBox<>(FXCollections.observableArrayList(
                "09:30", "12:30", "15:30", "18:30", "21:30"));
        TextField seatsInput = new TextField("100");

        form.addRow(0, new Label("Movie:"), movieCombo);
        form.addRow(1, new Label("Date:"), datePicker);
        form.addRow(2, new Label("Time:"), timeCombo);
        form.addRow(3, new Label("Total Seats:"), seatsInput);

        Button addBtn = new Button("➕ Add Showtime");
        addBtn.setOnAction(e -> {
            try {
                controller.addShowtime(movieCombo.getValue(), datePicker.getValue(), timeCombo.getValue(),
                        seatsInput.getText());
                refreshShowtimes();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Showtime added successfully!");
            } catch (MTBSException ex) {
                showAlert(Alert.AlertType.ERROR, "Error", ex.getMessage());
            }
        });

        Runnable onAdminSetup = () -> {
            setupFormNavigation(movieCombo, datePicker, timeCombo, seatsInput, addBtn);
        };

        Tab tab = buildManagementTab("🎪 Showtimes", null, showtimeTable, form, addBtn, "Showtime", onAdminSetup);

        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) {
                try {
                    movieCombo.setItems(FXCollections.observableArrayList(controller.getAllMovies()));
                    refreshShowtimes();
                } catch (MTBSException ex) {
                    ex.printStackTrace();
                }
            }
        });

        return tab;
    }

    private Tab createBookingTab() {
        Tab tab = new Tab("🎫 Book Ticket");
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.TOP_CENTER);

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(15);
        form.setAlignment(Pos.CENTER);

        bookingMovieCombo = new ComboBox<>();
        bookingShowtimeCombo = new ComboBox<>();
        TextField customerNameInput = new TextField();
        TextField seatsInput = new TextField("1");
        ComboBox<String> paymentCombo = new ComboBox<>(FXCollections.observableArrayList("Cash", "Credit Card"));
        TextField cardInput = new TextField();
        cardInput.setPromptText("Card Number");
        cardInput.setDisable(true);
        
        Button addSnacksBtn = new Button("🍿 Add Snacks");
        snacksSummaryLabel = new Label("No snacks selected");
        snacksSummaryLabel.setStyle("-fx-text-fill: gray; -fx-font-style: italic;");

        addSnacksBtn.setOnAction(e -> showSnackSelectionDialog());

        paymentCombo.setOnAction(e -> cardInput.setDisable(!"Credit Card".equals(paymentCombo.getValue())));

        bookingMovieCombo.setOnAction(e -> {
            Movie selected = bookingMovieCombo.getValue();
            if (selected != null) {
                try {
                    bookingShowtimeCombo.setItems(
                            FXCollections.observableArrayList(controller.getShowtimesForMovie(selected.getId())));
                } catch (MTBSException ex) {
                    ex.printStackTrace();
                }
            }
        });

        form.addRow(0, new Label("Select Movie:"), bookingMovieCombo);
        form.addRow(1, new Label("Select Showtime:"), bookingShowtimeCombo);
        form.addRow(2, new Label("Customer Name:"), customerNameInput);
        form.addRow(3, new Label("Number of Seats:"), seatsInput);
        form.addRow(4, new Label("Snacks:"), new HBox(10, addSnacksBtn, snacksSummaryLabel));
        form.addRow(5, new Label("Payment Method:"), paymentCombo);
        form.addRow(6, new Label("Card Number:"), cardInput);

        Button bookBtn = new Button("🎟️ Book Now");
        bookBtn.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        bookBtn.setOnAction(e -> {
            try {
                Booking booking = controller.createBooking(
                        bookingShowtimeCombo.getValue(),
                        customerNameInput.getText(),
                        seatsInput.getText(),
                        paymentCombo.getValue(),
                        cardInput.getText(),
                        selectedSnacksForBooking);

                new TicketCarouselDialog(booking.getTickets()).showAndWait();
                refreshShowtimes(); // Update seats
                refreshReports();
                refreshSnacks(); // Update snack stock

                // Clear form
                customerNameInput.clear();
                seatsInput.setText("1");
                cardInput.clear();
                selectedSnacksForBooking.clear();
                snacksSummaryLabel.setText("No snacks selected");

            } catch (MTBSException ex) {
                showAlert(Alert.AlertType.ERROR, "Booking Failed", ex.getMessage());
            }
        });

        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) {
                try {
                    bookingMovieCombo.setItems(FXCollections.observableArrayList(controller.getAllMovies()));
                } catch (MTBSException ex) {
                    ex.printStackTrace();
                }
            }
        });

        setupFormNavigation(bookingMovieCombo, bookingShowtimeCombo, customerNameInput, seatsInput, paymentCombo,
                cardInput, bookBtn);
        content.getChildren().addAll(new Label("New Booking"), form, bookBtn);
        tab.setContent(content);
        return tab;
    }

    private void showSnackSelectionDialog() {
        Dialog<Map<Snack, Integer>> dialog = new Dialog<>();
        applyTheme(dialog);
        dialog.setTitle("Select Snacks");
        dialog.setHeaderText("Add snacks to your order");

        ButtonType doneButtonType = new ButtonType("Done", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(doneButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        try {
            java.util.List<Snack> snacks = controller.getAllSnacks();
            Map<Snack, Spinner<Integer>> spinners = new HashMap<>();

            int row = 0;
            for (Snack snack : snacks) {
                Label nameLabel = new Label(snack.getName() + " ($" + String.format("%.2f", snack.getPrice()) + ")");
                Label stockLabel = new Label("Stock: " + snack.getStockQuantity());
                Spinner<Integer> spinner = new Spinner<>(0, snack.getStockQuantity(), selectedSnacksForBooking.getOrDefault(snack, 0));
                
                spinners.put(snack, spinner);
                
                grid.add(nameLabel, 0, row);
                grid.add(spinner, 1, row);
                grid.add(stockLabel, 2, row);
                row++;
            }

            dialog.getDialogPane().setContent(new ScrollPane(grid));

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == doneButtonType) {
                    Map<Snack, Integer> result = new HashMap<>();
                    for (Map.Entry<Snack, Spinner<Integer>> entry : spinners.entrySet()) {
                        if (entry.getValue().getValue() > 0) {
                            result.put(entry.getKey(), entry.getValue().getValue());
                        }
                    }
                    return result;
                }
                return null;
            });

            dialog.showAndWait().ifPresent(result -> {
                selectedSnacksForBooking = result;
                updateSnacksSummary();
            });

        } catch (MTBSException e) {
            e.printStackTrace();
        }
    }

    private void updateSnacksSummary() {
        if (selectedSnacksForBooking.isEmpty()) {
            snacksSummaryLabel.setText("No snacks selected");
        } else {
            int count = selectedSnacksForBooking.values().stream().mapToInt(Integer::intValue).sum();
            double total = 0;
            for (Map.Entry<Snack, Integer> entry : selectedSnacksForBooking.entrySet()) {
                total += entry.getKey().getPrice() * entry.getValue();
            }
            snacksSummaryLabel.setText(count + " items ($" + String.format("%.2f", total) + ")");
        }
    }

    private Tab createReportsTab() {
        Tab tab = new Tab("📊 Reports");
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.CENTER);

        totalRevenueLabel = new Label("Total Revenue: $0.00");
        totalRevenueLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        totalBookingsLabel = new Label("Total Bookings: 0");
        totalBookingsLabel.setStyle("-fx-font-size: 18px;");

        totalTicketsLabel = new Label("Total Tickets Sold: 0");
        totalTicketsLabel.setStyle("-fx-font-size: 18px;");

        Button refreshBtn = new Button("🔄 Refresh Reports");
        refreshBtn.setOnAction(e -> refreshReports());

        content.getChildren().addAll(totalRevenueLabel, totalBookingsLabel, totalTicketsLabel, refreshBtn);

        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected())
                refreshReports();
        });

        tab.setContent(content);
        return tab;
    }

    private Tab createSnacksTab() {
        snackTable = new TableView<>();
        TableColumn<Snack, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<Snack, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));

        TableColumn<Snack, String> priceCol = new TableColumn<>("Price ($)");
        priceCol.setCellValueFactory(
                data -> new SimpleStringProperty(String.format("%.2f", data.getValue().getPrice())));

        TableColumn<Snack, String> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getStockQuantity())));

        snackTable.getColumns().addAll(nameCol, typeCol, priceCol, stockCol);

        // Form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        TextField nameInput = new TextField();
        ComboBox<String> typeCombo = new ComboBox<>(FXCollections.observableArrayList("Food", "Drink"));
        TextField priceInput = new TextField();
        TextField stockInput = new TextField();

        form.addRow(0, new Label("Name:"), nameInput, new Label("Type:"), typeCombo);
        form.addRow(1, new Label("Price:"), priceInput, new Label("Stock:"), stockInput);

        Button addBtn = new Button("➕ Add Snack");
        addBtn.setOnAction(e -> {
            try {
                controller.addSnack(nameInput.getText(), priceInput.getText(), stockInput.getText(), typeCombo.getValue());
                refreshSnacks();
                clearFields(nameInput, priceInput, stockInput);
                showAlert(Alert.AlertType.INFORMATION, "Success", "Snack added successfully!");
            } catch (MTBSException ex) {
                showAlert(Alert.AlertType.ERROR, "Error", ex.getMessage());
            }
        });

        Runnable onAdminSetup = () -> {
            snackTable.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && snackTable.getSelectionModel().getSelectedItem() != null) {
                    confirmDeleteSnack(snackTable.getSelectionModel().getSelectedItem());
                }
            });
            setupFormNavigation(nameInput, typeCombo, priceInput, stockInput, addBtn);
        };

        Tab tab = buildManagementTab("🍿 Snacks", null, snackTable, form, addBtn, "Snack", onAdminSetup);

        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) {
                refreshSnacks();
            }
        });

        return tab;
    }

    private void confirmDeleteSnack(Snack snack) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        applyTheme(alert);
        alert.setTitle("Delete Snack");
        alert.setHeaderText("Delete " + snack.getName() + "?");
        alert.setContentText("Are you sure?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    controller.deleteSnack(snack.getId());
                    refreshSnacks();
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Snack deleted successfully!");
                } catch (MTBSException e) {
                    showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
                }
            }
        });
    }

    private void refreshMovies() {
        refreshMovies(null);
    }

    private void refreshMovies(String query) {
        try {
            movieTable.setItems(FXCollections.observableArrayList(controller.searchMovies(query)));
        } catch (MTBSException e) {
            e.printStackTrace();
        }
    }

    private void refreshShowtimes() {
        try {
            showtimeTable.setItems(FXCollections.observableArrayList(controller.getAllShowtimes()));
        } catch (MTBSException e) {
            e.printStackTrace();
        }
    }

    private void refreshReports() {
        try {
            totalRevenueLabel.setText(String.format("Total Revenue: $%.2f", controller.getTotalRevenue()));
            totalBookingsLabel.setText("Total Bookings: " + controller.getTotalBookingsCount());
            totalTicketsLabel.setText("Total Tickets Sold: " + controller.getTotalTicketsSold());
        } catch (MTBSException e) {
            e.printStackTrace();
        }
    }

    private void refreshSnacks() {
        try {
            snackTable.setItems(FXCollections.observableArrayList(controller.getAllSnacks()));
        } catch (MTBSException e) {
            e.printStackTrace();
        }
    }

    private void clearFields(TextInputControl... controls) {
        for (TextInputControl c : controls)
            c.clear();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        applyTheme(alert);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void setupFormNavigation(Control... controls) {
        for (int i = 0; i < controls.length; i++) {
            Control current = controls[i];
            final int currentIndex = i;

            current.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                    if (!(current instanceof Button)) {
                        for (int j = currentIndex + 1; j < controls.length; j++) {
                            if (!controls[j].isDisabled()) {
                                controls[j].requestFocus();
                                event.consume();
                                break;
                            }
                        }
                    }
                } else if (event.getCode() == javafx.scene.input.KeyCode.DOWN) {
                    if (current instanceof TextField) {
                        for (int j = currentIndex + 1; j < controls.length; j++) {
                            if (!controls[j].isDisabled()) {
                                controls[j].requestFocus();
                                event.consume();
                                break;
                            }
                        }
                    }
                } else if (event.getCode() == javafx.scene.input.KeyCode.UP) {
                    if (current instanceof TextField) {
                        for (int j = currentIndex - 1; j >= 0; j--) {
                            if (!controls[j].isDisabled()) {
                                controls[j].requestFocus();
                                event.consume();
                                break;
                            }
                        }
                    }
                }
            });
        }
    }

    private <T> Tab buildManagementTab(String title, Node topContent, TableView<T> table, Node form, Button addButton,
            String entityName, Runnable onAdminSetup) {
        Tab tab = new Tab(title);
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        if (topContent != null) {
            content.getChildren().add(topContent);
        }

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);
        content.getChildren().add(table);

        content.getChildren().add(new Separator());

        if (currentUser.getRole() == Role.ADMIN) {
            if (onAdminSetup != null) {
                onAdminSetup.run();
            }
            if (form != null && addButton != null) {
                Label addLabel = new Label("Add New " + entityName);
                addLabel.setStyle("-fx-font-weight: bold;");
                content.getChildren().addAll(addLabel, form, addButton);
            }
        } else {
            Label readOnlyLabel = new Label("📋 View Only - Contact Admin to manage " + entityName.toLowerCase() + "s");
            readOnlyLabel.setStyle("-fx-text-fill: gray; -fx-font-style: italic;");
            content.getChildren().add(readOnlyLabel);
        }

        tab.setContent(content);
        return tab;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
