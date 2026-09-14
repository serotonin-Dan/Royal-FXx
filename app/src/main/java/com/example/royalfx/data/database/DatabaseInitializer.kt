package com.example.royalfx.data.database

import com.example.royalfx.data.dao.RoyalFxDao
import com.example.royalfx.data.model.*

object DatabaseInitializer {

    suspend fun populateInitialData(dao: RoyalFxDao) {
        // Admin User
        val admin = UserEntity(
            id = "admin_01",
            fullName = "Royal FX Administrator",
            email = "admin@royalfx.com",
            phoneNumber = "+1 (800) 769-2539",
            passwordHash = "admin123",
            role = "ADMIN",
            accountStatus = "Active",
            isDemoAccount = false,
            currency = "USD"
        )
        dao.insertUser(admin)

        // Demo Authenticated User
        val demoUser = UserEntity(
            id = "user_demo_01",
            fullName = "Alex Morgan",
            email = "alex.morgan@royalfx.com",
            phoneNumber = "+1 (415) 890-1234",
            passwordHash = "password123",
            role = "USER",
            accountStatus = "Active",
            isDemoAccount = true,
            currency = "USD"
        )
        dao.insertUser(demoUser)

        // Initialize Alex's Wallet with $10,000 for realistic demonstration
        val demoWallet = WalletEntity(
            userId = demoUser.id,
            balance = 10000.0,
            availableBalance = 10000.0,
            lockedBalance = 0.0,
            tradingBalance = 0.0,
            currency = "USD"
        )
        dao.insertOrUpdateWallet(demoWallet)

        // Seed initial transaction for Alex
        val initialTx = TransactionEntity(
            id = "TX-INIT-9021",
            userId = demoUser.id,
            type = "Adjustment",
            amount = 10000.0,
            status = "Completed",
            description = "Initial Demo Account Capital Allocation",
            referenceId = "SYS-ALLOC-001"
        )
        dao.insertTransaction(initialTx)

        // Seed welcome notification
        val welcomeNotif = NotificationEntity(
            id = "NOTIF-001",
            userId = demoUser.id,
            title = "Welcome to Royal FX",
            message = "Your trading terminal and multi-asset wallet are now active. Start exploring Forex, Crypto, Stocks, and Savings.",
            type = "SYSTEM",
            isRead = false
        )
        dao.insertNotification(welcomeNotif)

        // Forex Assets
        val forexAssets = listOf(
            AssetEntity("EUR/USD", "Euro / US Dollar", "FOREX", 1.0854, 0.0028, 0.26, 1.0890, 1.0820, 0.8, "Active"),
            AssetEntity("GBP/USD", "British Pound / US Dollar", "FOREX", 1.2980, -0.0015, -0.12, 1.3020, 1.2940, 1.1, "Active"),
            AssetEntity("USD/JPY", "US Dollar / Japanese Yen", "FOREX", 153.42, 0.65, 0.43, 154.10, 152.80, 0.9, "Active"),
            AssetEntity("USD/CHF", "US Dollar / Swiss Franc", "FOREX", 0.8845, 0.0010, 0.11, 0.8880, 0.8810, 1.0, "Active"),
            AssetEntity("AUD/USD", "Australian Dollar / US Dollar", "FOREX", 0.6540, -0.0022, -0.34, 0.6580, 0.6510, 1.2, "Active"),
            AssetEntity("USD/CAD", "US Dollar / Canadian Dollar", "FOREX", 1.3920, 0.0035, 0.25, 1.3960, 1.3880, 1.3, "Active"),
            AssetEntity("NZD/USD", "New Zealand Dollar / US Dollar", "FOREX", 0.5910, -0.0018, -0.30, 0.5950, 0.5880, 1.5, "Active"),
            AssetEntity("EUR/GBP", "Euro / British Pound", "FOREX", 0.8362, 0.0012, 0.14, 0.8390, 0.8340, 1.2, "Active"),
            AssetEntity("EUR/JPY", "Euro / Japanese Yen", "FOREX", 166.52, 0.82, 0.50, 167.10, 165.70, 1.4, "Active"),
            AssetEntity("GBP/JPY", "British Pound / Japanese Yen", "FOREX", 199.14, 0.45, 0.23, 199.80, 198.30, 1.8, "Active"),
            AssetEntity("AUD/JPY", "Australian Dollar / Japanese Yen", "FOREX", 100.34, -0.22, -0.22, 100.90, 99.80, 1.6, "Active"),
            AssetEntity("USD/NGN", "US Dollar / Nigerian Naira", "FOREX", 1645.50, 12.50, 0.77, 1660.00, 1630.00, 4.5, "Active")
        )
        dao.insertAssets(forexAssets)

        // Crypto Assets
        val cryptoAssets = listOf(
            AssetEntity("BTC", "Bitcoin", "CRYPTO", 91450.00, 2140.00, 2.40, 92300.00, 89100.00, 2.0, "Active"),
            AssetEntity("ETH", "Ethereum", "CRYPTO", 3340.20, 100.20, 3.10, 3390.00, 3210.00, 1.5, "Active"),
            AssetEntity("USDT", "Tether USD", "CRYPTO", 1.00, 0.00, 0.00, 1.001, 0.999, 0.1, "Active"),
            AssetEntity("BNB", "BNB Chain", "CRYPTO", 640.50, 11.30, 1.80, 649.00, 628.00, 0.8, "Active"),
            AssetEntity("SOL", "Solana", "CRYPTO", 218.40, 11.60, 5.60, 224.00, 205.00, 0.5, "Active"),
            AssetEntity("XRP", "XRP Ledger", "CRYPTO", 1.12, 0.086, 8.40, 1.18, 1.02, 0.2, "Active"),
            AssetEntity("ADA", "Cardano", "CRYPTO", 0.74, 0.030, 4.20, 0.78, 0.70, 0.2, "Active"),
            AssetEntity("DOGE", "Dogecoin", "CRYPTO", 0.38, 0.022, 6.10, 0.41, 0.35, 0.3, "Active"),
            AssetEntity("AVAX", "Avalanche", "CRYPTO", 36.20, 1.02, 2.90, 37.50, 34.80, 0.4, "Active"),
            AssetEntity("DOT", "Polkadot", "CRYPTO", 8.90, 0.13, 1.50, 9.20, 8.60, 0.3, "Active"),
            AssetEntity("LINK", "Chainlink", "CRYPTO", 17.80, 0.65, 3.80, 18.30, 16.90, 0.4, "Active"),
            AssetEntity("TRX", "TRON", "CRYPTO", 0.20, 0.0018, 0.90, 0.21, 0.19, 0.1, "Active"),
            AssetEntity("LTC", "Litecoin", "CRYPTO", 94.50, 1.94, 2.10, 96.80, 91.20, 0.5, "Active"),
            AssetEntity("BCH", "Bitcoin Cash", "CRYPTO", 512.00, 7.10, 1.40, 524.00, 498.00, 1.2, "Active"),
            AssetEntity("ATOM", "Cosmos", "CRYPTO", 7.80, 0.06, 0.80, 8.10, 7.50, 0.3, "Active"),
            AssetEntity("ETC", "Ethereum Classic", "CRYPTO", 28.40, 0.47, 1.70, 29.30, 27.50, 0.4, "Active"),
            AssetEntity("XLM", "Stellar Lumens", "CRYPTO", 0.26, 0.013, 5.20, 0.28, 0.24, 0.2, "Active"),
            AssetEntity("NEAR", "NEAR Protocol", "CRYPTO", 6.90, 0.30, 4.50, 7.20, 6.40, 0.3, "Active"),
            AssetEntity("UNI", "Uniswap", "CRYPTO", 11.30, 0.33, 3.00, 11.80, 10.80, 0.4, "Active"),
            AssetEntity("APT", "Aptos", "CRYPTO", 12.40, 0.57, 4.80, 12.90, 11.60, 0.4, "Active")
        )
        dao.insertAssets(cryptoAssets)

        // Stocks
        val stockAssets = listOf(
            AssetEntity("AAPL", "Apple Inc.", "STOCKS", 228.50, 2.70, 1.20, 230.10, 225.40, 0.05, "Active"),
            AssetEntity("MSFT", "Microsoft Corp.", "STOCKS", 425.20, 3.80, 0.90, 428.00, 420.50, 0.08, "Active"),
            AssetEntity("GOOGL", "Alphabet Inc.", "STOCKS", 178.60, 2.64, 1.50, 180.40, 175.20, 0.06, "Active"),
            AssetEntity("AMZN", "Amazon.com Inc.", "STOCKS", 204.80, 4.22, 2.10, 206.90, 199.80, 0.07, "Active"),
            AssetEntity("NVDA", "NVIDIA Corp.", "STOCKS", 142.30, 5.86, 4.30, 144.50, 136.20, 0.05, "Active"),
            AssetEntity("TSLA", "Tesla Inc.", "STOCKS", 320.10, -5.87, -1.80, 328.50, 314.20, 0.12, "Active"),
            AssetEntity("META", "Meta Platforms Inc.", "STOCKS", 585.00, 13.70, 2.40, 592.00, 570.00, 0.15, "Active"),
            AssetEntity("JPM", "JPMorgan Chase & Co.", "STOCKS", 240.60, 1.91, 0.80, 242.80, 237.50, 0.08, "Active"),
            AssetEntity("BRK.B", "Berkshire Hathaway Inc.", "STOCKS", 468.20, 1.87, 0.40, 471.00, 464.50, 0.10, "Active"),
            AssetEntity("V", "Visa Inc.", "STOCKS", 312.40, 1.86, 0.60, 314.90, 309.20, 0.07, "Active")
        )
        dao.insertAssets(stockAssets)

        // Savings Plans
        val savingsPlans = listOf(
            SavingsPlanEntity(
                id = "PLAN-STARTER",
                name = "Starter Plan",
                demonstrationRate = 30.0,
                minAmount = 100.0,
                maxAmount = 1000.0,
                durationDays = 7,
                description = "Short-term automated market yield pool designed for active retail compounding."
            ),
            SavingsPlanEntity(
                id = "PLAN-GROWTH",
                name = "Growth Plan",
                demonstrationRate = 40.0,
                minAmount = 1000.0,
                maxAmount = 5000.0,
                durationDays = 14,
                description = "Bi-weekly multi-asset liquidity vault with accelerated performance distribution."
            ),
            SavingsPlanEntity(
                id = "PLAN-PREMIUM",
                name = "Premium Plan",
                demonstrationRate = 50.0,
                minAmount = 5000.0,
                maxAmount = 15000.0,
                durationDays = 30,
                description = "Monthly prime liquidity strategy allocating cross-market arbitrage opportunities."
            ),
            SavingsPlanEntity(
                id = "PLAN-ADVANCED",
                name = "Advanced Plan",
                demonstrationRate = 60.0,
                minAmount = 15000.0,
                maxAmount = 50000.0,
                durationDays = 60,
                description = "Quarterly algorithmic hedging pool with structured capital protection parameters."
            ),
            SavingsPlanEntity(
                id = "PLAN-ROYAL",
                name = "Royal Plan",
                demonstrationRate = 70.0,
                minAmount = 50000.0,
                maxAmount = 200000.0,
                durationDays = 90,
                description = "Flagship VIP institutional treasury yield with dedicated portfolio risk management."
            )
        )
        dao.insertSavingsPlans(savingsPlans)

        // Payment Methods
        val paymentMethods = listOf(
            PaymentMethodEntity(
                id = "PM-BANK",
                name = "Bank Wire Transfer",
                category = "Bank Transfer",
                description = "Direct SEPA / SWIFT institutional banking clearance.",
                instructions = "Wire funds to Royal FX Treasury IBAN: GB29ROYAL998877665544, BIC: ROYAFXGB. Quote your registered Account ID in the payment reference.",
                referenceInfo = "Account Name: Royal FX Clearing Ltd / IBAN: GB29ROYAL998877665544",
                status = "Active"
            ),
            PaymentMethodEntity(
                id = "PM-CRYPTO",
                name = "Crypto Transfer (USDT / BTC)",
                category = "Crypto",
                description = "Instant blockchain liquidity settlement on TRC20 and Bitcoin.",
                instructions = "Send USDT (TRC20 network) to: TROYALFX998877665544332211AABBCC or BTC to: bc1qroyalfx009988776655443322. Verify network before sending.",
                referenceInfo = "TRC20: TROYALFX998877665544332211AABBCC",
                status = "Active"
            ),
            PaymentMethodEntity(
                id = "PM-CARD",
                name = "Debit / Credit Card",
                category = "Card",
                description = "Instant simulated card payment processing for quick terminal margin.",
                instructions = "Supports Visa, Mastercard, and American Express. Enter card billing details for immediate balance credit.",
                referenceInfo = "Simulated 3DS Verified Gateway",
                status = "Active"
            ),
            PaymentMethodEntity(
                id = "PM-MOBILE",
                name = "Instant Mobile Pay",
                category = "Mobile Payment",
                description = "Fast regional mobile wallet settlement with immediate confirmation.",
                instructions = "Initiate payment via mobile app to Till / Merchant ID RFX-8800. Input your reference code.",
                referenceInfo = "Merchant Code: RFX-8800",
                status = "Active"
            ),
            PaymentMethodEntity(
                id = "PM-INTL",
                name = "International Swift Wire",
                category = "Wire",
                description = "High-limit corporate clearing for multi-currency transfers.",
                instructions = "Routing swift code: RFXINTUS33. Clearing intermediary: Royal FX Global Custody NY.",
                referenceInfo = "Swift: RFXINTUS33 / Ref: High-Limit Custody",
                status = "Active"
            )
        )
        dao.insertPaymentMethods(paymentMethods)

        // Seed initial watchlist for Alex
        dao.insertWatchlistItem(WatchlistEntity(demoUser.id, "EUR/USD"))
        dao.insertWatchlistItem(WatchlistEntity(demoUser.id, "BTC"))
        dao.insertWatchlistItem(WatchlistEntity(demoUser.id, "NVDA"))

        // Seed initial admin audit log
        val initialLog = AdminAuditLogEntity(
            id = "LOG-001",
            adminEmail = "admin@royalfx.com",
            action = "Platform Initialized",
            targetUserId = null,
            referenceId = "SYS-SETUP",
            details = "Royal FX trading engine, asset database, and payment gateways deployed successfully."
        )
        dao.insertAuditLog(initialLog)
    }
}
