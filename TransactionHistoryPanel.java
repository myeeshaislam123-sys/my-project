import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
import model.Transaction;
import dao.TransactionDAO;
import util.UITheme;

public class TransactionHistoryPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JButton btnSearch, btnRefresh;
    private TransactionDAO transactionDAO;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public TransactionHistoryPanel() {
        this.transactionDAO = new TransactionDAO();
        initUI();
        loadTransactionData();
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Top Search Action Row
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controlPanel.setBackground(UITheme.BG_MAIN);

        JLabel lblSearch = new JLabel("Filter Account:");
        lblSearch.setFont(UITheme.FONT_HEADER);
        
        txtSearch = UITheme.styledTextField(15);
        btnSearch = UITheme.primaryButton("Filter");
        btnRefresh = UITheme.primaryButton("Refresh History");
        btnRefresh.setBackground(UITheme.INFO);

        controlPanel.add(lblSearch);
        controlPanel.add(txtSearch);
        controlPanel.add(btnSearch);
        controlPanel.add(btnRefresh);
        add(controlPanel, BorderLayout.NORTH);

        // 2. Data Audit Grid Display Spreadsheet
        String[] columns = {"Txn ID", "Account No", "Type", "Amount", "Balance After", "Reference No", "Processed By", "Timestamp"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        UITheme.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xE0E0E0)));
        add(scrollPane, BorderLayout.CENTER);

        // 3. Component Wiring
        btnSearch.addActionListener(e -> performSearch());
        btnRefresh.addActionListener(e -> loadTransactionData());
    }

    public void loadTransactionData() {
        tableModel.setRowCount(0);
        txtSearch.setText("");
        try {
            List<Transaction> transactions = transactionDAO.getAllTransactions();
            populateGrid(transactions);
        } catch (SQLException ex) {
            showError("Failed to fetch ledger logs: " + ex.getMessage());
        }
    }

    private void performSearch() {
        String accountNum = txtSearch.getText().trim();
        if (accountNum.isEmpty()) {
            loadTransactionData();
            return;
        }
        tableModel.setRowCount(0);
        try {
            List<Transaction> transactions = transactionDAO.getTransactionsByAccount(accountNum);
            populateGrid(transactions);
        } catch (SQLException ex) {
            showError("Search filter statement encountered an issue: " + ex.getMessage());
        }
    }

    private void populateGrid(List<Transaction> transactions) {
        for (Transaction t : transactions) {
            tableModel.addRow(new Object[]{
                t.getTxnId(),
                t.getAccountNumber(),
                t.getTxnType(),
                "BDT " + String.format("%,.2f", t.getAmount()),
                "BDT " + String.format("%,.2f", t.getBalanceAfter()),
                t.getReferenceNo(),
                t.getProcessedByName(),
                dateFormat.format(t.getTxnDate())
            });
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Audit Error Exception", JOptionPane.ERROR_MESSAGE);
    }
}