package service;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import model.DurationType;
import model.MembershipPlan;
import model.MembershipTier;
import model.SubscriptionStatus;
import model.UserSubscription;

public class SubscriptionService {
    private final ConcurrentHashMap<String, UserSubscription> subscriptionDb = new ConcurrentHashMap<>();
    //plans can be moved to separate service/repository layers
    private final ConcurrentHashMap<String, MembershipPlan> planCatalog = new ConcurrentHashMap<>();
    private final TierRegistry tierRegistry;

    public SubscriptionService(TierRegistry tierRegistry) { this.tierRegistry = tierRegistry; }

    public void addPlan(MembershipPlan plan) { planCatalog.put(plan.getPlanId(), plan); }

    public UserSubscription createSubscription(String userId, String planId, String tierName) {
        //validation to check if user has already a subscription
        MembershipPlan plan = planCatalog.get(planId);
        MembershipTier floor = tierRegistry.getTierByName(tierName);

        if (plan == null || floor == null) throw new IllegalArgumentException("Invalid Plan configuration parameters");

        LocalDateTime expiry = calculateExpiry(plan.getDurationType());
        UserSubscription sub = new UserSubscription(userId, plan, floor, expiry);
        
        subscriptionDb.put(userId, sub);
        return sub;
    }

    public void upgradeTier(String userId, String targetTierName) {
       updatePurchasedTier(userId, targetTierName);
    }
     public void downgradeTier(String userId, String targetTierName) {
        updatePurchasedTier(userId, targetTierName); //add validations - should not allow purchased tire
    }



    public void cancelSubscription(String userId) {
        UserSubscription sub = subscriptionDb.get(userId);
        //should include more checks if already expired or cancelled to send appropriate response
        if (Objects.nonNull(sub)) {
            sub.cancel();
            System.out.println("User: " +  userId + " subscription cancelled");
        } else {
            //throw new RuntimeException("User doesn't have a subscription");
            System.out.println("User: "+ userId + "doesn't have any available subscription");
        }
    }

    public void printAllActiveSubscriptions() {
        subscriptionDb.forEach(((userId, sub) -> {
            if(SubscriptionStatus.ACTIVE.equals(sub.getStatus())) {
                System.out.print("User: " + userId + " - subscription plan +  tier " +  
                    sub.getMembershipPlan().getDurationType() + "_" +  sub.getEffectiveTier());
            }
        }));
    }

    public UserSubscription getSubscription(String userId) { return subscriptionDb.get(userId); }

    private LocalDateTime calculateExpiry(DurationType durationType) {
        LocalDateTime now = LocalDateTime.now();
        switch (durationType) {
            case MONTHLY:  return now.plusMonths(1);
            case QUARTERLY: return now.plusMonths(3);
            case YEARLY:    return now.plusYears(1);
            default:    throw new IllegalArgumentException("Unhandled duration type: "  + durationType );
        }
    }

    private void updatePurchasedTier(String userId, String targetTierName) {
         //input data null checks
        UserSubscription sub = subscriptionDb.get(userId);
        if (Objects.isNull(sub)) {
            throw new IllegalArgumentException("Subscription not found for userId:" + userId);
        }
        MembershipTier targetTier = tierRegistry.getTierByName(targetTierName);
        if (Objects.isNull(targetTier)) {
            throw new IllegalArgumentException("Tier not found:" + targetTierName);
        }

        sub.updatePurchasedTier(targetTier);
    }


    
}
