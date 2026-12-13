import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/*
 * STOCK TRADING PLATFORM - GUI VERSION
 * Java Swing + Object Serialization (file handling)
 * Educational simulation only. No real trading or live market data.
 */
public class StockTradingPlatformGUI extends JFrame {
    private static final String DATA_FILE = "stock_trading_data.ser";
    private static final Color NAVY = new Color(22, 34, 57);
    private static final Color GREEN = new Color(28, 145, 95);
    private static final Color LIGHT = new Color(244, 247, 251);

    private AppData data;
    private User currentUser;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JLabel balanceLabel, portfolioValueLabel, profitLossLabel, welcomeLabel;
    private JTable marketTable, holdingsTable, transactionTable, historyTable;
    private DefaultTableModel marketModel, holdingsModel, transactionModel, historyModel;

    public StockTradingPlatformGUI() {
        data = loadData();
        showLoginScreen();
    }

    private void showLoginScreen() {
        setTitle("Stock Trading Platform - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(470, 360);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(LIGHT);
        JPanel form = new JPanel();
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(25, 30, 25, 30));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("STOCK TRADING PLATFORM");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(NAVY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField username = new JTextField(18);
        JPasswordField password = new JPasswordField(18);
        JButton login = new JButton("Login");
        JButton register = new JButton("Create Account");
        styleButton(login, GREEN);
        styleButton(register, NAVY);

        form.add(title);
        form.add(Box.createVerticalStrut(22));
        form.add(new JLabel("Username"));
        form.add(username);
        form.add(Box.createVerticalStrut(10));
        form.add(new JLabel("Password"));
        form.add(password);
        form.add(Box.createVerticalStrut(18));
        form.add(login);
        form.add(Box.createVerticalStrut(8));
        form.add(register);
        panel.add(form);

        login.addActionListener(e -> {
            String name = username.getText().trim();
            String pass = new String(password.getPassword());
            User user = data.users.get(name.toLowerCase());
            if (user != null && user.password.equals(pass)) {
                currentUser = user;
                showMainApplication();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
            }
        });

        register.addActionListener(e -> {
            String name = username.getText().trim();
            String pass = new String(password.getPassword());
            if (name.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter a username and password.");
            } else if (data.users.containsKey(name.toLowerCase())) {
                JOptionPane.showMessageDialog(this, "That username already exists.");
            } else {
                User user = new User(name, pass, 100000.00);
                data.users.put(name.toLowerCase(), user);
                currentUser = user;
                saveData();
                showMainApplication();
            }
        });

        setContentPane(panel);
        setVisible(true);
    }

    private void showMainApplication() {
        setTitle("Stock Trading Platform");
        setSize(1050, 680);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.add(createDashboard(), "Dashboard");
        mainPanel.add(createMarketPage(), "Market");
        mainPanel.add(createPortfolioPage(), "Portfolio");
        mainPanel.add(createTransactionsPage(), "Transactions");
        mainPanel.add(createHistoryPage(), "History");

        JPanel root = new JPanel(new BorderLayout());
        root.add(createSidebar(), BorderLayout.WEST);
        root.add(mainPanel, BorderLayout.CENTER);
        setContentPane(root);
        refreshAllTables();
        cardLayout.show(mainPanel, "Dashboard");
        revalidate();
        repaint();
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel();
        side.setBackground(NAVY);
        side.setPreferredSize(new Dimension(205, 0));
        side.setBorder(new EmptyBorder(22, 14, 18, 14));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("<html><b>STOCK<br>TRADING</b></html>");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 22));
        side.add(brand);
        side.add(Box.createVerticalStrut(28));

        addNavButton(side, "Dashboard", "Dashboard");
        addNavButton(side, "Market Data", "Market");
        addNavButton(side, "My Portfolio", "Portfolio");
        addNavButton(side, "Transactions", "Transactions");
        addNavButton(side, "Performance History", "History");
        side.add(Box.createVerticalGlue());

