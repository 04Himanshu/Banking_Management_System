package entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;

public class Accounts {
    private final Connection connection;
    private final Scanner scanner;

    public Accounts(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    public long createAccount(String email) {
        System.out.println("1. Open New Account");
        System.out.println("2. Exit");
        int choice = scanner.nextInt();
        if (choice == 1) {
            scanner.nextLine();
            System.out.print("Enter Full Name: ");
            String name = scanner.nextLine();

            System.out.print("Enter Initial Amount: ");
            double bal = scanner.nextDouble();

            System.out.print("Enter Security pin: ");
            int pin = scanner.nextInt();

            long accountNo = ThreadLocalRandom.current().nextLong(10000000, 1000000000);

            String AccountQuery = "INSERT INTO accounts(Account_number,Full_name,Email,Balance,Security_pin) values (?,?,?,?,?)";
            try {
                PreparedStatement preparedStatement2 = connection.prepareStatement(AccountQuery);
                preparedStatement2.setLong(1, accountNo);
                preparedStatement2.setString(2, name);
                preparedStatement2.setString(3, email);
                preparedStatement2.setDouble(4, bal);
                preparedStatement2.setInt(5, pin);
                int accountUpdate = preparedStatement2.executeUpdate();
                if (accountUpdate > 0) {
                    System.out.println("Your Ac_no: " + accountNo);
                    System.out.println("Balance: " + bal + "\n");
                    return accountNo;
                } else {
                    System.out.println("Server Down.Try Again!\n");
                    return -1;
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        } else if (choice == 2) {
            System.out.println("Exiting...");
            System.exit(0);
        } else {
            System.out.println("Invalid Input! Try Again.\n");
        }
        return -1;
    }

    public boolean account_exists(String email) {
        String query = "SELECT * FROM accounts WHERE email = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, email);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return true;
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }

    public long fetchAcNumber(String email) {
        String query = "SELECT account_number FROM accounts WHERE email = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, email);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getLong("account_number");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return 0;
    }
}
