package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Transaction;
import util.DBConnection;

public class TransactionDAO {

    // Read all transactions with a SQL JOIN to pull display names instead of just raw IDs
    public List<Transaction> getAllTransactions() throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.*, a.account_number, u.full_name as processed_by_name "
                   + "FROM transactions t "
                   + "JOIN accounts a ON t.account_id = a.account_id "
                   + "JOIN users u ON t.processed_by = u.user_id "
                   + "ORDER BY t.txn_date DESC";

        Connection con = DBConnection.getConnection();
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            list.add(mapResultSet(rs));
        }
        return list;
    }

    // Filter transaction rows by a specific account number search keyword
    public List<Transaction> getTransactionsByAccount(String accountNumber) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT t.*, a.account_number, u.full_name as processed_by_name "
                   + "FROM transactions t "
                   + "JOIN accounts a ON t.account_id = a.account_id "
                   + "JOIN users u ON t.processed_by = u.user_id "
                   + "WHERE UPPER(a.account_number) LIKE UPPER(?) "
                   + "ORDER BY t.txn_date DESC";

        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, "%" + accountNumber + "%");
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            list.add(mapResultSet(rs));
        }
        return list;
    }

    private Transaction mapResultSet(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setTxnId(rs.getInt("txn_id"));
        t.setAccountId(rs.getInt("account_id"));
        t.setAccountNumber(rs.getString("account_number")); // For display
        t.setTxnType(rs.getString("txn_type"));
        t.setAmount(rs.getDouble("amount"));
        t.setBalanceAfter(rs.getDouble("balance_after"));
        t.setDescription(rs.getString("description"));
        t.setReferenceNo(rs.getString("reference_no"));
        t.setProcessedBy(rs.getInt("processed_by"));
        t.setProcessedByName(rs.getString("processed_by_name")); // For display
        t.setTxnDate(rs.getTimestamp("txn_date"));
        return t;
    }
}