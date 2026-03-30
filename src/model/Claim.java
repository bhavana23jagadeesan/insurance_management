package model;

import java.sql.Date;

public class Claim {
    private int id;
    private int customerPolicyId;
    private double claimAmount;
    private String status;
    private Date claimDate;

    public Claim(int id, int customerPolicyId, double claimAmount, String status, Date claimDate) {
        this.id = id;
        this.customerPolicyId = customerPolicyId;
        this.claimAmount = claimAmount;
        this.status = status;
        this.claimDate = claimDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerPolicyId() { return customerPolicyId; }
    public void setCustomerPolicyId(int customerPolicyId) { this.customerPolicyId = customerPolicyId; }

    public double getClaimAmount() { return claimAmount; }
    public void setClaimAmount(double claimAmount) { this.claimAmount = claimAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getClaimDate() { return claimDate; }
    public void setClaimDate(Date claimDate) { this.claimDate = claimDate; }

    @Override
    public String toString() {
        return "Claim [ID=" + id + ", CustPolicyID=" + customerPolicyId + ", Amount=" + claimAmount + 
               ", Status=" + status + ", Date=" + claimDate + "]";
    }
}
