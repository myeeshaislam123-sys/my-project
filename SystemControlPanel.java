import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import model.User;
import dao.UserDAO;
import util.UITheme;

public class SystemControlPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnCreateUser, btnRefresh;
    private UserDAO userDAO;

    public SystemControlPanel() {
        this.userDAO = new UserDAO();
        initUI();
        loadUserData();
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Control Layout Row
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.BG_MAIN);

        JLabel lblTitle = new JLabel("System Users & Security Credentials Audit");
        lblTitle.setFont(UITheme.FONT_HEADER);
        lblTitle.setForeground(UITheme.TEXT_DARK);

        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBox.setBackground(UITheme.BG_MAIN);

        btnRefresh = UITheme.primaryButton("Refresh Grid");
        btnRefresh.setBackground(UITheme.INFO);
        btnCreateUser = UITheme.primaryButton("+ Provision New Staff Account");
        btnCreateUser.setBackground(UITheme.PRIMARY);

        actionBox.add(btnRefresh);
        actionBox.add(btnCreateUser);
        topBar.add(lblTitle, BorderLayout.WEST);
        topBar.add(actionBox, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Core Users Spreadsheet Table Grid View
        String[] columns = {"User ID", "Username Key", "Employee Full Name", "System Role Security Clearance", "Account Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        UITheme.styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(0xE0E0E0)));
        add(scrollPane, BorderLayout.CENTER);

        // Wiring Interaction Controls
        btnRefresh.addActionListener(e -> loadUserData());
        btnCreateUser.addActionListener(e -> openUserCreationDialog());
    }

    private void loadUserData() {
        tableModel.setRowCount(0);
        try {
            List<User> users = userDAO.getAllUsers();
            for (User u : users) {
                tableModel.addRow(new Object[]{
                    u.getUserId(),
                    u.getUsername(),
                    u.getFullName(),
                    u.getRole(),
                    u.getIsActive() == 1 ? "🟢 ACTIVE" : "🔴 SUSPENDED"
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to sync credential map stream:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openUserCreationDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Provision Staff Account Access", true);
        dialog.setSize(400, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);
        dialog.getContentPane().setBackground(UITheme.BG_CARD);

        JLabel lblFn = new JLabel("Employee Full Name:"); lblFn.setBounds(30, 20, 200, 25); dialog.add(lblFn);
        JTextField txtFn = UITheme.styledTextField(20); txtFn.setBounds(30, 45, 320, 35); dialog.add(txtFn);

        JLabel lblUn = new JLabel("Desired Username Key:"); lblUn.setBounds(30, 90, 200, 25); dialog.add(lblUn);
        JTextField txtUn = UITheme.styledTextField(20); txtUn.setBounds(30, 115, 320, 35); dialog.add(txtUn);

        JLabel lblPass = new JLabel("Initial Security Password Pin:"); lblPass.setBounds(30, 160, 200, 25); dialog.add(lblPass);
        JPasswordField txtPass = UITheme.styledPasswordField(20); txtPass.setBounds(30, 185, 320, 35); dialog.add(txtPass);

        JLabel lblRole = new JLabel("System Security Role Assigned:"); lblRole.setBounds(30, 230, 230, 25); dialog.add(lblRole);
        JComboBox<String> cmbRole = new JComboBox<>(new String[]{"TELLER", "MANAGER", "ADMIN"});
        cmbRole.setBounds(30, 255, 320, 35); dialog.add(cmbRole);

        JButton btnSave = UITheme.primaryButton("Save & Provision Access");
        btnSave.setBounds(30, 340, 320, 45);
        dialog.add(btnSave);

        btnSave.addActionListener(e -> {
            String fullName = txtFn.getText().trim();
            String username = txtUn.getText().trim();
            String password = new String(txtPass.getPassword());
            String role = (String) cmbRole.getSelectedItem();

            if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All security credential fields required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                User u = new User();
                u.setUsername(username);
                u.setFullName(fullName);
                u.setRole(role);

                if (userDAO.registerUser(u, password)) {
                    JOptionPane.showMessageDialog(dialog, "Staff account securely created!", "Access Provisioned", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    loadUserData();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Server credential rejection:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }
}