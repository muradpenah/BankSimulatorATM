package com.ltc.banksimulatoratm;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class BankSystem {
    private static BankSystem instance;
    private final Map<String, BankAccount> bankAccounts;
    private static final String DATA_FILE_PATH = "data/bankaccounts.csv";

    private BankSystem() {
        this.bankAccounts = new HashMap<>();
        loadBankAccountsFromCSV();
    }

    public static BankSystem getInstance() {
        if (instance == null) {
            synchronized (BankSystem.class) {
                    instance = new BankSystem();
            }
        }
        return instance;
    }

    private void loadBankAccountsFromCSV() {
        File dataFile = new File(DATA_FILE_PATH);
        if (!dataFile.exists()) {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 6) {
                    String name = data[0];
                    String cardNumber = data[1];
                    String pin = data[2];
                    double balance = Double.parseDouble(data[3]);
                    Currency currency = Currency.valueOf(data[4]);
                    boolean isBlocked = Boolean.parseBoolean(data[5]);

                    BankAccount account = new BankAccount(name, cardNumber, pin, balance, currency);
                    account.setBlocked(isBlocked);
                    bankAccounts.put(cardNumber, account);
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    private synchronized void saveBankAccountsToCSV() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE_PATH))) {
            for (BankAccount account : bankAccounts.values()) {
                String line = String.join(",",
                        account.getName(),
                        account.getCardNumber(),
                        account.getPin(),
                        String.valueOf(account.getBalance()),
                        account.getCurrency().name(),
                        String.valueOf(account.isBlocked())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public synchronized void addBankAccount(BankAccount bankAccount) {
        if (bankAccounts.containsKey(bankAccount.getCardNumber())) {
            System.out.println("Xəbərdarlıq: " + bankAccount.getCardNumber() + " nömrəli kart artıq mövcuddur.");
            return; // Do not add if already exists
        }
        bankAccounts.put(bankAccount.getCardNumber(), bankAccount);
        System.out.println("\n " + bankAccount.getName() + " adli kart elave edildi: " + bankAccount.getCardNumber());
        saveBankAccountsToCSV();
    }

    public Map<String, BankAccount> getBankAccounts() {
        return bankAccounts;
    }

    public synchronized void removeBankAccount(String cardNumber, String pin) throws InvalidCredentialsException {
        BankAccount account = authenticate(cardNumber, pin);
        if (account != null) {
            bankAccounts.remove(cardNumber);
            System.out.println("\n " + account.getName() + " adli kart bazadan silindi: " + account.getCardNumber());
            saveBankAccountsToCSV();
        }
    }

    public synchronized BankAccount authenticate(String cardNumber, String pinCode) throws InvalidCredentialsException {
        BankAccount account = bankAccounts.get(cardNumber);
        if (account == null) {
            throw new InvalidCredentialsException("Xəta: Kart tapılmadı.");
        }
        if (!account.getPin().equals(pinCode)) {
            throw new InvalidCredentialsException("Xəta: PIN kodu yanlışdır.");
        }
        return account;
    }

    public synchronized void unblockCard(String cardNumber, String pinCode) throws InvalidCredentialsException {
        BankAccount account = authenticate(cardNumber, pinCode);
        if (!account.isBlocked()) {
            System.out.println("Xəbərdarlıq: Kart bloklanmayıb.");
        }
        account.setBlocked(false);
        System.out.println("Uğur: Kart blokdan çıxarıldı.");
        saveBankAccountsToCSV();
    }

    public synchronized void withdraw(String cardNumber, String pinCode, double amount)
            throws InvalidCredentialsException, InsufficientFundsException {
        BankAccount account = authenticate(cardNumber, pinCode);
        if (account.isBlocked()) {
            throw new InvalidCredentialsException("Xəta: Kart bloklanıb! Bu əməliyyatı icra edə bilməyəcəksiniz.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Xəta: Çıxarılacaq məbləğ müsbət olmalıdır.");
        }
        if (account.withdraw(amount)) {
            System.out.printf("Uğur: %.2f %s çıxarıldı. Yeni balans: %.2f %s\n",
                    amount, account.getCurrency().name(), account.getBalance(), account.getCurrency().name());
            saveBankAccountsToCSV();
        } else {
            throw new InsufficientFundsException("Xəta: Balansda kifayət qədər vəsait yoxdur. Mövcud: " + account.getBalance() + " " + account.getCurrency().name());
        }
    }

    public synchronized void deposit(String cardNumber, String pinCode, double amount)
            throws InvalidCredentialsException {
        BankAccount account = authenticate(cardNumber, pinCode);
        if (account.isBlocked()) {
            throw new InvalidCredentialsException("Xəta: Kart bloklanıb! Bu əməliyyatı icra edə bilməyəcəksiniz.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Xəta: Daxil ediləcək məbləğ müsbət olmalıdır.");
        }
        account.deposit(amount);
        System.out.printf("Uğur: %.2f %s daxil edildi. Yeni balans: %.2f %s\n",
                amount, account.getCurrency().name(), account.getBalance(), account.getCurrency().name());
        saveBankAccountsToCSV();
    }

    public synchronized double checkBalance(String cardNumber, String pinCode)
            throws InvalidCredentialsException {
        BankAccount account = authenticate(cardNumber, pinCode);
        if (account.isBlocked()) {
            throw new InvalidCredentialsException("Xəta: Kart bloklanıb! Bu əməliyyatı icra edə bilməyəcəksiniz.");
        }
        System.out.printf("Balansınız: %.2f %s\n", account.getBalance(), account.getCurrency().name());
        return account.getBalance();
    }

    public synchronized double checkBalanceInCurrency(String cardNumber, String pinCode, Currency targetCurrency)
            throws InvalidCredentialsException {
        BankAccount account = authenticate(cardNumber, pinCode);
        if (account.isBlocked()) {
            throw new InvalidCredentialsException("Xəta: Kart bloklanıb! Bu əməliyyatı icra edə bilməyəcəksiniz.");
        }
        // Məzənnə hesabatı
        double aznAmount = account.getBalance() * account.getCurrency().getAznConversionRate();
        double targetAmount = aznAmount / targetCurrency.getAznConversionRate();

        System.out.printf("Balansınız (%s): %.2f %s (%s valyutasında)\n",
                account.getCurrency().name(),
                targetAmount,
                targetCurrency.name(),
                targetCurrency.getCurrencyName());
        return targetAmount;
    }

    public synchronized void transfer(String senderCardNumber, String senderPinCode,
                                      String receiverCardNumber, double amount)
            throws InvalidCredentialsException, InsufficientFundsException {

        if (amount <= 0) {
            throw new IllegalArgumentException("Xəta: Köçürüləcək məbləğ müsbət olmalıdır.");
        }
        BankAccount senderAccount = authenticate(senderCardNumber, senderPinCode);
        if (senderAccount.isBlocked()) {
            throw new InvalidCredentialsException("Xəta: Kart bloklanıb! Bu əməliyyatı icra edə bilməyəcəksiniz.");
        }
        if (bankAccounts.get(receiverCardNumber).isBlocked()) {
            throw new InvalidCredentialsException("Xəta:  Alıcı kart bloklanıb! Bu əməliyyatı icra edə bilməyəcəksiniz.");
        }
        BankAccount receiverAccount = bankAccounts.get(receiverCardNumber);
        if (receiverAccount == null) {
            throw new InvalidCredentialsException("Xəta: Alanın kartı tapılmadı.");
        }
        if (senderCardNumber.equals(receiverCardNumber)) {
            throw new IllegalArgumentException("Xəta: Öz hesabınıza köçürmə edə bilməzsiniz.");
        }
        if (senderAccount.getBalance() < amount) {
            throw new InsufficientFundsException("Xəta: Köçürmə üçün kifayət qədər vəsait yoxdur. Mövcud: "
                    + senderAccount.getBalance() + " " + senderAccount.getCurrency().name());
        }
        senderAccount.withdraw(amount);
        double amountToDeposit;
        if (senderAccount.getCurrency() == receiverAccount.getCurrency()) {
            amountToDeposit = amount;
        } else {
            double amountInAzn = amount * senderAccount.getCurrency().getAznConversionRate();
            amountToDeposit = amountInAzn / receiverAccount.getCurrency().getAznConversionRate();
        }
        receiverAccount.deposit(amountToDeposit);
        System.out.println("\n*** KÖÇÜRMƏ UĞURLU OLDU ***\n");
        System.out.printf("  -> Köçürülən məbləğ: %.2f %s\n", amount, senderAccount.getCurrency().name());
        System.out.printf("  -> Alanın aldığı məbləğ: %.2f %s\n", amountToDeposit, receiverAccount.getCurrency().name());
        System.out.printf("  -> Göndərən (Yeni Balans): %.2f %s\n", senderAccount.getBalance(), senderAccount.getCurrency().name());
        System.out.printf("  -> Alan (Yeni Balans): %.2f %s\n", receiverAccount.getBalance(), receiverAccount.getCurrency().name());
        System.out.println("***************************");
        saveBankAccountsToCSV();
    }

    public synchronized void blockCard(String cardNumber, String pinCode) throws InvalidCredentialsException {
        BankAccount account = authenticate(cardNumber, pinCode);
        if (account.isBlocked()) {
            System.out.println("Xəbərdarlıq: Kart əvvəlcədən blok olunub. ");
        }
        account.setBlocked(true);
        saveBankAccountsToCSV();
    }
}


