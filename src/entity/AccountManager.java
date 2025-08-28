package entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class AccountManager {
    private final Connection connection;
    private final Scanner scanner;

    public AccountManager(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    public void accountMenu(long Ac_no) {
        while (true) {
            System.out.println("--------------------Account Functionalities--------------------");
            System.out.println("1. Withdraw Balance");
            System.out.println("2. Deposit Balance");
            System.out.println("3. Check Balance");
            System.out.println("4. Get Account_no");
            System.out.println("5. Transfer Money");
            System.out.println("6. LogOut");
            System.out.print("Enter choice: ");
            int choice2 = scanner.nextInt();

            switch (choice2) {
                case 1 -> withdraw(Ac_no);
                case 2 -> deposit(Ac_no);
                case 3 -> {
                    double bal = checkBalance(Ac_no);
                    System.out.println("Available Balance: " + bal + "\n");
                }
                case 4 -> getAcNo(Ac_no);
                case 5 -> transferMoney(Ac_no);
                case 6 -> {
                    System.out.println();
                    return;
                }
                default -> System.out.println("Invalid Input! Enter(1-5)\n");
            }
        }
    }

    private void transferMoney(long acNo) {
        System.out.println("\nFrom Account: " + acNo);
        System.out.print("To Account: ");
        long to_acNo = scanner.nextLong();
        System.out.print("Enter Amount: ");
        double amount = scanner.nextDouble();
        System.out.print("Enter Security Pin: ");
        int pin = scanner.nextInt();

        String DebitedQuery = "UPDATE accounts SET Balance = Balance - ? WHERE Account_number = ? AND Security_pin = ?";
        String CreditedQuery = "UPDATE accounts SET Balance = Balance + ? WHERE Account_number = ?";
        try {
            connection.setAutoCommit(false);
            PreparedStatement debitPSTMT = connection.prepareStatement(DebitedQuery);
            debitPSTMT.setDouble(1, amount);
            debitPSTMT.setLong(2, acNo);
            debitPSTMT.setInt(3, pin);
            int debited = debitPSTMT.executeUpdate();

            PreparedStatement creditPSTMT = connection.prepareStatement(CreditedQuery);
            creditPSTMT.setDouble(1, amount);
            creditPSTMT.setLong(2, to_acNo);
            int credited = creditPSTMT.executeUpdate();

            if (debited > 0 && credited > 0) {
                double balance = checkBalance(acNo);
                if (balance >= 1000) {
                    connection.commit();
                    System.out.println("\nTransferred Successful.\n");
                } else {
                    System.out.println("\nMinimum Remaining Balance Should Be 1000.\n");
                }
            } else {
                connection.rollback();
                System.out.println("Incorrect Pin or Account Number\nTransferred Unsuccessful.\n");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }


    public void withdraw(long ac_no) {
        System.out.print("Enter Amount: ");
        double amount = scanner.nextDouble();
        System.out.print("Enter Security Pin: ");
        int pin = scanner.nextInt();
        String query = "UPDATE accounts SET Balance = Balance - ? WHERE Account_number = ? AND Security_pin = ?";
        try {
            connection.setAutoCommit(false);
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setDouble(1, amount);
            preparedStatement.setLong(2, ac_no);
            preparedStatement.setInt(3, pin);
            int i = preparedStatement.executeUpdate();
            if (i > 0) {
                double bal = checkBalance(ac_no);
                if (bal >= 1000) {
                    connection.commit();
                    System.out.println("Rs." + amount + " debited Successfully\n");
                } else {
                    connection.rollback();
                    System.out.println("Minimum Remaining Balance Should be Rs.1000\n");
                }
            } else {
                System.out.println("Incorrect Pin.\n");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

    }

    public void deposit(long ac_no) {
        System.out.print("Enter Amount: ");
        double amount = scanner.nextDouble();
        System.out.print("Enter Security Pin: ");
        int pin = scanner.nextInt();

        String query = "UPDATE accounts SET Balance = Balance + ? WHERE Account_number = ? AND Security_pin = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setDouble(1, amount);
            preparedStatement.setLong(2, ac_no);
            preparedStatement.setInt(3, pin);
            int i = preparedStatement.executeUpdate();
            if (i > 0) {
                System.out.println("Rs." + amount + " Deposited Successfully\n");
            } else {
                System.out.println("Incorrect Pin.\n");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

    }

    public double checkBalance(long ac_no) {
        String query = "SELECT Balance FROM accounts WHERE Account_number = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setLong(1, ac_no);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getDouble("Balance");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return 0;
    }

    public void getAcNo(long ac_no) {
        System.out.println("Your Account number: " + ac_no + "\n");
    }
}
