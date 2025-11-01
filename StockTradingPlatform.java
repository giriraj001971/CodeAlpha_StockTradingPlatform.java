import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class StockTradingPlatform {
    private JFrame frame;
    private JTextArea marketDataArea, portfolioArea;
    private JTextField stockField, quantityField;
    private JButton buyButton, sellButton;

    private Map<String, Double> stockMarket;
    private Map<String, Integer> portfolio;

    public StockTradingPlatform() {
        stockMarket = new HashMap<>();
        portfolio = new HashMap<>();

        // Initial stock prices
        stockMarket.put("AAPL", 150.0);
        stockMarket.put("GOOGL", 2800.0);
        stockMarket.put("AMZN", 3400.0);
        stockMarket.put("TSLA", 700.0);
        stockMarket.put("MSFT", 299.0);

        setupUI();
        updateMarketData();
        updatePortfolio();

        // Swing Timer for live stock updates every 2 sec
        javax.swing.Timer timer = new javax.swing.Timer(2000, e -> {
            updateStockPrices();
            updateMarketData();
        });
        timer.start();
    }

    private void setupUI() {
        frame = new JFrame("📈 Stock Trading Platform");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(850, 600);
        frame.setLayout(new BorderLayout());

        // Title
        JLabel title = new JLabel("📊 Real-Time Stock Market", JLabel.CENTER);
        title.setFont(new Font("Arial Black", Font.BOLD, 22));
        title.setForeground(new Color(25, 118, 210));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        frame.add(title, BorderLayout.NORTH);

        // Market Data
        marketDataArea = new JTextArea(10, 50);
        marketDataArea.setFont(new Font("Consolas", Font.BOLD, 16));
        marketDataArea.setForeground(new Color(0, 128, 0));
        marketDataArea.setBackground(new Color(240, 248, 255));
        marketDataArea.setEditable(false);
        JScrollPane marketScroll = new JScrollPane(marketDataArea);

        JPanel marketPanel = new JPanel(new BorderLayout());
        JLabel marketLabel = new JLabel("📈 Market Data", JLabel.CENTER);
        marketLabel.setFont(new Font("Arial", Font.BOLD, 18));
        marketLabel.setForeground(new Color(0, 100, 0));
        marketPanel.add(marketLabel, BorderLayout.NORTH);
        marketPanel.add(marketScroll, BorderLayout.CENTER);

        // Portfolio
        portfolioArea = new JTextArea(10, 50);
        portfolioArea.setFont(new Font("Consolas", Font.BOLD, 16));
        portfolioArea.setForeground(new Color(178, 34, 34));
        portfolioArea.setBackground(new Color(255, 250, 250));
        portfolioArea.setEditable(false);
        JScrollPane portfolioScroll = new JScrollPane(portfolioArea);

        JPanel portfolioPanel = new JPanel(new BorderLayout());
        JLabel portfolioLabel = new JLabel("💼 Your Portfolio", JLabel.CENTER);
        portfolioLabel.setFont(new Font("Arial", Font.BOLD, 18));
        portfolioLabel.setForeground(new Color(178, 34, 34));
        portfolioPanel.add(portfolioLabel, BorderLayout.NORTH);
        portfolioPanel.add(portfolioScroll, BorderLayout.CENTER);

        // Split view
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, marketPanel, portfolioPanel);
        splitPane.setDividerLocation(420);

        // Control Panel
        JPanel controlPanel = new JPanel();
        controlPanel.setBorder(BorderFactory.createTitledBorder("⚡ Trade Controls"));
        controlPanel.setBackground(new Color(245, 245, 245));

        stockField = new JTextField(6);
        quantityField = new JTextField(6);
        buyButton = new JButton("✅ Buy");
        sellButton = new JButton("❌ Sell");

        buyButton.setFont(new Font("Arial", Font.BOLD, 14));
        sellButton.setFont(new Font("Arial", Font.BOLD, 14));

        buyButton.setBackground(new Color(0, 200, 0));
        buyButton.setForeground(Color.WHITE);
        sellButton.setBackground(new Color(220, 20, 60));
        sellButton.setForeground(Color.WHITE);

        controlPanel.add(new JLabel("Stock:"));
        controlPanel.add(stockField);
        controlPanel.add(new JLabel("Qty:"));
        controlPanel.add(quantityField);
        controlPanel.add(buyButton);
        controlPanel.add(sellButton);

        // Add actions
        buyButton.addActionListener(e -> buyStock());
        sellButton.addActionListener(e -> sellStock());

        // Add to frame
        frame.add(splitPane, BorderLayout.CENTER);
        frame.add(controlPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    // Simulate stock price changes
    private void updateStockPrices() {
        Random rand = new Random();
        for (String stock : stockMarket.keySet()) {
            double oldPrice = stockMarket.get(stock);
            double change = (rand.nextDouble() - 0.5) * 5; // +/- 2.5
            double newPrice = Math.max(1, oldPrice + change);
            stockMarket.put(stock, newPrice);
        }
    }

    private void updateMarketData() {
        StringBuilder sb = new StringBuilder();
        sb.append("Symbol\tPrice ($)\n");
        sb.append("-------------------------\n");
        for (String stock : stockMarket.keySet()) {
            sb.append(stock).append("\t").append(String.format("%.2f", stockMarket.get(stock))).append("\n");
        }
        marketDataArea.setText(sb.toString());
    }

    private void updatePortfolio() {
        StringBuilder sb = new StringBuilder();
        sb.append("Stock\tQuantity\tValue ($)\n");
        sb.append("----------------------------------\n");
        double totalValue = 0.0;
        for (String stock : portfolio.keySet()) {
            int qty = portfolio.get(stock);
            double price = stockMarket.getOrDefault(stock, 0.0);
            double value = qty * price;
            totalValue += value;
            sb.append(stock).append("\t").append(qty).append("\t\t").append(String.format("%.2f", value)).append("\n");
        }
        sb.append("\nTotal Portfolio Value: $").append(String.format("%.2f", totalValue));
        portfolioArea.setText(sb.toString());
    }

    private void buyStock() {
        String stock = stockField.getText().toUpperCase();
        int qty;
        try {
            qty = Integer.parseInt(quantityField.getText());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Enter valid quantity!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!stockMarket.containsKey(stock)) {
            JOptionPane.showMessageDialog(frame, "Invalid Stock Symbol!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        portfolio.put(stock, portfolio.getOrDefault(stock, 0) + qty);
        updatePortfolio();
    }

    private void sellStock() {
        String stock = stockField.getText().toUpperCase();
        int qty;
        try {
            qty = Integer.parseInt(quantityField.getText());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Enter valid quantity!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!portfolio.containsKey(stock) || portfolio.get(stock) < qty) {
            JOptionPane.showMessageDialog(frame, "Not enough shares to sell!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        portfolio.put(stock, portfolio.get(stock) - qty);
        if (portfolio.get(stock) == 0) portfolio.remove(stock);
        updatePortfolio();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StockTradingPlatform::new);
    }
}
