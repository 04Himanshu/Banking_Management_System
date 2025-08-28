package entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class User {
    private final Connection connection;
    private final Scanner scanner;

    public User(Connection connection, Scanner scanner) {
        this.connection = connection;
        this.scanner = scanner;
    }

    public void register() {
        scanner.nextLine();
        System.out.print("\nEnter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Email: ");
        String email = scanner.next();
        System.out.print("Enter Password: ");
        String password = scanner.next();

        if (user_exist(email)) {
            System.out.println("User Already Exists, Try Login!\n");
            return;
        }

        try {
            String UserQuery = "INSERT INTO user(Full_name,Email,Password) values (?,?,?)";
            PreparedStatement preparedStatement1 = connection.prepareStatement(UserQuery);
            preparedStatement1.setString(1, name);
            preparedStatement1.setString(2, email);
            preparedStatement1.setString(3, password);
            int userUpdate = preparedStatement1.executeUpdate();
            if (userUpdate > 0) {
                System.out.println("Registration Successful.\n");
            } else {
                connection.rollback();
                System.out.println("Registration failed!\n");
            }
        } catch (SQLException e) {
            System.out.println("Server Down! Try Again.\n{ " + e.getMessage() + " }\n");
        }
    }

    public String login() {
        String query = "SELECT * FROM user WHERE email = ? AND password = ?";

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            System.out.print("\nEnter Email: ");
            String email = scanner.next();
            System.out.print("Enter Password: ");
            String password = scanner.next();
            preparedStatement.setString(1, email);
            preparedStatement.setString(2, password);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return email;
            }
            return null;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    public boolean user_exist(String email) {
        String query = "SELECT * FROM user WHERE email = ?";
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
}
