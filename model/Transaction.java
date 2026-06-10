package model;

import java.util.Date;

/** Transaction.java – maps to the TRANSACTIONS table */
public class Transaction {
    private int    txnId;
    private int    accountId;
    private String accountNumber;   // for display
    private String txnType;         // DEPOSIT / WITHDRAWAL / TRANSFER_IN / TRANSFER_OUT
    private double amount;
    private double balanceAfter;
    private String description;
    private String referenceNo;
    private int    processedBy;
    private String processedByName; // for display
    private Date   txnDate;

    // ── Constructors ──────────────────────────────────────────────────────
    public Transaction() {}

    public Transaction(int accountId, String txnType, double amount,
                       double balanceAfter, String description,
                       String referenceNo, int processedBy) {
        this.accountId   = accountId;
        this.txnType     = txnType;
        this.amount      = amount;
        this.balanceAfter= balanceAfter;
        this.description = description;
        this.referenceNo = referenceNo;
        this.processedBy = processedBy;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────
    public int    getTxnId()           { return txnId;           }
    public int    getAccountId()       { return accountId;       }
    public String getAccountNumber()   { return accountNumber;   }
    public String getTxnType()         { return txnType;         }
    public double getAmount()          { return amount;          }
    public double getBalanceAfter()    { return balanceAfter;    }
    public String getDescription()     { return description;     }
    public String getReferenceNo()     { return referenceNo;     }
    public int    getProcessedBy()     { return processedBy;     }
    public String getProcessedByName() { return processedByName; }
    public Date   getTxnDate()         { return txnDate;         }

    public void setTxnId(int v)            { txnId           = v; }
    public void setAccountId(int v)        { accountId       = v; }
    public void setAccountNumber(String v) { accountNumber   = v; }
    public void setTxnType(String v)       { txnType         = v; }
    public void setAmount(double v)        { amount          = v; }
    public void setBalanceAfter(double v)  { balanceAfter    = v; }
    public void setDescription(String v)   { description     = v; }
    public void setReferenceNo(String v)   { referenceNo     = v; }
    public void setProcessedBy(int v)      { processedBy     = v; }
    public void setProcessedByName(String v){ processedByName = v; }
    public void setTxnDate(Date v)         { txnDate         = v; }
}