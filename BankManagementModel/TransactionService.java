package BankManagementModel;

import java.sql.*;

public class TransactionService {
    public void addTransaction(int accountId, String type, double amount, int receiverId) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO transactions (account_id, type, amount, receiver_id) VALUES (?, ?, ?, ?)"
            );
            ps.setInt(1, accountId);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            if (receiverId == -1) ps.setNull(4, Types.INTEGER);
            else ps.setInt(4, receiverId);
            ps.executeUpdate();
            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewTransactions(int accountId) {
        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM transactions WHERE account_id = ? ORDER BY timestamp DESC"
            );
            ps.setInt(1, accountId);
            ResultSet rs = ps.executeQuery();
            System.out.println("ID\tType\tAmount\tReceiver\tTime");
            while (rs.next()) {
                int id = rs.getInt("id");
                String type = rs.getString("type");
                double amount = rs.getDouble("amount");
                int receiverId = rs.getInt("receiver_id");
                Timestamp t = rs.getTimestamp("timestamp");
                System.out.println(id + "\t" + type + "\t" + amount + "\t" + receiverId + "\t" + t);
            }
            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
