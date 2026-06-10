import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import model.Customer;
import dao.CustomerDAO;
import util.UITheme;
import util.Validator;

public class CustomerPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JButton btnSearch;
    private JButton btnRefresh;
    private JButton btnAddCustomer; // New action button
    private CustomerDAO customerDAO;

    public CustomerPanel() {
        customerDAO = new CustomerDAO();
        initUI();
        loadCustomerData();
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Top Control Bar Assembly
        JPanel controlPanel = new JPanel(new BorderLayout(10, 0));
        controlPanel.setBackground(UITheme.BG_MAIN);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchBox.setBackground(UITheme.BG_MAIN);

        txtSearch = UITheme.styledTextField(15);
        btnSearch = UITheme.primaryButton("Search");
        btnRefresh = UITheme.primaryButton("Reset View");
        btnRefresh.setBackground(UITheme.INFO);

        searchBox.add(txtSearch);
        searchBox.add(btnSearch);
        searchBox.add(btnRefresh);

        // Action Button for Additions
        btnAddCustomer = UITheme.primaryButton("+ Add New Customer");
        btnAddCustomer.setBackground(UITheme.SUCCESS);

        controlPanel.add(searchBox, BorderLayout.WEST);
        controlPanel.add(btnAddCustomer, BorderLayout.EAST);
        add(controlPanel, BorderLayout.NORTH);

        // 2. Data Presentation Grid
        String[] columns = {"ID", "First Name", "Last Name", "Email Address", "Phone Number", "National ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        UITheme.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xE0E0E0)));
        add(scrollPane, BorderLayout.CENTER);

        // 3. Event Handling Wireframes
        btnSearch.addActionListener(e -> performSearch());
        btnRefresh.addActionListener(e -> loadCustomerData());
        btnAddCustomer.addActionListener(e -> openAddCustomerDialog());
    }

    private void loadCustomerData() {
        tableModel.setRowCount(0);
        txtSearch.setText("");
        try {
            List<Customer> customers = customerDAO.getAllCustomers();
            for (Customer c : customers) {
                tableModel.addRow(new Object[]{
                    c.getCustomerId(), c.getFirstName(), c.getLastName(),
                    c.getEmail(), c.getPhone(), c.getNidNumber()
                });
            }
        } catch (SQLException ex) {
            showError("Failed to fetch customer streams: " + ex.getMessage());
        }
    }

    private void performSearch() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) {
            loadCustomerData();
            return;
        }
        tableModel.setRowCount(0);
        try {
            List<Customer> results = customerDAO.searchCustomers(query);
            for (Customer c : results) {
                tableModel.addRow(new Object[]{
                    c.getCustomerId(), c.getFirstName(), c.getLastName(),
                    c.getEmail(), c.getPhone(), c.getNidNumber()
                });
            }
        } catch (SQLException ex) {
            showError("Search execution failure: " + ex.getMessage());
        }
    }

    // Modal Popup Window for Interactive Form Inputs
    private void openAddCustomerDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Register New Account Holder", true);
        dialog.setSize(400, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);
        dialog.getContentPane().setBackground(UITheme.BG_CARD);

        // Define form labels and fields layout locations
        JLabel lblFn = new JLabel("First Name:"); lblFn.setBounds(30, 20, 100, 25); dialog.add(lblFn);
        JTextField txtFn = UITheme.styledTextField(20); txtFn.setBounds(30, 45, 320, 35); dialog.add(txtFn);

        JLabel lblLn = new JLabel("Last Name:"); lblLn.setBounds(30, 90, 100, 25); dialog.add(lblLn);
        JTextField txtLn = UITheme.styledTextField(20); txtLn.setBounds(30, 115, 320, 35); dialog.add(txtLn);

        JLabel lblEmail = new JLabel("Email Address:"); lblEmail.setBounds(30, 160, 100, 25); dialog.add(lblEmail);
        JTextField txtEmail = UITheme.styledTextField(20); txtEmail.setBounds(30, 185, 320, 35); dialog.add(txtEmail);

        JLabel lblPhone = new JLabel("Phone Number:"); lblPhone.setBounds(30, 230, 100, 25); dialog.add(lblPhone);
        JTextField txtPhone = UITheme.styledTextField(20); txtPhone.setBounds(30, 255, 320, 35); dialog.add(txtPhone);

        JLabel lblNid = new JLabel("National ID (NID):"); lblNid.setBounds(30, 300, 150, 25); dialog.add(lblNid);
        JTextField txtNid = UITheme.styledTextField(20); txtNid.setBounds(30, 325, 320, 35); dialog.add(txtNid);

        JButton btnSave = UITheme.primaryButton("Save Registration");
        btnSave.setBackground(UITheme.SUCCESS);
        btnSave.setBounds(30, 400, 320, 40);
        dialog.add(btnSave);

        // Click Logic connecting backend validation layers
        btnSave.addActionListener(e -> {
            String fName = txtFn.getText().trim();
            String lName = txtLn.getText().trim();
            String email = txtEmail.getText().trim();
            String phone = txtPhone.getText().trim();
            String nid = txtNid.getText().trim();

            // Run centralized format structural compliance assertions
            String validationError = Validator.validateCustomer(fName, lName, email, phone);
            if (!validationError.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, validationError, "Validation Failure", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                Customer newCust = new Customer(fName, lName, email, phone, "Dhaka, Bangladesh", nid);
                int generatedId = customerDAO.addCustomer(newCust);
                
                if (generatedId != -1) {
                    JOptionPane.showMessageDialog(dialog, "Customer Registered Successfully!\nAssigned ID: " + generatedId, "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadCustomerData(); // Refresh grid view automatically
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Database operational failure:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Database Exception", JOptionPane.ERROR_MESSAGE);
    }
}