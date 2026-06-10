package model;

import java.util.Date;

/** Customer.java – maps to the CUSTOMERS table */
public class Customer {
    private int    customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String nidNumber;
    private Date   dateOfBirth;
    private Date   createdAt;
    private boolean active;

    // ── Constructors ──────────────────────────────────────────────────────
    public Customer() {}

    public Customer(String firstName, String lastName,
                    String email, String phone, String address, String nidNumber) {
        this.firstName = firstName;
        this.lastName  = lastName;
        this.email     = email;
        this.phone     = phone;
        this.address   = address;
        this.nidNumber = nidNumber;
        this.active    = true;
    }

    // ── Convenience ───────────────────────────────────────────────────────
    public String getFullName() { return firstName + " " + lastName; }

    // ── Getters & Setters ─────────────────────────────────────────────────
    public int     getCustomerId()  { return customerId;  }
    public String  getFirstName()   { return firstName;   }
    public String  getLastName()    { return lastName;    }
    public String  getEmail()       { return email;       }
    public String  getPhone()       { return phone;       }
    public String  getAddress()     { return address;     }
    public String  getNidNumber()   { return nidNumber;   }
    public Date    getDateOfBirth() { return dateOfBirth; }
    public Date    getCreatedAt()   { return createdAt;   }
    public boolean isActive()       { return active;      }

    public void setCustomerId(int v)      { customerId  = v; }
    public void setFirstName(String v)    { firstName   = v; }
    public void setLastName(String v)     { lastName    = v; }
    public void setEmail(String v)        { email       = v; }
    public void setPhone(String v)        { phone       = v; }
    public void setAddress(String v)      { address     = v; }
    public void setNidNumber(String v)    { nidNumber   = v; }
    public void setDateOfBirth(Date v)    { dateOfBirth = v; }
    public void setCreatedAt(Date v)      { createdAt   = v; }
    public void setActive(boolean v)      { active      = v; }

    @Override
    public String toString() { return getFullName() + " | " + email; }
}