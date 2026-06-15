package model;

import java.util.Collections;
import java.util.Set;

public class MembershipTier {
    private final String tierName;
    private final int rank; // Higher means premium status (Silver=1, Gold=2, Plat=3)
    private final int minOrders;
    private final double minSpend;
    private final String targetCohort;
    private final Set<BenefitType> benefits;

    public MembershipTier(String tierName, int rank, int minOrders, double minSpend, 
        String targetCohort, Set<BenefitType> benefits) {
        this.tierName = tierName;
        this.rank = rank;
        this.minOrders = minOrders;
        this.minSpend = minSpend;
        this.targetCohort = targetCohort;
        this.benefits = Collections.unmodifiableSet(benefits);
    }

    public String getTierName() { return tierName; }
    public int getRank() { return rank; }
    public int getMinOrders() { return minOrders; }
    public double getMinSpend() { return minSpend; }
    public String getTargetCohort() { return targetCohort; }
    public Set<BenefitType> getBenefits() { return benefits; }
}
