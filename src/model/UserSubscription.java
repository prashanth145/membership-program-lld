package model;
import java.time.LocalDateTime;

public class UserSubscription {
    private final String userId;
    private final MembershipPlan plan;
    private volatile MembershipTier purchasedTierFloor; 
    private volatile MembershipTier systemEarnedTier;
    private final LocalDateTime expiresAt;
    private volatile SubscriptionStatus status = SubscriptionStatus.ACTIVE;    
   
    public UserSubscription(String userId, MembershipPlan plan, MembershipTier purchasedTierFloor, LocalDateTime expiresAt) {
        this.userId = userId;
        this.plan = plan;
        this.purchasedTierFloor = purchasedTierFloor;
        this.systemEarnedTier = purchasedTierFloor; 
        this.expiresAt = expiresAt;
    }

    public MembershipTier getEffectiveTier() {
        if (systemEarnedTier.getRank() > purchasedTierFloor.getRank()) {
            return systemEarnedTier;
        }
        return purchasedTierFloor;
    }

    public MembershipPlan getMembershipPlan() {
        return plan;
    }

    public void updateSystemEarnedTier(MembershipTier nextTier) {    
        this.systemEarnedTier = nextTier;
    }

    public void updatePurchasedTier(MembershipTier newTier) {
        this.purchasedTierFloor = newTier;
    }

    public MembershipTier getPurchasedTierFloor() {
        return purchasedTierFloor;
    }

    public MembershipTier getSystemEarnedTier() {
        return systemEarnedTier; 
    } 

    public String getUserId() { return userId; }

    public void cancel() {
        status = SubscriptionStatus.CANCELLED;    
    }

    public boolean isExpired() {
       return LocalDateTime.now().isAfter(expiresAt);
    }
    //cron or scheduler job to update status
    public SubscriptionStatus getStatus() {
        if (status == SubscriptionStatus.CANCELLED) {
            return SubscriptionStatus.CANCELLED;
        }
        return isExpired()
                ? SubscriptionStatus.EXPIRED
                : SubscriptionStatus.ACTIVE;
    }
    
}
