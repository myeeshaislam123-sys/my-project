package model;

import java.util.Date;

/** Account.java – maps to the ACCOUNTS table */
public class Account {
    private int    accountId;
    private String accountNumber;
    private int    customerId;
    private String customerName;   // denormalized for display only
    private String accountType;    // SAVINGS / CURRENT / FIXED
    private double balance;
    private double interestRate;
    private String status;         // ACTIVE / FROZEN / CLOSED
    private Date   openedDate;
    private Date   lastTxnDate;

    // ── Constructors ──────────────────────────────────────────────────────
    public Account() {}

    public Account(String accountNumber, int customerId,
                   String accountType, double balance) {
        this.accountNumber = accountNumber;
        this.customerId    = customerId;
        this.accountType   = accountType;
        this.balance       = balance;
        this.status        = "ACTIVE";
    }

    // ── Getters & Setters ─────────────────────────────────────────────────
    public int    getAccountId()     { return accountId;     }
    public String getAccountNumber() { return accountNumber; }
    public int    getCustomerId()    { return customerId;    }
    public String getCustomerName()  { return customerName;  }
    public String getAccountType()   { return accountType;   }
    public double getBalance()       { return balance;       }
    public double getInterestRate()  { return interestRate;  }
    public String getStatus()        { return status;        }
    public Date   getOpenedDate()    { return openedDate;    }
    public Date   getLastTxnDate()   { return lastTxnDate;   }

    public void setAccountId(int v)       { accountId     = v; }
    public void setAccountNumber(String v){ accountNumber  = v; }
    public void setCustomerId(int v)      { customerId    = v; }
    public void setCustomerName(String v) { customerName  = v; }
    public void setAccountType(String v)  { accountType   = v; }
    public void setBalance(double v)      { balance       = v; }
    public void setInterestRate(double v) { interestRate  = v; }
    public void setStatus(String v)       { status        = v; }
    public void setOpenedDate(Date v)     { openedDate    = v; }
    public void setLastTxnDate(Date v)    { lastTxnDate   = v; }

    @Override
    public String toString() {
        return accountNumber + " | " + accountType + " | BDT " +
               String.format("%,.2f", balance);
    }
}