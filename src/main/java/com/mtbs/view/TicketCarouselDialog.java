package com.mtbs.view;

import com.mtbs.model.Ticket;
import com.mtbs.util.QRCodeUtil;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

public class TicketCarouselDialog extends Stage {
    private List<Ticket> tickets;
    private int currentIndex = 0;
    private Label ticketInfoLabel;
    private ImageView qrCodeView;
    private Label counterLabel;

    public TicketCarouselDialog(List<Ticket> tickets) {
        this.tickets = tickets;
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Generated Tickets");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-padding: 20;");

        // Center: Ticket Display
        VBox centerBox = new VBox(15);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.getStyleClass().add("ticket-card");

        ticketInfoLabel = new Label();
        ticketInfoLabel.setStyle("-fx-font-size: 14px;");

        qrCodeView = new ImageView();
        qrCodeView.setFitWidth(200);
        qrCodeView.setFitHeight(200);

        centerBox.getChildren().addAll(qrCodeView, ticketInfoLabel);
        root.setCenter(centerBox);

        // Bottom: Navigation
        HBox navBox = new HBox(10);
        navBox.setAlignment(Pos.CENTER);
        navBox.setStyle("-fx-padding: 10 0 0 0;");

        Button prevBtn = new Button("◀ Previous");
        Button nextBtn = new Button("Next ▶");
        Button closeBtn = new Button("Close");
        counterLabel = new Label();

        prevBtn.setOnAction(e -> showTicket(currentIndex - 1));
        nextBtn.setOnAction(e -> showTicket(currentIndex + 1));
        closeBtn.setOnAction(e -> close());

        navBox.getChildren().addAll(prevBtn, counterLabel, nextBtn, closeBtn);
        root.setBottom(navBox);

        Scene scene = new Scene(root, 400, 500);
        try {
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("Could not load style.css for TicketCarouselDialog: " + e.getMessage());
        }
        setScene(scene);

        if (!tickets.isEmpty()) {
            showTicket(0);
        }
    }

    private void showTicket(int index) {
        if (index < 0 || index >= tickets.size())
            return;
        currentIndex = index;

        Ticket ticket = tickets.get(index);
        StringBuilder info = new StringBuilder();
        info.append("Movie: ").append(ticket.getMovieTitle()).append("\n");
        info.append("Time: ").append(ticket.getShowtimeInfo()).append("\n");
        info.append("Seat: ").append(ticket.getSeatNumber()).append("\n");
        info.append("Price: $").append(String.format("%.2f", ticket.getPrice())).append("\n");
        info.append("ID: ").append(ticket.getTicketId());

        ticketInfoLabel.setText(info.toString());
        counterLabel.setText((currentIndex + 1) + " / " + tickets.size());

        try {
            qrCodeView.setImage(QRCodeUtil.generateQRCodeImage(ticket.getQrData(), 200, 200));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
