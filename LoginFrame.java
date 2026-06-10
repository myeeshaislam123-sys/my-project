import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import dao.UserDAO;
import model.User;
import util.UITheme;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private UserDAO userDAO;

    public LoginFrame() {
        userDAO = new UserDAO();
        initUI();
    }

    private void initUI() {
        setTitle("Bank Management System - Secure Login");
        setSize(420, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centers window on your computer monitor
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_MAIN);

        // Header Visual Banner Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(UITheme.PRIMARY);
        headerPanel.setPreferredSize(new Dimension(420, 100));
        headerPanel.setLayout(new GridBagLayout());
        
        JLabel lblTitle = new JLabel("SECURE BANKING PORTAL");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_LIGHT);
        headerPanel.add(lblTitle);
        add(headerPanel, BorderLayout.NORTH);

        // Core Input Interactive Form Panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(null); // Absolute positioning layout control
        formPanel.setBackground(UITheme.BG_CARD);

        // Username Interactive Elements
        JLabel lblUsername = new JLabel("Username Key");
        lblUsername.setFont(UITheme.FONT_HEADER);
        lblUsername.setForeground(UITheme.TEXT_DARK);
        lblUsername.setBounds(40, 40, 320, 25);
        formPanel.add(lblUsername);

        txtUsername = UITheme.styledTextField(20);
        txtUsername.setBounds(40, 70, 320, 40);
        formPanel.add(txtUsername);

        // Password Interactive Elements
        JLabel lblPassword = new JLabel("Password Pin");
        lblPassword.setFont(UITheme.FONT_HEADER);
        lblPassword.setForeground(UITheme.TEXT_DARK);
        lblPassword.setBounds(40, 130, 320, 25);
        formPanel.add(lblPassword);

        txtPassword = UITheme.styledPasswordField(20);
        txtPassword.setBounds(40, 160, 320, 40);
        formPanel.add(txtPassword);

        // Modern Authenticate Action Trigger Button
        btnLogin = UITheme.primaryButton("AUTHENTICATE SYSTEM ACCESS");
        btnLogin.setBounds(40, 240, 320, 45);
        formPanel.add(btnLogin);

        add(formPanel, BorderLayout.CENTER);

        // Hook Click Event Listeners
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLoginAttempt();
            }
        });
    }

    private void handleLoginAttempt() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Input Credentials Required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Verify inputs against your Oracle Database via the User DAO instance layer
            User user = userDAO.login(username, password);
            
            if (user != null) {
                JOptionPane.showMessageDialog(this, 
                    "Access Granted!\nWelcome back, " + user.getFullName() + "\nRole Authorized: [" + user.getRole() + "]", 
                    "System Authorization Success", JOptionPane.INFORMATION_MESSAGE);
                DashboardFrame dashboard = new DashboardFrame(user);
				dashboard.setVisible(true);
                // Hide login box upon success
                this.dispose(); 
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Access Denied: Invalid Username or Password String.", 
                    "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Database Error Connection Interrupted:\n" + ex.getMessage(), 
                "Critical Infrastructure Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}