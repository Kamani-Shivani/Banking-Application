// Banking Application

import java.util.*;

interface BankOps {
    void deposit(double amt);
    void withdraw(double amt);
    void checkBalance();
}
abstract class Account implements BankOps {
    private int accNo;
    private String password;
    protected double balance;
    protected CreditCard card; // Link credit card to account

    Account(int accNo, String password, double balance) {
        this.accNo = accNo;
        this.password = password;
        this.balance = balance;
    }
    int getAccNo() {
        return accNo;
    }
    public void checkBalance() {
        System.out.println("Balance amount is :" + balance);
        if (card != null) {
            card.showCardDetails();
        }
    }
    boolean login(String password) {
        return password.equals(this.password);
    }
    void changePassword(String password) {
        if (isValidPassword(password)) {
            this.password = password;
            System.out.println("Password successfully changed.");
        } else {
            System.out.println("Password does not meet strength requirements!");
        }
    }
    // Password strength validation
    static boolean isValidPassword(String password) {
        if (password.length() < 8) return false;
        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecial = true;
        }
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }
    void applyForCreditCard() {
        if (card == null) {
            card = new CreditCard(this);
            System.out.println("Credit Card issued successfully!");
            card.showCardDetails();
        } else {
            System.out.println("You already have a credit card.");
        }
    }
    void useCreditCard(double amount) {
        if (card != null) {
            card.makePurchase(amount);
        } else {
            System.out.println("No credit card linked to this account.");
        }
    }
    void repayCreditCard(double amount) {
        if (card != null) {
            card.repay(amount);
        } else {
            System.out.println("No credit card linked to this account.");
        }
    }
}
class savingAccount extends Account {
    savingAccount(int accNo, String password, double balance) {
        super(accNo, password, balance);
    }
    public void deposit(double amt) {
        balance += amt;
        System.out.println("Amount successfully deposited :" + amt);
    }
    public void withdraw(double amt) {
        if (amt <= balance) {
            balance -= amt;
            System.out.println("Amount withdrawn: " + amt);
        } else {
            System.out.println("Insufficient Funds");
        }
    }
}
class currentAccount extends Account {
    private double creditLimit = 20000;
    private double borrowedAmount = 0;

    currentAccount(int accNo, String password, double balance) {
        super(accNo, password, balance);
    }
    public void deposit(double amt) {
        if (borrowedAmount > 0) {
            double repayment = Math.min(amt, borrowedAmount);
            borrowedAmount -= repayment;
            amt -= repayment;
            System.out.println("Repayment of borrowed amount: " + repayment);
        }
        balance += amt;
        System.out.println("Amount successfully deposited :" + amt);
    }
    public void withdraw(double amt) {
        if (amt <= balance) {
            balance -= amt;
            System.out.println("Amount withdrawn: " + amt);
        } else if (amt <= balance + (creditLimit - borrowedAmount)) {
            double overdraft = amt - balance;
            balance = 0;
            borrowedAmount += overdraft;
            System.out.println("Overdraft used: " + overdraft);
        } else {
            System.out.println("Withdrawal exceeds credit limit!");
        }
    }
    public void checkBalance() {
        super.checkBalance();
        System.out.println("Borrowed amount: " + borrowedAmount + " (Credit limit: " + creditLimit + ")");
    }
}

// Credit Card Class
class CreditCard {
    private static int cardCounter = 1000;
    private String cardNumber;
    private int cvv;
    private String expiry;
    private double creditLimit = 50000;
    private double outstanding = 0;
    private Account linkedAccount;

    CreditCard(Account acc) {
        this.linkedAccount = acc;
        this.cardNumber = "CC" + (++cardCounter);
        this.cvv = new Random().nextInt(900) + 100;
        this.expiry = "12/30"; // fixed expiry for demo
    }

    void showCardDetails() {
        System.out.println("Credit Card Number: " + cardNumber);
        System.out.println("CVV: " + cvv);
        System.out.println("Expiry: " + expiry);
        System.out.println("Credit Limit: " + creditLimit);
        System.out.println("Outstanding Balance: " + outstanding);
    }

    void makePurchase(double amount) {
        if (outstanding + amount <= creditLimit) {
            outstanding += amount;
            System.out.println("Purchase of " + amount + " successful. Outstanding: " + outstanding);
        } else {
            System.out.println("Purchase exceeds credit limit!");
        }
    }
    void repay(double amount) {
        if (amount <= outstanding) {
            outstanding -= amount;
            System.out.println("Repayment of " + amount + " successful. Outstanding: " + outstanding);
        } else {
            System.out.println("Repayment exceeds outstanding balance!");
        }
    }
}