        JButton logout = new JButton("Logout");
        styleButton(logout, new Color(85, 98, 120));
        logout.setAlignmentX(Component.CENTER_ALIGNMENT);
        logout.addActionListener(e -> {
            saveData();
            currentUser = null;
            showLoginScreen();
        });
        side.add(logout);
        return side;
    }

    private void addNavButton(JPanel side, String label, String page) {
        JButton button = new JButton(label);
        button.setMaximumSize(new Dimension(180, 42));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(39, 55, 82));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.addActionListener(e -> {
            refreshAllTables();
            cardLayout.show(mainPanel, page);
        });
        side.add(button);
        side.add(Box.createVerticalStrut(10));
    }

    private JPanel createDashboard() {
        JPanel page = pagePanel();
        page.add(header("Dashboard"), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(LIGHT);
        content.setBorder(new EmptyBorder(20, 24, 20, 24));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        welcomeLabel = new JLabel();
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 19));
        content.add(welcomeLabel);
        content.add(Box.createVerticalStrut(18));

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setBackground(LIGHT);
        balanceLabel = new JLabel();
        portfolioValueLabel = new JLabel();
        profitLossLabel = new JLabel();
        cards.add(statCard("Available Cash", balanceLabel));
        cards.add(statCard("Stock Value", portfolioValueLabel));
        cards.add(statCard("Profit / Loss", profitLossLabel));
        content.add(cards);
        content.add(Box.createVerticalStrut(22));

        JTextArea note = new JTextArea(
            "Welcome to your simulated trading account. Use Market Data to view sample prices, " +
            "then buy or sell shares. Performance History stores portfolio snapshots whenever " +
            "you simulate a market movement. All information is saved locally in a data file."
        );
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setEditable(false);
        note.setBackground(Color.WHITE);
        note.setBorder(new EmptyBorder(18, 18, 18, 18));
        note.setFont(new Font("SansSerif", Font.PLAIN, 14));
        content.add(note);

        page.add(content, BorderLayout.CENTER);
        return page;
    }

    private JPanel statCard(String title, JLabel value) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                new EmptyBorder(18, 15, 18, 15)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(title);
        heading.setForeground(Color.GRAY);
        heading.setFont(new Font("SansSerif", Font.PLAIN, 13));
        value.setFont(new Font("SansSerif", Font.BOLD, 21));
        value.setForeground(NAVY);
        card.add(heading);
        card.add(Box.createVerticalStrut(12));
        card.add(value);
        return card;
    }

    private JPanel createMarketPage() {
        JPanel page = pagePanel();
        page.add(header("Market Data"), BorderLayout.NORTH);
        marketModel = model(new String[]{"Symbol", "Company", "Price (Rs.)"});
        marketTable = new JTable(marketModel);
        page.add(tablePanel(marketTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setBackground(LIGHT);
        JButton buy = new JButton("Buy Selected Stock");
        JButton sell = new JButton("Sell Selected Stock");
        JButton simulate = new JButton("Simulate Market Movement");
        styleButton(buy, GREEN);
        styleButton(sell, new Color(190, 75, 75));
        styleButton(simulate, NAVY);
        buy.addActionListener(e -> trade(true));
        sell.addActionListener(e -> trade(false));
        simulate.addActionListener(e -> simulateMarket());
        actions.add(buy);
        actions.add(sell);
        actions.add(simulate);
        page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    private JPanel createPortfolioPage() {
        JPanel page = pagePanel();
        page.add(header("My Portfolio"), BorderLayout.NORTH);
        holdingsModel = model(new String[]{"Symbol", "Company", "Quantity", "Average Cost", "Current Price", "Current Value"});
        holdingsTable = new JTable(holdingsModel);
        page.add(tablePanel(holdingsTable), BorderLayout.CENTER);
        return page;
    }

    private JPanel createTransactionsPage() {
        JPanel page = pagePanel();
        page.add(header("Transaction History"), BorderLayout.NORTH);
        transactionModel = model(new String[]{"Date & Time", "Type", "Symbol", "Quantity", "Price", "Total"});
        transactionTable = new JTable(transactionModel);
        page.add(tablePanel(transactionTable), BorderLayout.CENTER);
        return page;
    }

    private JPanel createHistoryPage() {
        JPanel page = pagePanel();
        page.add(header("Portfolio Performance History"), BorderLayout.NORTH);
        historyModel = model(new String[]{"Date & Time", "Cash", "Stock Value", "Total Account Value"});
        historyTable = new JTable(historyModel);
        page.add(tablePanel(historyTable), BorderLayout.CENTER);
        return page;
    }

    private JPanel pagePanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(LIGHT);
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        return panel;
    }

    private JLabel header(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 24));
        label.setForeground(NAVY);
        label.setBorder(new EmptyBorder(4, 4, 12, 4));
        return label;
    }

    private JPanel tablePanel(JTable table) {
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(LIGHT);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private DefaultTableModel model(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private void trade(boolean buying) {
        int row = marketTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a stock from the market table first.");
            return;
        }
        String symbol = marketModel.getValueAt(row, 0).toString();
        Stock stock = data.stocks.get(symbol);
        String text = JOptionPane.showInputDialog(this, "Enter quantity:");
        if (text == null) return;

        int quantity;
        try {
            quantity = Integer.parseInt(text.trim());
            if (quantity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a positive whole-number quantity.");
            return;
        }

        double total = stock.price * quantity;
        if (buying) {
            if (total > currentUser.cashBalance) {
                JOptionPane.showMessageDialog(this, "Insufficient cash balance.");
                return;
            }
            currentUser.cashBalance -= total;
            Holding holding = currentUser.holdings.get(symbol);
            if (holding == null) {
                currentUser.holdings.put(symbol, new Holding(symbol, stock.name, quantity, stock.price));
            } else {
                holding.add(quantity, stock.price);
            }
        } else {
            Holding holding = currentUser.holdings.get(symbol);
            if (holding == null || quantity > holding.quantity) {
                JOptionPane.showMessageDialog(this, "You do not own enough shares.");
                return;
            }
            currentUser.cashBalance += total;
            holding.remove(quantity);
            if (holding.quantity == 0) currentUser.holdings.remove(symbol);
        }

        currentUser.transactions.add(new Transaction(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                buying ? "BUY" : "SELL", symbol, quantity, stock.price, total));
        recordSnapshot();
        saveData();
        refreshAllTables();
        JOptionPane.showMessageDialog(this, (buying ? "Bought " : "Sold ") + quantity +
                " shares of " + symbol + " successfully.");
    }

    private void simulateMarket() {
        Random random = new Random();
        for (Stock stock : data.stocks.values()) {
            double movement = (random.nextDouble() * 0.10) - 0.05;
            stock.price = Math.max(1.0, stock.price * (1 + movement));
        }
        recordSnapshot();
        saveData();
        refreshAllTables();
        JOptionPane.showMessageDialog(this, "Sample market prices updated and history recorded.");
    }

    private void recordSnapshot() {
        double stockValue = getStockValue();
        currentUser.history.add(new PerformanceSnapshot(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                currentUser.cashBalance, stockValue, currentUser.cashBalance + stockValue));
    }

    private double getStockValue() {
        double total = 0;
        for (Holding h : currentUser.holdings.values()) {
            Stock stock = data.stocks.get(h.symbol);
            if (stock != null) total += stock.price * h.quantity;
        }
        return total;
    }

    private void refreshAllTables() {
        if (currentUser == null) return;
        if (marketModel != null) {
            marketModel.setRowCount(0);
            for (Stock s : data.stocks.values())
                marketModel.addRow(new Object[]{s.symbol, s.name, money(s.price)});
        }
        if (holdingsModel != null) {
            holdingsModel.setRowCount(0);
            for (Holding h : currentUser.holdings.values()) {
                Stock s = data.stocks.get(h.symbol);
                holdingsModel.addRow(new Object[]{h.symbol, h.name, h.quantity,
                        money(h.averageCost()), money(s.price), money(s.price * h.quantity)});
            }
        }
        if (transactionModel != null) {
            transactionModel.setRowCount(0);
            for (int i = currentUser.transactions.size() - 1; i >= 0; i--) {
                Transaction t = currentUser.transactions.get(i);
                transactionModel.addRow(new Object[]{t.dateTime, t.type, t.symbol,
                        t.quantity, money(t.price), money(t.total)});
            }
        }
        if (historyModel != null) {
            historyModel.setRowCount(0);
            for (int i = currentUser.history.size() - 1; i >= 0; i--) {
                PerformanceSnapshot p = currentUser.history.get(i);
                historyModel.addRow(new Object[]{p.dateTime, money(p.cash),
                        money(p.stockValue), money(p.totalValue)});
            }
        }
        if (balanceLabel != null) {
            welcomeLabel.setText("Welcome, " + currentUser.username);
            balanceLabel.setText(money(currentUser.cashBalance));
            portfolioValueLabel.setText(money(getStockValue()));
            double invested = 0;
            for (Holding h : currentUser.holdings.values())
                invested += h.averageCost() * h.quantity;
            double pl = getStockValue() - invested;
            profitLossLabel.setText(money(pl));
            profitLossLabel.setForeground(pl >= 0 ? GREEN : new Color(190, 65, 65));
        }
    }

    private String money(double value) {
        return String.format(Locale.US, "Rs. %.2f", value);
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 15, 9, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private AppData loadData() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
                return (AppData) in.readObject();
            } catch (IOException | ClassNotFoundException ex) {
                JOptionPane.showMessageDialog(null,
                        "Saved data could not be read. A new data file will be created.");
            }
        }
        return new AppData();
    }

    private void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(data);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save data: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StockTradingPlatformGUI::new);
    }
}

