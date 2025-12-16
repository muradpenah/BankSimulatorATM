package com.ltc.banksimulatoratm;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Optional;

public class AtmSimulatorFx extends Application {

    private BankSystem bankSystem = BankSystem.getInstance();
    private BankAccount currentAccount;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("ATM Simulator");
        loadAndSetStageIcon(primaryStage); // Set the application icon
        showLoginScreen(primaryStage);
    }

    private void loadAndSetStageIcon(Stage stage) {
        try {
            Image icon = new Image(getClass().getResourceAsStream("/icons/app_icon.png"));
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.err.println("Failed to load icon: " + e.getMessage());
        }
    }

    private void showLoginScreen(Stage primaryStage) {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));
        grid.setStyle("-fx-background-color: #f0f0f0;");

        Label cardNumberLabel = new Label("Card Number:");
        grid.add(cardNumberLabel, 0, 1);

        TextField cardNumberField = new TextField();
        grid.add(cardNumberField, 1, 1);

        Label pinLabel = new Label("PIN:");
        grid.add(pinLabel, 0, 2);

        PasswordField pinField = new PasswordField();
        grid.add(pinField, 1, 2);

        Button loginButton = new Button("Login");
        Button addCardButton = new Button("Add Card");
        HBox hbBtn = new HBox(10);
        hbBtn.setAlignment(Pos.BOTTOM_RIGHT);
        hbBtn.getChildren().addAll(addCardButton, loginButton);
        grid.add(hbBtn, 1, 4);

        loginButton.setOnAction(e -> {
            String cardNumber = cardNumberField.getText();
            String pin = pinField.getText();

            try {
                currentAccount = bankSystem.authenticate(cardNumber, pin);
                showMainScreen(primaryStage);
            } catch (InvalidCredentialsException ex) {
                showError(ex.getMessage());
            }
        });


        addCardButton.setOnAction(e -> showAddCardDialog());

        Scene scene = new Scene(grid, 400, 300);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showMainScreen(Stage primaryStage) {
        VBox vbox = new VBox(10);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(25, 25, 25, 25));
        vbox.setStyle("-fx-background-color: #e0e0e0;");

        Label welcomeLabel = new Label("Welcome, " + currentAccount.getName());
        vbox.getChildren().add(welcomeLabel);

        if (currentAccount.isBlocked()) {
            Label blockedLabel = new Label("This card is currently blocked.");
            blockedLabel.setStyle("-fx-text-fill: red;");
            Button unblockButton = new Button("Unblock Card");
            Button exitButton = new Button("Exit");

            unblockButton.setOnAction(e -> showUnblockCardDialog(primaryStage));
            exitButton.setOnAction(e -> showLoginScreen(primaryStage));

            vbox.getChildren().addAll(blockedLabel, unblockButton, exitButton);
        } else {
            Button checkBalanceButton = new Button("Check Balance");
            Button depositButton = new Button("Deposit");
            Button withdrawButton = new Button("Withdraw");
            Button transferButton = new Button("Transfer");
            Button blockCardButton = new Button("Block Card");
            Button removeCardButton = new Button("Remove Card");
            Button exitButton = new Button("Exit");

            checkBalanceButton.setOnAction(e -> showBalance());
            depositButton.setOnAction(e -> showDepositDialog());
            withdrawButton.setOnAction(e -> showWithdrawDialog());
            transferButton.setOnAction(e -> showTransferDialog());
            blockCardButton.setOnAction(e -> showBlockCardDialog(primaryStage));
            removeCardButton.setOnAction(e -> showRemoveCardDialog(primaryStage));
            exitButton.setOnAction(e -> showLoginScreen(primaryStage));

            vbox.getChildren().addAll(checkBalanceButton, depositButton, withdrawButton, transferButton, blockCardButton, removeCardButton, exitButton);
        }

        Scene scene = new Scene(vbox, 400, 500);
        primaryStage.setScene(scene);
    }

    private void showAddCardDialog() {
        Dialog<BankAccount> dialog = new Dialog<>();
        dialog.setTitle("Add New Card");
        dialog.setHeaderText("Enter new card details");

        ButtonType addButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        nameField.setPromptText("Name");
        TextField cardNumberField = new TextField();
        cardNumberField.setPromptText("Card Number (16 digits)");
        PasswordField pinField = new PasswordField();
        pinField.setPromptText("PIN (4 digits)");
        TextField balanceField = new TextField();
        balanceField.setPromptText("Initial Balance");
        ComboBox<Currency> currencyComboBox = new ComboBox<>();
        currencyComboBox.getItems().setAll(Currency.values());

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Card Number:"), 0, 1);
        grid.add(cardNumberField, 1, 1);
        grid.add(new Label("PIN:"), 0, 2);
        grid.add(pinField, 1, 2);
        grid.add(new Label("Balance:"), 0, 3);
        grid.add(balanceField, 1, 3);
        grid.add(new Label("Currency:"), 0, 4);
        grid.add(currencyComboBox, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                try {
                    String name = nameField.getText();
                    String cardNumber = cardNumberField.getText();
                    String pin = pinField.getText();
                    double balance = Double.parseDouble(balanceField.getText());
                    Currency currency = currencyComboBox.getValue();
                    if (name.isEmpty() || cardNumber.length() != 16 || pin.length() != 4 || currency == null) {
                        showError("Please fill all fields correctly.");
                        return null;
                    }
                    return new BankAccount(name, cardNumber, pin, balance, currency);
                } catch (NumberFormatException e) {
                    showError("Invalid balance format.");
                    return null;
                }
            }
            return null;
        });

        Optional<BankAccount> result = dialog.showAndWait();
        result.ifPresent(bankAccount -> {
            try {
                bankSystem.addBankAccount(bankAccount);
                showInfo("Card added successfully.");
            } catch (InvalidCredentialsException e) {
                showError(e.getMessage());
            }
        });
    }

    private void showRemoveCardDialog(Stage primaryStage) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Removal");
        alert.setHeaderText("Are you sure you want to remove this card?");
        alert.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                bankSystem.removeBankAccount(currentAccount.getCardNumber(), currentAccount.getPin());
                showInfo("Card removed successfully.");
                showLoginScreen(primaryStage);
            } catch (InvalidCredentialsException e) {
                showError(e.getMessage());
            }
        }
    }

    private void showBlockCardDialog(Stage primaryStage) {
        try {
            bankSystem.blockCard(currentAccount.getCardNumber(), currentAccount.getPin());
            showInfo("Card blocked successfully.");
            showMainScreen(primaryStage); // Refresh screen
        } catch (InvalidCredentialsException e) {
            showError(e.getMessage());
        }
    }

    private void showUnblockCardDialog(Stage primaryStage) {
        try {
            bankSystem.unblockCard(currentAccount.getCardNumber(), currentAccount.getPin());
            showInfo("Card unblocked successfully.");
            showMainScreen(primaryStage); // Refresh screen
        } catch (InvalidCredentialsException e) {
            showError(e.getMessage());
        }
    }


    private void showBalance() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Balance");
        alert.setHeaderText(null);
        alert.setContentText(String.format("Your balance is: %.2f %s", currentAccount.getBalance(), currentAccount.getCurrency().name()));
        alert.showAndWait();
    }

    private void showDepositDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Deposit");
        dialog.setHeaderText("Enter the amount to deposit");
        dialog.setContentText("Amount:");

        dialog.showAndWait().ifPresent(amountStr -> {
            try {
                double amount = Double.parseDouble(amountStr);
                bankSystem.deposit(currentAccount.getCardNumber(), currentAccount.getPin(), amount);
                showBalance();
            } catch (NumberFormatException e) {
                showError("Invalid amount");
            }
            catch (InvalidCredentialsException e) {
                showError(e.getMessage());
            }
        });
    }

    private void showWithdrawDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Withdraw");
        dialog.setHeaderText("Enter the amount to withdraw");
        dialog.setContentText("Amount:");

        dialog.showAndWait().ifPresent(amountStr -> {
            try {
                double amount = Double.parseDouble(amountStr);
                bankSystem.withdraw(currentAccount.getCardNumber(), currentAccount.getPin(), amount);
                showBalance();
            } catch (NumberFormatException e) {
                showError("Invalid amount");
            } catch (InvalidCredentialsException | InsufficientFundsException e) {
                showError(e.getMessage());
            }
        });
    }

    private void showTransferDialog() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Transfer");
        dialog.setHeaderText("Enter transfer details");

        ButtonType transferButtonType = new ButtonType("Transfer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(transferButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField receiverCardNumberField = new TextField();
        receiverCardNumberField.setPromptText("Receiver Card Number");
        TextField amountField = new TextField();
        amountField.setPromptText("Amount");

        grid.add(new Label("Receiver Card:"), 0, 0);
        grid.add(receiverCardNumberField, 1, 0);
        grid.add(new Label("Amount:"), 0, 1);
        grid.add(amountField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == transferButtonType) {
                return receiverCardNumberField.getText() + ":" + amountField.getText();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(result -> {
            try {
                String[] parts = result.split(":");
                String receiverCardNumber = parts[0];
                double amount = Double.parseDouble(parts[1]);
                bankSystem.transfer(currentAccount.getCardNumber(), currentAccount.getPin(), receiverCardNumber, amount);
                showBalance();
            } catch (NumberFormatException e) {
                showError("Invalid amount");
            } catch (InvalidCredentialsException | InsufficientFundsException e) {
                showError(e.getMessage());
            }
        });
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