class Bank {
    static ArrayList<Account> account = new ArrayList<>();
    static Account find(int accNo) {
        for (Account i : account) {
            if (i.getAccNo() == accNo)
                return i;
        }
        return null;
    }
    static int generateCaptcha() {
        return 1000 + new Random().nextInt(9000);
    }
}
class sru_training {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("1. Existing User");
            System.out.println("2. New User");
            System.out.println("3. Exit");
            System.out.println("Choice :");
            int ch = sc.nextInt();
            if (ch == 3) break;
            // ================= NEW USER =================
            if (ch == 2) {
                System.out.println("Enter your Account number");
                int accNo = sc.nextInt();
                if (Bank.find(accNo) != null) {
                    System.out.println("Account Exists");
                    continue;
                }
                sc.nextLine();  // clear buffer
                System.out.println("Create your Password");
                String password = sc.nextLine();
                System.out.println("Re-Enter Password");
                String repassword = sc.nextLine();
                if (!password.equals(repassword)) {
                    System.out.println("Password Mismatch");
                    continue;
                }
                if (!Account.isValidPassword(password)) {
                    System.out.println("Password does not meet strength requirements!");
                    continue;
                }
                System.out.println("Initial Balance");
                double balance = sc.nextDouble();
                System.out.println("1.Savings Account");
                System.out.println("2.Current Account");
                int type = sc.nextInt();
                Account acc = null;
                if (type == 1) {
                    acc = new savingAccount(accNo, password, balance);
                } else if (type == 2) {
                    acc = new currentAccount(accNo, password, balance);
                } else {
                    System.out.println("Invalid Account Type");
                    continue;
                }
                Bank.account.add(acc);
                System.out.println("Account created successfully");
            }
            // ================= EXISTING USER =================
            if (ch == 1) {
                System.out.println("Enter Account Number: ");
                int accNo = sc.nextInt();
                Account acc = Bank.find(accNo);
                if (acc == null) {
                    System.out.println("Account not found");
                    continue;
                }
                sc.nextLine(); // clear buffer
                System.out.println("Enter password: ");
                String password = sc.nextLine();
                int captcha = Bank.generateCaptcha();
                System.out.println("Enter the captcha: " + captcha);
                int cap = sc.nextInt();
                if (cap != captcha) {
                    System.out.println("Captcha Invalid");
                    continue;
                }
                if (!acc.login(password)) {
                    System.out.println("Password is invalid");
                    continue;
                }
                System.out.println("Login Successful");
                while (true) {
                    System.out.println("1.Deposit");
                    System.out.println("2.Withdraw");
                    System.out.println("3.Display Balance");
                    System.out.println("4.Transfer");
                    System.out.println("5.Password Change");
                    System.out.println("6.Apply for Credit Card");
                    System.out.println("7.Use Credit Card");
                    System.out.println("8.Repay Credit Card");
                    System.out.println("9.Exit");
                    int op = sc.nextInt();
                    if (op == 9) break;
                    switch (op) {
                        case 1 -> {
                            System.out.println("Enter deposit Amount: ");
                            acc.deposit(sc.nextDouble());
                        }
                        case 2 -> {
                            System.out.println("Enter withdraw amount: ");
                            acc.withdraw(sc.nextDouble());
                        }
                        case 3 -> acc.checkBalance();
                        case 4 -> {
                            System.out.println("Enter target account: ");
                            Account t = Bank.find(sc.nextInt());
                            if (t == null) {
                                System.out.println("Target account is not found");
                                break;
                            }
                            System.out.println("Enter Amount to transfer: ");
                            double amount = sc.nextDouble();
                            if (amount <= acc.balance) {
                                acc.withdraw(amount);
                                t.deposit(amount);
                                System.out.println("Transfer Successful!");
                            } else {
                                System.out.println("Insufficient Balance!");
                            }
                        }
                        case 5 -> {
                            sc.nextLine();
                            System.out.println("Enter the new password: ");
                            String pass = sc.nextLine();
                            acc.changePassword(pass);
                        }
                        case 6 -> acc.applyForCreditCard();
                        case 7 -> {
                            System.out.println("Enter purchase amount: ");
                            acc.useCreditCard(sc.nextDouble());
                        }
                        case 8 -> {
                            System.out.println("Enter repayment amount: ");
                            acc.repayCreditCard(sc.nextDouble());
                        }
                        default -> System.out.println("Invalid Option");
                    }
                }
            }
        }
        sc.close();
    }
}