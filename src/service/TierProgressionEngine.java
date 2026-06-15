package service;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import model.MembershipTier;
import model.UserActivityContext;
import model.UserSubscription;

public class TierProgressionEngine {
    private final SubscriptionService subService;
    private final TierRegistry tierRegistry;
    private final TierEvaluator evaluator;
    private final ConcurrentHashMap<String, Set<String>> userCohorts = new ConcurrentHashMap<>();

    public TierProgressionEngine(SubscriptionService subService, TierRegistry tierRegistry, 
        TierEvaluator evaluator) {
        this.subService = subService;
        this.tierRegistry = tierRegistry;
        this.evaluator = evaluator;
    }

    public void assignUserToCohort(String userId, String cohort) {
        userCohorts.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet()).add(cohort);
    }

    public void evaluateAndApplyProgression(String userId, int orders, double spend) {
        UserSubscription sub = subService.getSubscription(userId);
        if (sub == null) return;

        Set<String> cohorts = userCohorts.getOrDefault(userId, Collections.emptySet());
        UserActivityContext context = new UserActivityContext(orders, spend, cohorts);
        
        List<MembershipTier> registeredTiers = tierRegistry.getAllTiersAscending();
        MembershipTier targetTier = registeredTiers.get(0);

        // Iterate backwards from the highest rank downwards to find maximum eligibility match
        for (int i = registeredTiers.size() - 1; i >= 0; i--) {
            MembershipTier potentialTier = registeredTiers.get(i);
            if (evaluator.evaluate(potentialTier, context)) {
                targetTier = potentialTier;
                break;
            }
        }
        sub.updateSystemEarnedTier(targetTier);
    }
}