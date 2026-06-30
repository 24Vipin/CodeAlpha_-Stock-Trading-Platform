import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

// ==========================================
// 1. STOCK CLASS
// ==========================================
class Stock implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String ticker;
    private final String name;
    private double price;

    public Stock(String ticker, String name, double price) {
        this.ticker = ticker.toUpperCase();
        this.name = name;
        this.price = price;
    }

    public void updatePrice() {
        // Simulates market volatility by fluctuating the price by -5% to +5%
        Random random = new Random();
        double percentageChange = -0.05 + (0.05 - (-0.05)) * random.nextDouble();
        this.price = this.price * (1 + percentageChange);
        
        // Ensure stock price never drops to zero
        if (this.price < 0.01) {
            this.price = 0.01;
        }
    }

    public String getTicker() { return ticker; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    
    // Explicit setter for price when syncing market states
    public void setPrice(double price) { this.price = price; }
}

// ==========================================
// 2. TRANSACTION CLASS
// ==========================================
class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String ticker;
    private final String action; // "BUY" or "SELL"
    private final int shares;
    private final double price;
    private final String timestamp;

    public Transaction(String ticker, String action, int shares, double price) {
        this.ticker = ticker.toUpperCase();
        this.action = action.toUpperCase();
        this.shares = shares;
        this.price = price;
        this.timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    @Override
    public String toString() {
        return String.format("[%s] %s %d shares of %s @ $%.2f", timestamp, action, shares, ticker, price);
    }
}

// ==========================================
// 3. USER CLASS
// ==========================================
class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String username;
    private double balance;
    private final Map<String, Integer> portfolio; // Format: Ticker -> Share Count
    private final List<Transaction> history;

    public User(String username) {
        this.username = username;
        this.balance = 10000.00; // Starting Balance
        this.portfolio = new HashMap<>();
        this.history = new ArrayList<>();
    }

    public boolean buyStock(String ticker, int shares, double currentPrice) {
        double totalCost = shares * currentPrice;
        if (totalCost > this.balance) {
            System.out.printf("\n❌ Transaction Failed: Insufficient funds. Required: $%.2f, Available: $%.2f\n", totalCost, this.balance);
            return false;
        }

        this.balance -= totalCost;
        this.portfolio.put(ticker, this.portfolio.getOrDefault(ticker, 0) + shares);
        
        // Log Transaction
        this.history.add(new Transaction(ticker, "BUY", shares, currentPrice));
        System.out.printf("\n✅ Successfully bought %d shares of %s for $%.2f!\n", shares, ticker, totalCost);
        return true;
    }

    public boolean sellStock(String ticker, int shares, double currentPrice) {
        if (!portfolio.containsKey(ticker) || portfolio.get(ticker) < shares) {
            int available = portfolio.getOrDefault(ticker, 0);
            System.out.printf("\n❌ Transaction Failed: Insufficient shares. You own %d shares of %s.\n", available, ticker);
            return false;
        }

        double totalReturn = shares * currentPrice;
        int remainingShares = portfolio.get(ticker) - shares;

        if (remainingShares == 0) {
            portfolio.remove(ticker);
        } else {
            portfolio.put(ticker, remainingShares);
        }

        this.balance += totalReturn;
        
        // Log Transaction
        this.history.add(new Transaction(ticker, "SELL", shares, currentPrice));
        System.out.printf("\n✅ Successfully sold %d shares of %s for $%.2f!\n", shares, ticker, totalReturn);
        return true;
    }

    // Getters
    public String getUsername() { return username; }
    public double getBalance() { return balance; }
    public Map<String, Integer> getPortfolio() { return portfolio; }
    public List<Transaction> getHistory() { return history; }
}

// ==========================================
// 4. TRADING PLATFORM ENGINE
// ==========================================
class TradingPlatform {
    private static final String DATA_FILE = "trading_platform_data.dat";
    private final Map<String, Stock> market;
    private User user;

    public TradingPlatform() {
        this.market = new HashMap<>();
        initializeMarket();
        loadData();
    }

    private void initializeMarket() {
        market.put("AAPL", new Stock("AAPL", "Apple Inc.", 175.00));
        market.put("MSFT", new Stock("MSFT", "Microsoft Corp.", 420.00));
        market.put("GOOGL", new Stock("GOOGL", "Alphabet Inc.", 150.00));
        market.put("AMZN", new Stock("AMZN", "Amazon.com Inc.", 180.00));
        market.put("TSLA", new Stock("TSLA", "Tesla Inc.", 170.00));
    }

    private void updateMarketPrices() {
        for (Stock stock : market.values()) {
            stock.updatePrice();
        }
    }

    public void displayMarket() {
        updateMarketPrices(); // Tick dynamic update on display view
        System.out.println("\n=== LIVE MARKET DATA ===");
        System.out.printf("%-8s%-20s%-12s\n", "Ticker", "Company Name", "Current Price");
        System.out.println("----------------------------------------");
        for (Stock stock : market.values()) {
            System.out.printf("%-8s%-20s$%-12.2f\n", stock.getTicker(), stock.getName(), stock.getPrice());
        }
        System.out.println("----------------------------------------");
    }

