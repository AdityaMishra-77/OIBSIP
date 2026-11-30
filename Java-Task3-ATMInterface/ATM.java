
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class ATM {
    private Bank bank = new Bank();
    private Account currentAccount;
    private ArrayList<Transaction> history = new ArrayList<>();
    private JFrame frame;
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JLabel balanceLabel;
    private int loginAttempts = 0;

    public ATM() {
        frame = new JFrame("ATM Banking System");
        frame.setSize(800, 550);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createLoginPanel(), "LOGIN");
        mainPanel.add(createDashboardPanel(), "DASHBOARD");

        frame.add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
        frame.setVisible(true);
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(15, 23, 42));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("ATM BANKING SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JTextField idField = new JTextField(15);
        JPasswordField pinField = new JPasswordField(15);
        JButton loginButton = new JButton("LOGIN");

        styleField(idField);
        styleField(pinField);
        styleButton(loginButton);

        gbc.gridy = 0;
        panel.add(title, gbc);

        gbc.gridy = 1;
        panel.add(makeLabel("Account ID"), gbc);

        gbc.gridy = 2;
        panel.add(idField, gbc);

        gbc.gridy = 3;
        panel.add(makeLabel("PIN"), gbc);

        gbc.gridy = 4;
        panel.add(pinField, gbc);

        gbc.gridy = 5;
        panel.add(loginButton, gbc);

        loginButton.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText().trim());
                int pin = Integer.parseInt(
                    new String(pinField.getPassword()));

                currentAccount = bank.authenticate(id, pin);

                if (currentAccount != null) {
                    loginAttempts = 0;
                    history.clear();
                    cardLayout.show(mainPanel, "DASHBOARD");
                    refreshBalance();
                } else {
                    loginAttempts++;
                    JOptionPane.showMessageDialog(frame,
                        "Invalid User ID or PIN.");

                    if (loginAttempts >= 3) {
                        loginButton.setEnabled(false);
                        JOptionPane.showMessageDialog(frame,
                            "Access blocked after 3 incorrect attempts.");
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                    "Enter valid numeric credentials.");
            }
        });

        return panel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(new Color(15, 23, 42));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("ATM DASHBOARD");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        balanceLabel = new JLabel("Balance: Rs. 0.00");
        balanceLabel.setForeground(new Color(52, 211, 153));
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 24));
        balanceLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        topPanel.setOpaque(false);
        topPanel.add(title);
        topPanel.add(balanceLabel);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 15, 15));
        buttons.setOpaque(false);

        JButton deposit = new JButton("DEPOSIT");
        JButton withdraw = new JButton("WITHDRAW");
        JButton transfer = new JButton("TRANSFER");
        JButton historyButton = new JButton("TRANSACTION HISTORY");

        for (JButton button : new JButton[]{
                deposit, withdraw, transfer, historyButton}) {
            styleButton(button);
            buttons.add(button);
        }

        deposit.addActionListener(e -> depositMoney());
        withdraw.addActionListener(e -> withdrawMoney());
        transfer.addActionListener(e -> transferMoney());
        historyButton.addActionListener(e -> showHistory());

        JButton logout = new JButton("LOGOUT");
        styleButton(logout);
        logout.addActionListener(e -> logout());

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.CENTER);
        panel.add(logout, BorderLayout.SOUTH);

        return panel;
    }

    private void depositMoney() {
        String input = JOptionPane.showInputDialog(frame,
                "Enter deposit amount:");

        if (input == null) return;

        try {
            double amount = Double.parseDouble(input);

            if (amount <= 0) {
                showError("Amount must be greater than zero.");
                return;
            }

            currentAccount.deposit(amount);
            history.add(new Transaction("Deposit", amount,
                    "Cash deposited"));
            refreshBalance();
            showSuccess("Deposit successful.");
        } catch (NumberFormatException ex) {
            showError("Enter a valid amount.");
        }
    }

    private void withdrawMoney() {
        String input = JOptionPane.showInputDialog(frame,
                "Enter withdrawal amount:");

        if (input == null) return;

        try {
            double amount = Double.parseDouble(input);

            if (amount <= 0) {
                showError("Amount must be greater than zero.");
                return;
            }

            if (currentAccount.withdraw(amount)) {
                history.add(new Transaction("Withdrawal", amount,
                        "Cash withdrawn"));
                refreshBalance();
                showSuccess("Withdrawal successful.");
            } else {
                showError("Insufficient Funds.");
            }
        } catch (NumberFormatException ex) {
            showError("Enter a valid amount.");
        }
    }

    private void transferMoney() {
        JTextField recipientField = new JTextField();
        JTextField amountField = new JTextField();

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Recipient Account ID:"));
        form.add(recipientField);
        form.add(new JLabel("Amount:"));
        form.add(amountField);

        int result = JOptionPane.showConfirmDialog(frame, form,
                "Transfer Money", JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;

        try {
            int recipientId = Integer.parseInt(
                    recipientField.getText().trim());
            double amount = Double.parseDouble(
                    amountField.getText().trim());

            Account recipient = bank.findAccount(recipientId);

            if (recipient == null) {
                showError("Recipient account not found.");
                return;
            }

            if (recipient == currentAccount) {
                showError("Cannot transfer to your own account.");
                return;
            }

            if (amount <= 0) {
                showError("Amount must be greater than zero.");
                return;
            }

            if (currentAccount.withdraw(amount)) {
                recipient.deposit(amount);
                history.add(new Transaction("Transfer", amount,
                        "Transferred to account " + recipientId));
                refreshBalance();
                showSuccess("Transfer successful.");
            } else {
                showError("Insufficient Funds.");
            }
        } catch (NumberFormatException ex) {
            showError("Enter valid account ID and amount.");
        }
    }

    private void showHistory() {
        StringBuilder text = new StringBuilder();

        if (history.isEmpty()) {
            text.append("No transactions yet.");
        } else {
            for (Transaction transaction : history) {
                text.append(transaction).append("\n");
            }
        }

        JTextArea area = new JTextArea(text.toString(), 12, 40);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JOptionPane.showMessageDialog(frame,
                new JScrollPane(area), "Transaction History",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshBalance() {
        balanceLabel.setText(String.format(
                "Balance: Rs. %.2f", currentAccount.getBalance()));
    }

    private void logout() {
        currentAccount = null;
        loginAttempts = 0;
        cardLayout.show(mainPanel, "LOGIN");
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.PLAIN, 16));
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 16));
        field.setPreferredSize(new Dimension(250, 35));
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setBackground(new Color(37, 99, 235));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(200, 50));
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message,
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(frame, message,
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}
