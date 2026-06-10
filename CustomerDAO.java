package dao;

import model.Customer;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** CustomerDAO.java – CRUD operations for CUSTOMERS table */
public class CustomerDAO {

    // ── CREATE ────────────────────────────────────────────────────────────
    public int addCustomer(Customer c) throws SQLException {
        String sql = "INSERT INTO customers "
                   + "(first_name, last_name, email, phone, address, nid_number) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection con = DBConnection.getConnection();
        // RETURN_GENERATED_KEYS lets us get the new customer_id back
        PreparedStatement ps = con.prepareStatement(sql,
                               new String[]{"customer_id"});
        ps.setString(1, c.getFirstName());
        ps.setString(2, c.getLastName());
        ps.setString(3, c.getEmail());
        ps.setString(4, c.getPhone());
        ps.setString(5, c.getAddress());
        ps.setString(6, c.getNidNumber());
        ps.executeUpdate();
        ResultSet keys = ps.getGeneratedKeys();
        if (keys.next()) return keys.getInt(1);
        return -1;
    }

    // ── READ ONE ─────────────────────────────────────────────────────────
    public Customer getCustomerById(int id) throws SQLException {
        String sql = "SELECT * FROM customers WHERE customer_id=?";
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return mapResultSet(rs);
        return null;
    }

    // ── READ ALL ─────────────────────────────────────────────────────────
    public List<Customer> getAllCustomers() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM customers WHERE is_active=1 ORDER BY customer_id";
        Connection con = DBConnection.getConnection();
        ResultSet rs = con.createStatement().executeQuery(sql);
        while (rs.next()) list.add(mapResultSet(rs));
        return list;
    }

    // ── SEARCH ───────────────────────────────────────────────────────────
    public List<Customer> searchCustomers(String keyword) throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM customers WHERE is_active=1 AND ("
                   + "LOWER(first_name) LIKE LOWER(?) OR "
                   + "LOWER(last_name)  LIKE LOWER(?) OR "
                   + "LOWER(email)      LIKE LOWER(?) OR "
                   + "phone LIKE ?)";
        String kw = "%" + keyword + "%";
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, kw); ps.setString(2, kw);
        ps.setString(3, kw); ps.setString(4, kw);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) list.add(mapResultSet(rs));
        return list;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────
    public boolean updateCustomer(Customer c) throws SQLException {
        String sql = "UPDATE customers SET "
                   + "first_name=?, last_name=?, email=?, phone=?, address=? "
                   + "WHERE customer_id=?";
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, c.getFirstName());
        ps.setString(2, c.getLastName());
        ps.setString(3, c.getEmail());
        ps.setString(4, c.getPhone());
        ps.setString(5, c.getAddress());
        ps.setInt(6, c.getCustomerId());
        return ps.executeUpdate() == 1;
    }

    // ── DELETE (soft delete) ──────────────────────────────────────────────
    public boolean deleteCustomer(int id) throws SQLException {
        String sql = "UPDATE customers SET is_active=0 WHERE customer_id=?";
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, id);
        return ps.executeUpdate() == 1;
    }

    // ── Helper ────────────────────────────────────────────────────────────
    private Customer mapResultSet(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getInt("customer_id"));
        c.setFirstName(rs.getString("first_name"));
        c.setLastName(rs.getString("last_name"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        c.setAddress(rs.getString("address"));
        c.setNidNumber(rs.getString("nid_number"));
        c.setCreatedAt(rs.getDate("created_at"));
        c.setActive(rs.getInt("is_active") == 1);
        return c;
    }
}