class AppData implements Serializable {
    private static final long serialVersionUID = 1L;
    Map<String, User> users = new LinkedHashMap<>();
    Map<String, Stock> stocks = new LinkedHashMap<>();

    AppData() {
        stocks.put("TCS", new Stock("TCS", "Tata Consultancy Services", 3850));
        stocks.put("INFY", new Stock("INFY", "Infosys", 1780));
        stocks.put("RELIANCE", new Stock("RELIANCE", "Reliance Industries", 2950));
        stocks.put("HDFCBANK", new Stock("HDFCBANK", "HDFC Bank", 1650));
        stocks.put("WIPRO", new Stock("WIPRO", "Wipro", 520));
    }
}

class User implements Serializable {
    private static final long serialVersionUID = 1L;
    String username;
    String password;
    double cashBalance;
    Map<String, Holding> holdings = new LinkedHashMap<>();
    java.util.List<Transaction> transactions = new ArrayList<>();
    java.util.List<PerformanceSnapshot> history = new ArrayList<>();

    User(String username, String password, double cashBalance) {
        this.username = username;
        this.password = password;
        this.cashBalance = cashBalance;
    }
}

class Stock implements Serializable {
    private static final long serialVersionUID = 1L;
    String symbol, name;
    double price;
    Stock(String symbol, String name, double price) {
        this.symbol = symbol; this.name = name; this.price = price;
    }
}

class Holding implements Serializable {
    private static final long serialVersionUID = 1L;
    String symbol, name;
    int quantity;
    double totalCost;
    Holding(String symbol, String name, int quantity, double price) {
        this.symbol = symbol; this.name = name;
        this.quantity = quantity; this.totalCost = quantity * price;
    }
    double averageCost() { return quantity == 0 ? 0 : totalCost / quantity; }
    void add(int amount, double price) {
        quantity += amount; totalCost += amount * price;
    }
    void remove(int amount) {
        totalCost -= averageCost() * amount; quantity -= amount;
    }
}

class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    String dateTime, type, symbol;
    int quantity;
    double price, total;
    Transaction(String dateTime, String type, String symbol, int quantity, double price, double total) {
        this.dateTime = dateTime; this.type = type; this.symbol = symbol;
        this.quantity = quantity; this.price = price; this.total = total;
    }
}

class PerformanceSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;
    String dateTime;
    double cash, stockValue, totalValue;
    PerformanceSnapshot(String dateTime, double cash, double stockValue, double totalValue) {
        this.dateTime = dateTime; this.cash = cash;
        this.stockValue = stockValue; this.totalValue = totalValue;
    }
}
