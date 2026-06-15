package strategy;

import model.MembershipTier;
import model.UserActivityContext;

public class CohortQualificationRule implements TierQualificationRule {
    @Override
    public boolean isEligible(MembershipTier tier, UserActivityContext context) {
        String targetCohort = tier.getTargetCohort();
        return targetCohort != null && context.getCohorts().contains(targetCohort);
    }
}