package Model;

import java.math.BigDecimal;

public class LibraryPolicy {// quy định thư viện
    private String policyId;
    private int maxBooksPerReader;
    private int loanPeriodDays;
    private int maxRenewals;
    private int maxRenewalDays;
    private BigDecimal finePerOverdueDay;
    private boolean renewalEnabled;
    private String renewalConditions;

    public String getPolicyId() { return policyId; }
    public void setPolicyId(String policyId) { this.policyId = policyId; }
    public int getMaxBooksPerReader() { return maxBooksPerReader; }
    public void setMaxBooksPerReader(int maxBooksPerReader) { this.maxBooksPerReader = maxBooksPerReader; }
    public int getLoanPeriodDays() { return loanPeriodDays; }
    public void setLoanPeriodDays(int loanPeriodDays) { this.loanPeriodDays = loanPeriodDays; }
    public int getMaxRenewals() { return maxRenewals; }
    public void setMaxRenewals(int maxRenewals) { this.maxRenewals = maxRenewals; }
    public int getMaxRenewalDays() { return maxRenewalDays; }
    public void setMaxRenewalDays(int maxRenewalDays) { this.maxRenewalDays = maxRenewalDays; }
    public BigDecimal getFinePerOverdueDay() { return finePerOverdueDay; }
    public void setFinePerOverdueDay(BigDecimal finePerOverdueDay) { this.finePerOverdueDay = finePerOverdueDay; }
    public boolean isRenewalEnabled() { return renewalEnabled; }
    public void setRenewalEnabled(boolean renewalEnabled) { this.renewalEnabled = renewalEnabled; }
    public String getRenewalConditions() { return renewalConditions; }
    public void setRenewalConditions(String renewalConditions) { this.renewalConditions = renewalConditions; }
}