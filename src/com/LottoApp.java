package com;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.scene.text.Font;
import javafx.scene.text.TextFlow;
import javafx.scene.text.Text;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashSet;

/*
 * lab6 lotto class
 * this class generates a set of lotto numbers
 * it uses a collection (hashset) to keep numbers unique,
 * threading so the app stays responsive, and database to store results.
 */
public class LottoApp extends Application {

    private static final String url = "jdbc:mysql://localhost:3306/lab6_mariannamccue";
    private static final String username = "root";
    private static final String password = "School2025";

    static TextArea outputArea;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Quick Pick Lotto");

        // create spinners instead of text fields
        Spinner<Integer> spinnerMin = new Spinner<>(0, 100, 1);
        Spinner<Integer> spinnerMax = new Spinner<>(0, 100, 42);
        Spinner<Integer> spinnerQty = new Spinner<>(1, 10, 6);

        spinnerMin.setEditable(true);
        spinnerMax.setEditable(true);
        spinnerQty.setEditable(true);

        // label for displaying lotto numbers
        Label lblResult = new Label();
        lblResult.setFont(new Font("Arial", 16));

        // create button
        Button btnGenerate = new Button("Generate Lotto Numbers");

        // add action handler
        btnGenerate.setOnAction(e -> {
            int min = spinnerMin.getValue();
            int max = spinnerMax.getValue();
            int qty = spinnerQty.getValue();

            // validate input
            if (min > max || qty <= 0 || min < 0 || max > 100 || qty > (max - min +1)) {
                lblResult.setText("Invalid range or quantity!");
            } else {
                // run in a thread
                new Thread(() -> {
                    HashSet<Integer> lottoNumbers = generateUniqueNumbers(min, max, qty);
                    String result = lottoNumbers.toString().replaceAll("[\\[\\]]", "");

                    insertLottoNumbers(result);

                    String formattedResult = "Your lotto numbers are: " + result;
                    javafx.application.Platform.runLater(() -> lblResult.setText(formattedResult));
                }).start();
            }
        });

        // layout setup
        VBox vboxInputs = new VBox(10,
                new Label("Minimum number:"), spinnerMin,
                new Label("Maximum number:"), spinnerMax,
                new Label("Quantity of balls:"), spinnerQty,
                btnGenerate, lblResult
        );

        VBox vboxMain = new VBox(20, vboxInputs);
        vboxMain.setPadding(new Insets(20));


        Scene scene = new Scene(vboxMain, 400, 300);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static HashSet<Integer> generateUniqueNumbers(int min, int max, int qty) {
        SecureRandom rand = new SecureRandom();
        HashSet<Integer> numbers = new HashSet<>();
        while (numbers.size() < qty) {
            int num = rand.nextInt(max - min + 1) + min;
            numbers.add(num);
        }
        return numbers;
    }

    public static void insertLottoNumbers(String numbers) {
        String sql = "INSERT INTO lotto_numbers (numbers) VALUES (?)";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, numbers);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
