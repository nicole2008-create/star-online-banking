import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class StarOnlineBanking {
    private static final int MAX_PIN_ATTEMPTS = 3;
    private static final double TRANSFER_LIMIT = 5000.00;

    private static class Account {
        final String accountNumber;
        final String ownerName;
        String pin;
        double balance;
        final List<String> transactions = new ArrayList<>();

        Account(String accountNumber, String ownerName, String pin, double initialBalance) {
            this.accountNumber = accountNumber;
            this.ownerName = ownerName;
            this.pin = pin;
            this.balance = initialBalance;
            this.transactions.add(String.format("Opening balance: $%.2f", initialBalance));
        }
    }

    private static final Map<String, Account> ACCOUNTS = new LinkedHashMap<>();

    static {
        ACCOUNTS.put("1001", new Account("1001", "Adaeze Okafor", "1111", 2500.00));
        ACCOUNTS.put("1002", new Account("1002", "Tunde Adeyemi", "2222", 1800.00));
        ACCOUNTS.put("1003", new Account("1003", "Chidi Nwosu", "3333", 4200.00));
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        printBanner("STAR ONLINE BANKING");

        Account current = signIn(scanner);
        if (current == null) {
            scanner.close();
            return;
        }

        boolean running = true;
        while (running) {
            printMenu(current);
            System.out.print("Select an option (1-6): ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.printf("%n* Account #%s (%s) Balance: $%.2f *%n",
                            current.accountNumber, current.ownerName, current.balance);
                    break;

                case "2":
                    System.out.print("Enter deposit amount ($): ");
                    Double deposit = readPositiveAmount(scanner);
                    if (deposit != null) {
                        current.balance += deposit;
                        current.transactions.add(String.format(
                                "Deposit +$%.2f | Balance: $%.2f", deposit, current.balance));
                        System.out.printf("* Deposit successful! New balance: $%.2f *%n", current.balance);
                    }
                    break;

                case "3":
                    System.out.print("Enter withdrawal amount ($): ");
                    Double withdraw = readPositiveAmount(scanner);
                    if (withdraw != null) {
                        if (withdraw > current.balance) {
                            System.out.printf("* Insufficient balance ($%.2f available). *%n", current.balance);
                        } else {
                            current.balance -= withdraw;
                            current.transactions.add(String.format(
                                    "Withdrawal -$%.2f | Balance: $%.2f", withdraw, current.balance));
                            System.out.printf("* Withdrawal successful! Remaining balance: $%.2f *%n",
                                    current.balance);
                        }
                    }
                    break;

                case "4":
                    System.out.print("Enter recipient account number (e.g., 1002): ");
                    String targetAccNo = scanner.nextLine().trim();
                    Account recipient = ACCOUNTS.get(targetAccNo);

                    if (recipient == null) {
                        System.out.println("* Recipient account not found. *");
                        break;
                    }
                    if (recipient.accountNumber.equals(current.accountNumber)) {
                        System.out.println("* Cannot transfer to your own active account. *");
                        break;
                    }

                    System.out.print("Enter transfer amount ($): ");
                    Double transferAmt = readPositiveAmount(scanner);
                    if (transferAmt != null) {
                        if (transferAmt > TRANSFER_LIMIT) {
                            System.out.printf("* Exceeds single transfer limit of $%.2f. *%n", TRANSFER_LIMIT);
                        } else if (transferAmt > current.balance) {
                            System.out.printf("* Insufficient balance ($%.2f available). *%n", current.balance);
                        } else {
                            current.balance -= transferAmt;
                            recipient.balance += transferAmt;

                            current.transactions.add(String.format(
                                    "Transfer -$%.2f to #%s (%s) | Balance: $%.2f",
                                    transferAmt, recipient.accountNumber, recipient.ownerName, current.balance));
                            recipient.transactions.add(String.format(
                                    "Transfer +$%.2f from #%s (%s) | Balance: $%.2f",
                                    transferAmt, current.accountNumber, current.ownerName, recipient.balance));

                            System.out.printf("* Sent $%.2f to %s (#%s). New balance: $%.2f *%n",
                                    transferAmt, recipient.ownerName, recipient.accountNumber, current.balance);
                        }
                    }
                    break;

                case "5":
                    System.out.println("\n**************************************************");
                    System.out.println("*            TRANSACTION STATEMENT (*)           *");
                    System.out.println("**************************************************");
                    for (int i = 0; i < current.transactions.size(); i++) {
                        System.out.println("  * " + (i + 1) + ". " + current.transactions.get(i));
                    }
                    System.out.println("**************************************************");
                    break;

                case "6":
                    running = false;
                    System.out.println("\n* Signed out safely. Thank you for banking with Star Online! *");
                    break;

                default:
                    System.out.println("* Invalid option. Enter a number from 1 to 6. *");
                    break;
            }
        }

        scanner.close();
    }

    private static Account signIn(Scanner scanner) {
        System.out.println("\nDemo Accounts -> #1001 (PIN 1111), #1002 (PIN 2222), #1003 (PIN 3333)");
        System.out.print("Enter Account Number: ");
        String accNo = scanner.nextLine().trim();
        Account account = ACCOUNTS.get(accNo);

        if (account == null) {
            System.out.println("* Account number not recognized. *");
            return null;
        }

        for (int attempt = 1; attempt <= MAX_PIN_ATTEMPTS; attempt++) {
            System.out.print("Enter PIN (Attempt " + attempt + "/" + MAX_PIN_ATTEMPTS + "): ");
            String pin = scanner.nextLine().trim();
            System.out.println("PIN entered: " + "*".repeat(pin.length()));

            if (pin.equals(account.pin)) {
                System.out.printf("%n* Welcome back, %s (#%s)! *%n", account.ownerName, account.accountNumber);
                return account;
            }
            System.out.println("* Incorrect PIN. *");
        }

        System.out.println("\n* Session blocked after " + MAX_PIN_ATTEMPTS + " failed PIN attempts. *");
        return null;
    }

    private static Double readPositiveAmount(Scanner scanner) {
        String raw = scanner.nextLine().trim();
        try {
            double amount = Double.parseDouble(raw);
            if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
                System.out.println("* Amount must be greater than 0. *");
                return null;
            }
            return Math.round(amount * 100.0) / 100.0;
        } catch (NumberFormatException e) {
            System.out.println("* Invalid numeric amount. *");
            return null;
        }
    }

    private static void printBanner(String title) {
        System.out.println("**************************************************");
        System.out.println("*              " + title + "              *");
        System.out.println("**************************************************");
    }

    private static void printMenu(Account account) {
        System.out.println("\n**************************************************");
        System.out.printf("* Holder: %-20s Acc: #%-8s *%n", account.ownerName, account.accountNumber);
        System.out.println("**************************************************");
        System.out.println("* [1] Check Balance                              *");
        System.out.println("* [2] Deposit Funds                              *");
        System.out.println("* [3] Withdraw Funds                             *");
        System.out.println("* [4] Transfer to Another Account                *");
        System.out.println("* [5] Transaction Statement                      *");
        System.out.println("* [6] Sign Out                                   *");
        System.out.println("**************************************************");
    }
}