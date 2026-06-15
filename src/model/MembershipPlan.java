package model;

public class MembershipPlan {
    private final String planId;
    private final DurationType durationType;
    private final double basePrice;

    public MembershipPlan(String planId, DurationType durationType, double basePrice) {
        this.planId = planId;
        this.durationType = durationType;
        this.basePrice = basePrice;
    }
    public String getPlanId() { return planId; }
    public DurationType getDurationType() { return durationType; }
}
