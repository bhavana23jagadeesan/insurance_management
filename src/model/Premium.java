package model;

import java.sql.Date;

public class Premium {
    private int id;
    private int customerPolicyId;
    private double amount;
    private Date paymentDate;

    public Premium(int id, int customerPolicyId, double amount, Date paymentDate) {
        this.id = id;
        this.customerPolicyId = customerPolicyId;
        this.amount = amount;
        this.paymentDate = paymentDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerPolicyId() { return customerPolicyId; }
    public void setCustomerPolicyId(int customerPolicyId) { this.customerPolicyId = customerPolicyId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public Date getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Date paymentDate) { this.paymentDate = paymentDate; }
}
