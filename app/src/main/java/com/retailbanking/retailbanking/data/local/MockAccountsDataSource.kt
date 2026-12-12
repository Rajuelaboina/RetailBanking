package com.retailbanking.retailbanking.data.local

import com.retailbanking.retailbanking.domain.model.AccountType
import com.retailbanking.retailbanking.domain.model.BankAccount
import com.retailbanking.retailbanking.domain.model.MockTransaction
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

class MockAccountsDataSource {

    fun getMockAccounts(): List<BankAccount> = listOf(
        BankAccount(
            id = "acc_current_1234",
            type = AccountType.CURRENT,
            title = "Current Account",
            maskedNumber = "**** 1234",
            sortCode = "20-45-18",
            balanceGbp = 5250.00,
            formattedBalance = formatGbp(5250.00),
            termsSummary = "0% Arranged Overdraft up to £500 • Instant Faster Payments",
            recentTransactions = listOf(
                MockTransaction(
                    id = "tx_1",
                    merchant = "Waitrose & Partners",
                    category = "Groceries",
                    dateLabel = "Today, 09:42",
                    amountGbp = -46.80,
                    formattedAmount = "-£46.80",
                    isCredit = false,
                ),
                MockTransaction(
                    id = "tx_2",
                    merchant = "TfL Contactless",
                    category = "Transport",
                    dateLabel = "Yesterday",
                    amountGbp = -8.90,
                    formattedAmount = "-£8.90",
                    isCredit = false,
                ),
                MockTransaction(
                    id = "tx_3",
                    merchant = "Monthly Salary Credit",
                    category = "Income",
                    dateLabel = "28 Nov",
                    amountGbp = 3650.00,
                    formattedAmount = "+£3,650.00",
                    isCredit = true,
                ),
                MockTransaction(
                    id = "tx_4",
                    merchant = "Thames Water Direct Debit",
                    category = "Utilities",
                    dateLabel = "25 Nov",
                    amountGbp = -42.50,
                    formattedAmount = "-£42.50",
                    isCredit = false,
                ),
            ),
        ),
        BankAccount(
            id = "acc_savings_5678",
            type = AccountType.SAVINGS,
            title = "Savings Account",
            maskedNumber = "**** 5678",
            sortCode = "20-45-18",
            balanceGbp = 12750.00,
            formattedBalance = formatGbp(12750.00),
            termsSummary = "4.25% AER Variable • Easy Access Saver",
            recentTransactions = listOf(
                MockTransaction(
                    id = "tx_5",
                    merchant = "Monthly Interest Paid",
                    category = "Interest",
                    dateLabel = "01 Dec",
                    amountGbp = 44.18,
                    formattedAmount = "+£44.18",
                    isCredit = true,
                ),
                MockTransaction(
                    id = "tx_6",
                    merchant = "Transfer from Current Account",
                    category = "Savings",
                    dateLabel = "29 Nov",
                    amountGbp = 500.00,
                    formattedAmount = "+£500.00",
                    isCredit = true,
                ),
            ),
        ),
        BankAccount(
            id = "acc_credit_9012",
            type = AccountType.CREDIT_CARD,
            title = "Credit Card",
            maskedNumber = "**** 9012",
            sortCode = "Limit £5,000",
            balanceGbp = 1200.00,
            formattedBalance = formatGbp(1200.00),
            termsSummary = "22.9% APR Representative • Auto Direct Debit Active",
            recentTransactions = listOf(
                MockTransaction(
                    id = "tx_7",
                    merchant = "British Airways",
                    category = "Travel",
                    dateLabel = "03 Dec",
                    amountGbp = -284.00,
                    formattedAmount = "-£284.00",
                    isCredit = false,
                ),
                MockTransaction(
                    id = "tx_8",
                    merchant = "Apple Store Covent Garden",
                    category = "Shopping",
                    dateLabel = "30 Nov",
                    amountGbp = -129.00,
                    formattedAmount = "-£129.00",
                    isCredit = false,
                ),
                MockTransaction(
                    id = "tx_9",
                    merchant = "Direct Debit Repayment",
                    category = "Repayment",
                    dateLabel = "20 Nov",
                    amountGbp = 413.00,
                    formattedAmount = "+£413.00",
                    isCredit = true,
                ),
            ),
        ),
    )

    companion object {
        fun formatGbp(amount: Double): String {
            val formatter = NumberFormat.getCurrencyInstance(Locale.UK).apply {
                currency = Currency.getInstance("GBP")
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }
            return formatter.format(amount)
        }
    }
}
