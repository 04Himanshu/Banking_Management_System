package entity;

import Config.DataBaseConfig;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.Scanner;

public class BankingApp {

    public static void exit() {
        try {
            System.out.print("Exiting");
            for (int i = 0; i < 3; i++) {
                System.out.print(".");
                Thread.sleep(200);
            }
        } catch (InterruptedException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void main(String[] args) {
        try (Connection connection = DataBaseConfig.getConnection();
             Scanner scanner = new Scanner(System.in);) {

            User user = new User(connection, scanner);
            Accounts accounts = new Accounts(connection, scanner);
            AccountManager accountManager = new AccountManager(connection, scanner);

            System.out.println("------------------Banking Management System------------------");
            while (true) {
                try {
                    System.out.println("1. User Registration");
                    System.out.println("2. User Login");
                    System.out.println("3. Exit");

                    System.out.print("Enter choice: ");
                    int choice = scanner.nextInt();
                    long Ac_no = 0;
                    switch (choice) {
                        case 1 -> user.register();
                        case 2 -> {
                            String email = user.login();
                            if (email != null) {
                                System.out.println("Login Successful.\n");
                                if (!accounts.account_exists(email)) {
                                    Ac_no = accounts.createAccount(email);
                                    if (Ac_no != -1) {
                                        accountManager.accountMenu(Ac_no);
                                    }
                                } else {
                                    long ac_no = accounts.fetchAcNumber(email);
                                    accountManager.accountMenu(ac_no);
                                }
                            } else {
                                System.out.println("Incorrect Email and Password.\n");
                            }
                        }
                        case 3 -> {
                            exit();
                            return;
                        }
                        default -> System.out.println("Invalid Input! Enter(1-3)\n");
                    }
                } catch (InputMismatchException i) {
                    System.out.println("Invalid Input! Enter A Number\n");
                }
                scanner.nextLine();
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}