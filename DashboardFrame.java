import javax.swing.*;
import java.awt.*;
import model.User;
import util.UITheme;

public class DashboardFrame extends JFrame {
    private User loggedInUser;

    public DashboardFrame(User user) {
        this.loggedInUser = user;
        initUI();
    }

    private void initUI() {
        setTitle("Core Banking OS - Connected as " + loggedInUser.getRole());
        setSize(1024, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Top Status Navigation Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.PRIMARY_DARK);
        topBar.setPreferredSize(new Dimension(1024, 60));
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblSystemName = new JLabel("BANK MANAGEMENT SYSTEM");
        lblSystemName.setFont(UITheme.FONT_TITLE);
        lblSystemName.setForeground(UITheme.TEXT_LIGHT);

        JLabel lblUserSession = new JLabel("Active Session: " + loggedInUser.getFullName() + " (" + loggedInUser.getRole() + ")");
        lblUserSession.setFont(UITheme.FONT_BODY);
        lblUserSession.setForeground(UITheme.ACCENT);

        topBar.add(lblSystemName, BorderLayout.WEST);
        topBar.add(lblUserSession, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // 2. Main Work Panel Tab System
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_HEADER);
        tabbedPane.setBackground(UITheme.BG_MAIN);

        // This links directly to your new interactive Customer Panel grid database layer
        tabbedPane.addTab("👥 Customer Directory", new CustomerPanel());
        
        tabbedPane.addTab("💳 Deposit & Ledger", new LedgerPanel(loggedInUser));
        tabbedPane.addTab("📊 Transaction History", new TransactionHistoryPanel());

        // Administrative Access Restriction Check
        if (loggedInUser.getRole().equalsIgnoreCase("ADMIN")) {
    tabbedPane.addTab("⚙️ System Control Panel", new SystemControlPanel());
}

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createPlaceholderPanel(String segmentName) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_MAIN);
        
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(UITheme.cardBorder());
        card.setPreferredSize(new Dimension(600, 200));

        JLabel lblMessage = new JLabel(segmentName, SwingConstants.CENTER);
        lblMessage.setFont(UITheme.FONT_TITLE);
        lblMessage.setForeground(UITheme.PRIMARY);
        
        JLabel lblSubText = new JLabel("Database stream connected successfully through DAO mapping layers.", SwingConstants.CENTER);
        lblSubText.setFont(UITheme.FONT_BODY);
        lblSubText.setForeground(UITheme.TEXT_MUTED);

        card.add(lblMessage, BorderLayout.CENTER);
        card.add(lblSubText, BorderLayout.SOUTH);
        
        panel.add(card);
        return panel;
    }
}