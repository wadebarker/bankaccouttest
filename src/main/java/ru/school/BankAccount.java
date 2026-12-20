package ru.school;

public class BankAccount {

    private final String owner;

    private long balance;

    public BankAccount(String owner, long balance) {

        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException(
                    "Owner cannot be empty"
            );
        }

        if (balance < 0) {
            throw new IllegalArgumentException(
                    "Balance cannot be negative"
            );
        }

        this.owner = owner;
        this.balance = balance;
    }

    public String getOwner() {
        return owner;
    }

    public long getBalance() {
        return balance;
    }

    public void deposit(long amount) {

        validateAmount(amount);

        balance = Math.addExact(balance, amount);
    }

    public void withdraw(long amount) {

        validateAmount(amount);

        if (amount > balance) {
            throw new IllegalStateException(
                    "Insufficient funds"
            );
        }

        balance -= amount;
    }

    public boolean hasEnoughFunds(long amount) {

        validateAmount(amount);

        return balance >= amount;
    }

    public void transfer(BankAccount target, long amount) {

        if (target == null) {
            throw new IllegalArgumentException(
                    "Target account cannot be null"
            );
        }

        if (target == this) {
            throw new IllegalArgumentException(
                    "Cannot transfer to the same account"
            );
        }

        validateAmount(amount);

        if (amount > balance) {
            throw new IllegalStateException(
                    "Insufficient funds"
            );
        }

        long targetBalance = Math.addExact(
                target.balance,
                amount
        );

        balance -= amount;

        target.balance = targetBalance;
    }

    private void validateAmount(long amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be positive"
            );
        }
    }
}
