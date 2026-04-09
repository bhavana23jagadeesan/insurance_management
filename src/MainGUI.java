import javax.swing.*;
import java.awt.*;
import java.util.List;

import dao.InsuranceDAO;
import model.Policy;

public class MainGUI extends JFrame {
    private InsuranceDAO dao;
    private int loggedInCustomerId = -1;
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    public MainGUI() {
        dao = new InsuranceDAO();

        setTitle("NextGen Insurance System");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel.add(createAuthPanel(), "AuthPanel");
        mainPanel.add(createAppPanel(), "AppPanel");
        add(mainPanel);

        cardLayout.show(mainPanel, "AuthPanel");
    }

    private JPanel createAuthPanel() {
        JPanel authPanel = new JPanel(new BorderLayout());
        JTabbedPane authTabs = new JTabbedPane();

        // --- Login Panel ---
        JPanel loginPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JTextField txtLoginUser = new JTextField(15);
        JPasswordField txtLoginPass = new JPasswordField(15);
        JButton btnLogin = new JButton("Login");

        gbc.gridx = 0; gbc.gridy = 0; loginPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; loginPanel.add(txtLoginUser, gbc);
        gbc.gridx = 0; gbc.gridy = 1; loginPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; loginPanel.add(txtLoginPass, gbc);
        gbc.gridx = 1; gbc.gridy = 2; loginPanel.add(btnLogin, gbc);

        btnLogin.addActionListener(e -> {
            String user = txtLoginUser.getText();
            String pass = new String(txtLoginPass.getPassword());
            String authData = dao.authenticate(user, pass);
            if (authData != null) {
                int custId = Integer.parseInt(authData.split(",")[0]);
                loggedInCustomerId = custId;
                txtLoginUser.setText("");
                txtLoginPass.setText("");
                JOptionPane.showMessageDialog(this, "Login Successful! Welcome.");
                cardLayout.show(mainPanel, "AppPanel");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password.");
            }
        });

        // --- Register Panel ---
        JPanel registerPanel = new JPanel(new GridBagLayout());
        JTextField txtRegName = new JTextField(15);
        JTextField txtRegEmail = new JTextField(15);
        JTextField txtRegUser = new JTextField(15);
        JPasswordField txtRegPass = new JPasswordField(15);
        JTextField txtRegAge = new JTextField(5);
        JTextField txtRegDisease = new JTextField(15);
        JButton btnRegister = new JButton("Sign Up");

        gbc.gridx = 0; gbc.gridy = 0; registerPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; registerPanel.add(txtRegName, gbc);
        gbc.gridx = 0; gbc.gridy = 1; registerPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; registerPanel.add(txtRegEmail, gbc);
        gbc.gridx = 0; gbc.gridy = 2; registerPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; registerPanel.add(txtRegUser, gbc);
        gbc.gridx = 0; gbc.gridy = 3; registerPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; registerPanel.add(txtRegPass, gbc);
        gbc.gridx = 0; gbc.gridy = 4; registerPanel.add(new JLabel("Age:"), gbc);
        gbc.gridx = 1; registerPanel.add(txtRegAge, gbc);
        gbc.gridx = 0; gbc.gridy = 5; registerPanel.add(new JLabel("Disease (if any):"), gbc);
        gbc.gridx = 1; registerPanel.add(txtRegDisease, gbc);
        gbc.gridx = 1; gbc.gridy = 6; registerPanel.add(btnRegister, gbc);

        btnRegister.addActionListener(e -> {
            String name = txtRegName.getText();
            String email = txtRegEmail.getText();
            String user = txtRegUser.getText();
            String pass = new String(txtRegPass.getPassword());
            int age = 0;
            try { age = Integer.parseInt(txtRegAge.getText()); } catch(Exception ex) {}
            String disease = txtRegDisease.getText().isEmpty() ? "None" : txtRegDisease.getText();
            
            if (name.isEmpty() || email.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }
            String result = dao.registerCustomer(name, email, user, pass, age, disease);
            if ("SUCCESS".equals(result)) {
                JOptionPane.showMessageDialog(this, "Registration Successful. Please Login.");
                txtRegName.setText(""); txtRegEmail.setText(""); txtRegUser.setText(""); txtRegPass.setText("");
                authTabs.setSelectedIndex(0);
            } else {
                JOptionPane.showMessageDialog(this, "Registration Failed: " + result);
            }
        });

        authTabs.addTab("Login", loginPanel);
        authTabs.addTab("Sign Up", registerPanel);
        authPanel.add(authTabs, BorderLayout.CENTER);

        return authPanel;
    }

