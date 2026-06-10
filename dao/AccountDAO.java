package dao;
import java.sql.*;
import util.DBConnection;
import model.Account;

public class AccountDAO {

    // Retrieve full profile view by linking account and customer data streams
    public Account getAccountByNumber(String accountNumber) throws SQLException {
        String sql = "A.account_id, A.account_number, A.customer_id, A.account_type, A.balance, A.status, "
                   + "(C.first_name || ' ' || C.last_name) as customer_name "
                   + "FROM accounts A JOIN customers C ON A.customer_id = C.customer_id "
                   + "WHERE A.account_number = ?";
        
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement("SELECT " + sql);
        ps.setString(1, accountNumber);
        ResultSet rs = ps.executeQuery();
        
        if (rs.next()) {
            Account acc = new Account();
            acc.setAccountId(rs.getInt("account_id"));
            acc.setAccountNumber(rs.getString("account_number"));
            acc.setCustomerId(rs.getInt("customer_id"));
            acc.setCustomerName(rs.getString("customer_name"));
            acc.setAccountType(rs.getString("account_type"));
            acc.setBalance(rs.getDouble("balance"));
            acc.setStatus(rs.getString("status"));
            return acc;
        }
        return null;
    }

    // Atomically balance transactions (All-or-Nothing Rule via Commit/Rollback)
    public boolean executeLedgerTxn(int accountId, double amount, double balanceAfter, String txnType, String desc, int userId) throws SQLException {
        Connection con = DBConnection.getConnection();
        con.setAutoCommit(false); // Enable manual transaction block boundary
        
        String updateSql = "UPDATE accounts SET balance = ?, last_txn_date = SYSDATE WHERE account_id = ?";
        String insertTxnSql = "INSERT INTO transactions (account_id, txn_type, amount, balance_after, description, reference_no, processed_by, txn_date) "
                            + "VALUES (?, ?, ?, ?, ?, 'REF' || ref_seq.NEXTVAL, ?, SYSDATE)";
        
        try (PreparedStatement psUpdate = con.prepareStatement(updateSql);
             PreparedStatement psInsert = con.prepareStatement(insertTxnSql)) {
            
            // 1. Alter account balance record
            psUpdate.setDouble(1, balanceAfter);
            psUpdate.setInt(2, accountId);
            psUpdate.executeUpdate();
            
            // 2. Inject audit trail entry row inside transactional table
            psInsert.setInt(1, accountId);
            psInsert.setString(2, txnType);
            psInsert.setDouble(3, amount);
            psInsert.setDouble(4, balanceAfter);
            psInsert.setString(5, desc);
            psInsert.setInt(6, userId);
            psInsert.executeUpdate();
            
            con.commit(); // Confirm permanent changes to database server
            return true;
        } catch (SQLException e) {
            con.rollback(); // Discard memory modifications on failure detection
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }
}