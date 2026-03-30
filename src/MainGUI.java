import javax.swing.*;
import java.awt.*;
import java.util.List;

import dao.InsuranceDAO;
import model.Policy;

public class MainGUI extends JFrame {
    private InsuranceDAO dao;

    public MainGUI() {
        dao = new InsuranceDAO();

        setTitle("NextGen Insurance System");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("View Policies", createViewPoliciesPanel());
        tabbedPane.addTab("Buy Policy", createBuyPolicyPanel());
        tabbedPane.addTab("Pay Premium", createPayPremiumPanel());
        tabbedPane.addTab("File Claim", createFileClaimPanel());
        tabbedPane.addTab("Check Status", createCheckStatusPanel());

        add(tabbedPane);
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

        JTextField txtCustId = new JTextField(15);
        JTextField txtPolId = new JTextField(15);
        JButton btnBuy = new JButton("Complete Purchase");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Customer ID:"), gbc);
        gbc.gridx = 1; panel.add(txtCustId, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Policy ID:"), gbc);
        gbc.gridx = 1; panel.add(txtPolId, gbc);

        gbc.gridx = 1; gbc.gridy = 2; panel.add(btnBuy, gbc);

        btnBuy.addActionListener(e -> {
            try {
                int custId = Integer.parseInt(txtCustId.getText());
                int polId = Integer.parseInt(txtPolId.getText());
                dao.buyPolicy(custId, polId);
                JOptionPane.showMessageDialog(this, "Policy purchased successfully!");
                txtCustId.setText("");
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
        // Set a nice system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new MainGUI().setVisible(true);
        });
    }
}
