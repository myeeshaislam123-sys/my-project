import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import model.Account;
import model.User;
import dao.AccountDAO;
import util.UITheme;
import util.Validator;

public class LedgerPanel extends JPanel {
    private JTextField txtAccLookup, txtAmount, txtDesc;
    private JButton btnLookup, btnProcess;
    private JComboBox<String> cmbTxnType;
    private JLabel lblCustNameVal, lblTypeVal, lblStatusVal, lblBalanceVal;
    
    private AccountDAO accountDAO;
    private Account currentAccount = null;
    private User activeUser;

    public LedgerPanel(User user) {
        this.activeUser = user;
        this.accountDAO = new AccountDAO();
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Top Search Container Bar
        JPanel lookupPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        lookupPanel.setBackground(UITheme.BG_MAIN);
        
        JLabel lblPrompt = new JLabel("Account Number:");
        lblPrompt.setFont(UITheme.FONT_HEADER);
        txtAccLookup = UITheme.styledTextField(15);
        btnLookup = UITheme.primaryButton("Lookup");
        
        lookupPanel.add(lblPrompt); lookupPanel.add(txtAccLookup); lookupPanel.add(btnLookup);
        add(lookupPanel, BorderLayout.NORTH);

        // 2. Middle Panel Segment Split
        JPanel bodyPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        bodyPanel.setBackground(UITheme.BG_MAIN);

        // LEFT CARD: Read-Only Balance Information Details Panel
        JPanel infoCard = new JPanel(null);
        infoCard.setBackground(UITheme.BG_CARD);
        infoCard.setBorder(UITheme.cardBorder());
        
        JLabel lblTitleLeft = new JLabel("ACCOUNT HOLDER DETAILS");
        lblTitleLeft.setFont(UITheme.FONT_HEADER);
        lblTitleLeft.setForeground(UITheme.PRIMARY);
        lblTitleLeft.setBounds(20, 20, 300, 25);
        infoCard.add(lblTitleLeft);

        createFieldRow(infoCard, "Account Holder:", lblCustNameVal = new JLabel("---"), 70);
        createFieldRow(infoCard, "Account Type:", lblTypeVal = new JLabel("---"), 130);
        createFieldRow(infoCard, "Status:", lblStatusVal = new JLabel("---"), 190);
        createFieldRow(infoCard, "Available Balance:", lblBalanceVal = new JLabel("BDT 0.00"), 250);
        lblBalanceVal.setFont(UITheme.FONT_TITLE);
        lblBalanceVal.setForeground(UITheme.SUCCESS);
        bodyPanel.add(infoCard);

        // RIGHT CARD: Transaction Input Forms Controller
        JPanel actionCard = new JPanel(null);
        actionCard.setBackground(UITheme.BG_CARD);
        actionCard.setBorder(UITheme.cardBorder());

        JLabel lblTitleRight = new JLabel("POST LEDGER TRANSACTION");
        lblTitleRight.setFont(UITheme.FONT_HEADER);
        lblTitleRight.setForeground(UITheme.PRIMARY);
        lblTitleRight.setBounds(20, 20, 300, 25);
        actionCard.add(lblTitleRight);

        JLabel lblType = new JLabel("Transaction Type:"); lblType.setBounds(20, 60, 150, 25); actionCard.add(lblType);
        cmbTxnType = new JComboBox<>(new String[]{"DEPOSIT", "WITHDRAWAL"});
        cmbTxnType.setBounds(20, 85, 300, 35); actionCard.add(cmbTxnType);

        JLabel lblAmt = new JLabel("Transaction Amount (BDT):"); lblAmt.setBounds(20, 140, 200, 25); actionCard.add(lblAmt);
        txtAmount = UITheme.styledTextField(15); txtAmount.setBounds(20, 165, 300, 35); actionCard.add(txtAmount);

        JLabel lblDesc = new JLabel("Remarks / Description:"); lblDesc.setBounds(20, 220, 200, 25); actionCard.add(lblDesc);
        txtDesc = UITheme.styledTextField(15); txtDesc.setBounds(20, 245, 300, 35); actionCard.add(txtDesc);

        btnProcess = UITheme.primaryButton("EXECUTE TRANSACTION");
        btnProcess.setBackground(UITheme.ACCENT2); btnProcess.setBounds(20, 310, 300, 45); actionCard.add(btnProcess);
        bodyPanel.add(actionCard);

        add(bodyPanel, BorderLayout.CENTER);

        // Listeners
        btnLookup.addActionListener(e -> handleLookup());
        btnProcess.addActionListener(e -> handleTransaction());
    }

    private void createFieldRow(JPanel container, String labelText, JLabel valLabel, int y) {
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UITheme.FONT_SMALL); lbl.setForeground(UITheme.TEXT_MUTED); lbl.setBounds(20, y, 150, 20);
        valLabel.setFont(UITheme.FONT_BODY); valLabel.setForeground(UITheme.TEXT_DARK); valLabel.setBounds(20, y + 20, 300, 25);
        container.add(lbl); container.add(valLabel);
    }

    private void handleLookup() {
        String num = txtAccLookup.getText().trim();
        if (num.isEmpty()) return;
        try {
            currentAccount = accountDAO.getAccountByNumber(num);
            if (currentAccount != null) {
                lblCustNameVal.setText(currentAccount.getCustomerName());
                lblTypeVal.setText(currentAccount.getAccountType());
                lblStatusVal.setText(currentAccount.getStatus());
                lblBalanceVal.setText("BDT " + String.format("%,.2f", currentAccount.getBalance()));
            } else {
                JOptionPane.showMessageDialog(this, "Account number not found.", "Invalid Target", JOptionPane.WARNING_MESSAGE);
                resetDetails();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error looking up account: " + ex.getMessage(), "Exception", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleTransaction() {
        if (currentAccount == null) {
            JOptionPane.showMessageDialog(this, "Please search and load a profile account first.", "Selection Needed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String amtStr = txtAmount.getText().trim();
        String type = (String) cmbTxnType.getSelectedItem();
        String desc = txtDesc.getText().trim();
        if (desc.isEmpty()) desc = type + " counter execution posted to account ledger.";

        // Run transaction rules confirmation checks via your Validator class
        String validationError = type.equals("DEPOSIT") 
            ? Validator.validateDeposit(amtStr, currentAccount.getBalance())
            : Validator.validateWithdrawal(amtStr, currentAccount.getBalance());

        if (!validationError.isEmpty()) {
            JOptionPane.showMessageDialog(this, validationError, "Security Exception", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double amount = Double.parseDouble(amtStr);
        double finalBalance = currentAccount.getBalance() + (type.equals("DEPOSIT") ? amount : -amount);

        try {
            boolean output = accountDAO.executeLedgerTxn(
                currentAccount.getAccountId(), amount, finalBalance, type, desc, activeUser.getUserId()
            );
            if (output) {
                JOptionPane.showMessageDialog(this, "Transaction securely logged and confirmed!", "Success", JOptionPane.INFORMATION_MESSAGE);
                txtAmount.setText(""); txtDesc.setText("");
                handleLookup(); // Instantly update view tracking fields
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Server rejected statement transaction execution:\n" + ex.getMessage(), "Database Rejection", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetDetails() {
        currentAccount = null; lblCustNameVal.setText("---"); lblTypeVal.setText("---"); lblStatusVal.setText("---"); lblBalanceVal.setText("BDT 0.00");
    }
}