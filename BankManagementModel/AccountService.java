package BankManagementModel;

import java.sql.*;

public class AccountService {
    public int addAccount(String name, String pin, double initialDeposit) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO accounts (holder_name, pin, balance) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, name);
            ps.setString(2, pin);
            ps.setDouble(3, initialDeposit);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            int id = -1;
            if (rs.next()) id = rs.getInt(1);
            conn.commit();
            return id;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean login(int id, String pin) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT pin FROM accounts WHERE id = ? AND active = TRUE"
            );
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            boolean matched = false;
            if (rs.next()) {
                String realPin = rs.getString("pin");
                if (realPin.trim().equals(pin.trim())) matched = true;
            }
            conn.commit();
            return matched;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean checkActive(int id) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT active FROM accounts WHERE id = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            boolean active = false;
            if (rs.next()) active = rs.getBoolean(1);
            conn.commit();
            return active;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public double getBalance(int id) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT balance FROM accounts WHERE id = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            double bal = -1;
            if (rs.next()) bal = rs.getDouble(1);
            conn.commit();
            return bal;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean deposit(int id, double amount) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE accounts SET balance = balance + ? WHERE id = ? AND active = TRUE"
            );
            ps.setDouble(1, amount);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            conn.commit();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean withdraw(int id, double amount) {
        try (Connection conn = DBConnection.getConnection()) {
            double balance = getBalance(id);
            if (balance < amount) return false;
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE accounts SET balance = balance - ? WHERE id = ? AND active = TRUE"
            );
            ps.setDouble(1, amount);
            ps.setInt(2, id);
            int rows = ps.executeUpdate();
            conn.commit();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean transfer(int fromId, int toId, double amount) {
        try (Connection conn = DBConnection.getConnection()) {
            if (!checkActive(toId)) return false;
            double balance = getBalance(fromId);
            if (balance < amount) return false;
            PreparedStatement ps1 = conn.prepareStatement(
                "UPDATE accounts SET balance = balance - ? WHERE id = ? AND active = TRUE"
            );
            ps1.setDouble(1, amount);
            ps1.setInt(2, fromId);
            PreparedStatement ps2 = conn.prepareStatement(
                "UPDATE accounts SET balance = balance + ? WHERE id = ? AND active = TRUE"
            );
            ps2.setDouble(1, amount);
            ps2.setInt(2, toId);
            int rows1 = ps1.executeUpdate();
            int rows2 = ps2.executeUpdate();
            if (rows1 > 0 && rows2 > 0) {
                conn.commit();
                return true;
            }
            conn.rollback();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean editProfile(int id, String name, String pin) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE accounts SET holder_name = ?, pin = ? WHERE id = ? AND active = TRUE"
            );
            ps.setString(1, name);
            ps.setString(2, pin);
            ps.setInt(3, id);
            int rows = ps.executeUpdate();
            conn.commit();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteAccount(int id) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE accounts SET active = FALSE WHERE id = ?"
            );
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            conn.commit();
            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public void viewAllAccounts() {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM accounts");
            ResultSet rs = ps.executeQuery();
            System.out.println("ID\tName\t\tBalance\t\tActive");
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("holder_name");
                double balance = rs.getDouble("balance");
                boolean active = rs.getBoolean("active");
                System.out.println(id + "\t" + name + "\t\t" + balance + "\t\t" + active);
            }
            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
