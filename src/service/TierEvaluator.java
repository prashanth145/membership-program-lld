package service;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import model.MembershipTier;
import model.UserActivityContext;
import strategy.TierQualificationRule;


public class TierEvaluator {
    private final List<TierQualificationRule> rules = new CopyOnWriteArrayList<>();

    //this can be implemented even better by wrapping rules inside strategies with proper 
    //and or or operations between rules and stategy can be configured 
    public void addRule(TierQualificationRule rule) { rules.add(rule); }

    public boolean evaluate(MembershipTier tier, UserActivityContext context) {
        for (TierQualificationRule strategy : rules) {
            if (strategy.isEligible(tier, context)) return true; // OR logic across configurations
        }
        return false;
    }    
}