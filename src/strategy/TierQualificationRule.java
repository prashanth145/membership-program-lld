package strategy;

import model.MembershipTier;
import model.UserActivityContext;

public interface TierQualificationRule {
    boolean isEligible(MembershipTier tier, UserActivityContext context);
}