    public void displayPortfolio() {
        System.out.printf("\n=== %s's PORTFOLIO ===\n", user.getUsername());
        System.out.printf("Available Cash: $%.2f\n", user.getBalance());
        System.out.println("--------------------------------------------------");

        if (user.getPortfolio().isEmpty()) {
            System.out.println("You do not hold any stocks currently.");
            System.out.printf("Total Portfolio Value: $%.2f\n", user.getBalance());
            return;
        }

        System.out.printf("%-8s%-10s%-15s%-15s\n", "Ticker", "Shares", "Current Price", "Total Value");
        System.out.println("--------------------------------------------------");

        double totalStockValue = 0;
        for (Map.Entry<String, Integer> entry : user.getPortfolio().entrySet()) {
            String ticker = entry.getKey();
            int shares = entry.getValue();
            double currentPrice = market.get(ticker).getPrice();
            double holdingValue = shares * currentPrice;
            totalStockValue += holdingValue;

            System.out.printf("%-8s%-10d$%-14.2f$%-14.2f\n", ticker, shares, currentPrice, holdingValue);
        }

        double totalPortfolioValue = user.getBalance() + totalStockValue;
        System.out.println("--------------------------------------------------");
        System.out.printf("Total Stock Value:     $%.2f\n", totalStockValue);
        System.out.printf("Total Portfolio Value: $%.2f\n", totalPortfolioValue);
    }

    public void displayHistory() {
        System.out.println("\n=== TRANSACTION HISTORY ===");
        if (user.getHistory().isEmpty()) {
            System.out.println("No transactions recorded yet.");
            return;
        }
        for (Transaction tx : user.getHistory()) {
            System.out.println(tx);
        }
    }

    // File I/O: Data Deserialization
    @SuppressWarnings("unchecked")
    private void loadData() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                this.user = (User) ois.readObject();
                Map<String, Double> savedMarketPrices = (Map<String, Double>) ois.readObject();
                
                // Sync loaded market prices back into instance map
                for (Map.Entry<String, Double> entry : savedMarketPrices.entrySet()) {
                    if (this.market.containsKey(entry.getKey())) {
                        this.market.get(entry.getKey()).setPrice(entry.getValue());
                    }
                }
            } catch (Exception e) {
                System.out.println("Error loading saved data. Starting fresh simulation profile.");
                this.user = new User("Trader1");
            }
        } else {
            this.user = new User("Trader1");
        }
    }

    // File I/O: Data Serialization
    public void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(this.user);
            
            // Map prices to flat types to ease tracking across serialization
            Map<String, Double> marketPrices = new HashMap<>();
            for (Map.Entry<String, Stock> entry : market.entrySet()) {
                marketPrices.put(entry.getKey(), entry.getValue().getPrice());
            }
            oos.writeObject(marketPrices);
        } catch (IOException e) {
            System.out.println("Error saving program data session: " + e.getMessage());
        }
    }

    public void run() {
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        while (true) {
            System.out.println("\n=============================");
            System.out.println("   STOCK TRADING SIMULATOR   ");
            System.out.println("=============================");
            System.out.println("1. View Live Market");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio Performance");
            System.out.println("5. View Transaction History");
            System.out.println("6. Save & Exit");
            System.out.print("\nEnter your choice (1-6): ");

                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1" -> displayMarket();

                    case "2" -> {
                        displayMarket();
                        System.out.print("Enter ticker to BUY: ");
                        String buyTicker = scanner.nextLine().toUpperCase().trim();
                        if (!market.containsKey(buyTicker)) {
                            System.out.println("❌ Invalid ticker symbol.");
                            break;
                        }
                        try {
                            System.out.print("How many shares of " + buyTicker + "? ");
                            String input = scanner.nextLine().trim();
                            int shares = Integer.parseInt(input);
                            if (shares <= 0) {
                                System.out.println("❌ Number of shares must be greater than 0.");
                                break;
                            }
                            user.buyStock(buyTicker, shares, market.get(buyTicker).getPrice());
                        } catch (NumberFormatException e) {
                            System.out.println("❌ Please enter a valid integer for shares.");
                        }
                    }

                    case "3" -> {
                        displayPortfolio();
                        if (user.getPortfolio().isEmpty()) break;
                        
                        System.out.print("Enter ticker to SELL: ");
                        String sellTicker = scanner.nextLine().toUpperCase().trim();
                        if (!user.getPortfolio().containsKey(sellTicker)) {
                            System.out.println("❌ You do not own this stock.");
                            break;
                        }
                        try {
                            System.out.print("How many shares of " + sellTicker + "? ");
                            String input = scanner.nextLine().trim();
                            int shares = Integer.parseInt(input);
                            if (shares <= 0) {
                                System.out.println("❌ Number of shares must be greater than 0.");
                                break;
                            }
                            user.sellStock(sellTicker, shares, market.get(sellTicker).getPrice());
                        } catch (NumberFormatException e) {
                            System.out.println("❌ Please enter a valid integer for shares.");
                        }
                    }

                    case "4" -> displayPortfolio();

                    case "5" -> displayHistory();

                    case "6" -> {
                        System.out.println("\nSaving your profile data... Goodbye!");
                        saveData();
                        return;
                    }

                    default -> System.out.println("❌ Invalid choice. Please pick an option between 1-6.");
                }
            }
        }
    }

// ==========================================
// MAIN ENTRY POINT
// ==========================================
public class Stock_Trading {
    public static void main(String[] args) {
        TradingPlatform platform = new TradingPlatform();
        platform.run();
    }
}