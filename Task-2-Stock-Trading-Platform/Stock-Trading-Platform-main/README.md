# Stock Trading Platform - GUI Version

A Java Swing desktop application that simulates a basic stock trading environment.

## Requirements covered
- Market data display for sample stocks.
- Buy and sell operations with quantity and balance validation.
- User registration and login.
- Portfolio holdings, average purchase cost and current value.
- Transaction history with date and time.
- Portfolio performance snapshots over time.
- File persistence using Java object serialization.

## Technologies
- Java
- Java Swing (GUI)
- OOP: User, Stock, Holding, Transaction, PerformanceSnapshot, AppData
- Collections: Map, LinkedHashMap, ArrayList
- File handling: ObjectInputStream and ObjectOutputStream

## Run
1. Install JDK.
2. Open a terminal in this folder.
3. Compile: `javac StockTradingPlatformGUI.java`
4. Run: `java StockTradingPlatformGUI`

The file `stock_trading_data.ser` is created in the working directory and stores users, sample market prices, portfolios, transactions and performance snapshots.

## First use
Choose Create Account, enter a username and password, then log in. A new account starts with Rs. 100,000 simulated cash.

## Important
This is an educational simulation. Prices are sample values with randomly simulated movements. It does not connect to a real stock exchange or broker. The simple local demo login is not suitable for production security; passwords are stored as part of a local serialized file.
