package oop;

public class BankAccount {
  private double balance;

  public double getBalance() {
    return balance;
  }

  public void addBalance(double amount) {
    if (amount > 0) {
      balance += amount;
    } else throw new RuntimeException("Сумма зачисления должна быть больше нуля");
  }
}
