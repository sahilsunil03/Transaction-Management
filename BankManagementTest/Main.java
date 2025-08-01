package BankManagementTest;

import java.util.Scanner;

import BankManagementModel.AccountService;
import BankManagementModel.TransactionService;

public class Main {
    public static void main(String[] args) {
        AccountService acc = new AccountService();
        TransactionService tr = new TransactionService();
        Scanner scan = new Scanner(System.in);
        while (true) {
            System.out.println("--- BANK MENU ---");
            System.out.println("1. Customer Login\n2. Open New Account\n3. Admin Login\n4. Exit");
            String c = scan.nextLine();
            if (c.equals("1")) {
                System.out.print("Enter Account ID: ");
                int id = getInt(scan);
                System.out.print("Enter PIN: ");
                String pin = scan.nextLine();
                if (acc.login(id, pin)) customerMenu(scan, acc, tr, id);
                else System.out.println("Invalid ID or PIN.");
            } else if (c.equals("2")) {
                System.out.print("Enter Name: ");
                String n = scan.nextLine();
                System.out.print("Set 4-digit PIN: ");
                String pin = scan.nextLine();
                while (pin.length()!=4) {
                    System.out.print("PIN must be 4 digits. Enter again: ");
                    pin = scan.nextLine();
                }
                System.out.print("Initial Deposit: ");
                double d = getDouble(scan);
                int id = acc.addAccount(n, pin, d);
                if (id != -1) {
                    tr.addTransaction(id, "Deposit", d, -1);
                    System.out.println("Account created! Your Account ID: " + id);
                } else System.out.println("Failed to create account.");
            } else if (c.equals("3")) {
                System.out.print("Enter Admin ID: ");
                int a = getInt(scan);
                System.out.print("Enter Admin PIN: ");
                String p = scan.nextLine();
                if (a == 9999 && p.equals("admin@123")) acc.viewAllAccounts();
                else System.out.println("Invalid admin credentials.");
            } else if (c.equals("4")) {
                break;
            } else System.out.println("Invalid choice. Try again.");
        }
        scan.close();
    }

    private static void customerMenu(Scanner scan, AccountService acc, TransactionService tr, int id) {
        while (true) {
            System.out.println("--- Customer Menu ---");
            System.out.println("1. Deposit\n2. Withdraw\n3. Transfer\n4. Check Balance\n5. View Transactions\n6. Edit Profile\n7. Delete Account\n8. Logout");
            String ch = scan.nextLine();
            if (ch.equals("1")) {
                System.out.print("Enter Amount: ");
                double a = getDouble(scan);
                if (acc.deposit(id, a)) {
                    tr.addTransaction(id, "Deposit", a, -1);
                    System.out.println("Amount deposited.");
                } else System.out.println("Failed to deposit.");
            } else if (ch.equals("2")) {
                System.out.print("Enter Amount: ");
                double a = getDouble(scan);
                if (acc.withdraw(id, a)) {
                    tr.addTransaction(id, "Withdraw", a, -1);
                    System.out.println("Amount withdrawn.");
                } else System.out.println("Insufficient balance or error.");
            } else if (ch.equals("3")) {
                System.out.print("Enter Receiver Account ID: ");
                int to = getInt(scan);
                System.out.print("Enter Amount: ");
                double a = getDouble(scan);
                if (to == id) System.out.println("Cannot transfer to same account.");
                else if (acc.transfer(id, to, a)) {
                    tr.addTransaction(id, "TransferSent", a, to);
                    tr.addTransaction(to, "TransferReceived", a, id);
                    System.out.println("Transfer success.");
                } else System.out.println("Transfer failed.");
            } else if (ch.equals("4")) {
                double b = acc.getBalance(id);
                if (b != -1) System.out.println("Current Balance: " + b);
                else System.out.println("Error fetching balance.");
            } else if (ch.equals("5")) {
                tr.viewTransactions(id);
            } else if (ch.equals("6")) {
                System.out.print("Enter New Name: ");
                String n = scan.nextLine();
                System.out.print("Enter New PIN: ");
                String p = scan.nextLine();
                if (acc.editProfile(id, n, p)) System.out.println("Profile updated.");
                else System.out.println("Update failed.");
            } else if (ch.equals("7")) {
                if (acc.deleteAccount(id)) {
                    System.out.println("Account deleted.");
                    break;
                } else System.out.println("Failed to delete.");
            } else if (ch.equals("8")) break;
            else System.out.println("Invalid choice. Try again.");
        }
    }

    private static int getInt(Scanner scan) {
        while (true) {
            try {
                return Integer.parseInt(scan.nextLine());
            } catch (Exception e) {
                System.out.print("Enter a valid integer: ");
            }
        }
    }

    private static double getDouble(Scanner scan) {
        while (true) {
            try {
                return Double.parseDouble(scan.nextLine());
            } catch (Exception e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }
}