    private JPanel createAppPanel() {
        JPanel appPanel = new JPanel(new BorderLayout());
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            loggedInCustomerId = -1;
            cardLayout.show(mainPanel, "AuthPanel");
        });
        topPanel.add(logoutBtn);
        appPanel.add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("View Policies", createViewPoliciesPanel());
        tabbedPane.addTab("Buy Policy", createBuyPolicyPanel());
        tabbedPane.addTab("Pay Premium", createPayPremiumPanel());
        tabbedPane.addTab("File Claim", createFileClaimPanel());
        tabbedPane.addTab("Check Status", createCheckStatusPanel());
        
        appPanel.add(tabbedPane, BorderLayout.CENTER);
        return appPanel;
    }

    private JPanel createViewPoliciesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);

        JButton loadButton = new JButton("Load Policies from Database");
        loadButton.addActionListener(e -> {
            try {
                List<Policy> policies = dao.getAllPolicies();
                StringBuilder sb = new StringBuilder("Available Policies:\n\n");
                for (Policy p : policies) {
                    sb.append(p.toString()).append("\n");
                }
                textArea.setText(sb.toString());
            } catch(Exception ex) {
                textArea.setText("Error loading policies. Check database connection.");
            }
        });
        panel.add(loadButton, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createBuyPolicyPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JTextField txtPolId = new JTextField(15);
        JButton btnBuy = new JButton("Complete Purchase");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Policy ID:"), gbc);
        gbc.gridx = 1; panel.add(txtPolId, gbc);

        gbc.gridx = 1; gbc.gridy = 1; panel.add(btnBuy, gbc);

        btnBuy.addActionListener(e -> {
            try {
                int polId = Integer.parseInt(txtPolId.getText());
                dao.buyPolicy(loggedInCustomerId, polId);
                JOptionPane.showMessageDialog(this, "Policy purchased successfully!");
                txtPolId.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        return panel;
    }

    private JPanel createPayPremiumPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JTextField txtCpId = new JTextField(15);
        JTextField txtAmount = new JTextField(15);
        JButton btnPay = new JButton("Submit Payment");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Customer Policy ID:"), gbc);
        gbc.gridx = 1; panel.add(txtCpId, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Amount ($):"), gbc);
        gbc.gridx = 1; panel.add(txtAmount, gbc);

        gbc.gridx = 1; gbc.gridy = 2; panel.add(btnPay, gbc);

        btnPay.addActionListener(e -> {
            try {
                int cpId = Integer.parseInt(txtCpId.getText());
                double amount = Double.parseDouble(txtAmount.getText());
                dao.payPremium(cpId, amount);
                JOptionPane.showMessageDialog(this, "Premium paid successfully!");
                txtCpId.setText("");
                txtAmount.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        return panel;
    }

    private JPanel createFileClaimPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JTextField txtCpId = new JTextField(15);
        JTextField txtAmount = new JTextField(15);
        JButton btnClaim = new JButton("Submit Claim");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Customer Policy ID:"), gbc);
        gbc.gridx = 1; panel.add(txtCpId, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Claim Amount ($):"), gbc);
        gbc.gridx = 1; panel.add(txtAmount, gbc);

        gbc.gridx = 1; gbc.gridy = 2; panel.add(btnClaim, gbc);

        btnClaim.addActionListener(e -> {
            try {
                int cpId = Integer.parseInt(txtCpId.getText());
                double amount = Double.parseDouble(txtAmount.getText());
                dao.fileClaim(cpId, amount);
                JOptionPane.showMessageDialog(this, "Claim filed successfully!");
                txtCpId.setText("");
                txtAmount.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        return panel;
    }

    private JPanel createCheckStatusPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JTextField txtClaimId = new JTextField(15);
        JButton btnCheck = new JButton("Check Status");
        JLabel lblStatus = new JLabel("Status: -");
        lblStatus.setFont(new Font("Serif", Font.BOLD, 18));

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Claim ID:"), gbc);
        gbc.gridx = 1; panel.add(txtClaimId, gbc);

        gbc.gridx = 1; gbc.gridy = 1; panel.add(btnCheck, gbc);
        gbc.gridx = 1; gbc.gridy = 2; panel.add(lblStatus, gbc);

        btnCheck.addActionListener(e -> {
            try {
                int clId = Integer.parseInt(txtClaimId.getText());
                String status = dao.getClaimStatus(clId);
                lblStatus.setText("Status: " + status);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        return panel;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new MainGUI().setVisible(true);
        });
    }
}
