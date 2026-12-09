package myproject.model.user;

import myproject.model.exception.InsufficientFundsException;
import java.math.BigDecimal;

public class User {
    private final long telegramId;
    private String username;
    private BigDecimal balance;

    public User(long telegramId, String username, BigDecimal initialBalance) {
        this.telegramId = telegramId;
        this.username = username;
        this.balance = initialBalance != null ? initialBalance : BigDecimal.ZERO;
    }

    public void deposit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма пополнения должна быть больше нуля");
        }
        this.balance = this.balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма списания должна быть больше нуля");
        }
        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException("Недостаточно средств на балансе");
        }
        this.balance = this.balance.subtract(amount);
    }

    public long getTelegramId() { return telegramId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public BigDecimal getBalance() { return balance; }
}
