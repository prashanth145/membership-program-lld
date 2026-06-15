package strategy;

import model.MembershipTier;
import model.UserActivityContext;

public class OrderSpendQualificationRule  implements TierQualificationRule  {
    @Override
    public boolean isEligible(MembershipTier tier, UserActivityContext context) {
        return context.getOrderCount() >= tier.getMinOrders() && 
               context.getTotalSpend() >= tier.getMinSpend();
    }
}
