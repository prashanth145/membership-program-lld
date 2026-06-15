import java.util.Set;

import model.BenefitType;
import model.DurationType;
import model.MembershipPlan;
import model.MembershipTier;
import model.UserSubscription;
import service.SubscriptionService;
import service.TierEvaluator;
import service.TierProgressionEngine;
import service.TierRegistry;
import strategy.CohortQualificationRule;
import strategy.OrderSpendQualificationRule;

public class App {
    public static void main(String[] args) throws InterruptedException {
        /**
         * Assumption 1:
         * The requirement allows users to subscribe to a plan + tier,
         * while also requiring automatic tier progression based on other factors like orders, spending..
         * 
         * To satisify both cases we will keep 
         * 1. PurchasetTier user purchased tier by paying till expiry
         * 2. System Assigned Tier - calculated dynamically from orders, spend, and cohorts
         * We will consider Effective Tier = higher of Purchased Tier and Earned Tier.
         * 
         * 
         * Assumption 2:
         *  Assumed plan only has price, so no logic has been added to derive price  
         *  Depending on the product - there could be packageOffering = plan + tier  and price 
         *  can be manually set since there are only few combinations exist or can be derived if tier
         *  price logic can be added. 
         *  PackageOffering can be added on top of existing code.
         */
        demo();
    }


    private static void demo() {
        TierRegistry tierRegistry = new TierRegistry();

        //defined tiers -  through configuration
        MembershipTier silver =new MembershipTier("SILVER",1,0,0,null, Set.of());
        MembershipTier gold = new MembershipTier("GOLD",2,10,5000,null, 
            Set.of(BenefitType.EXTRA_DISCOUNT));
        MembershipTier platinum = new MembershipTier("PLATINUM",3,20,10000,"VIP", 
            Set.of(BenefitType.PRIORITY_SUPPORT, BenefitType.EXTRA_DISCOUNT));
        
        //register all tiers
        tierRegistry.registerTier(silver);
        tierRegistry.registerTier(gold);
        tierRegistry.registerTier(platinum);


        //add rules to evaluate tier
        TierEvaluator evaluator = new TierEvaluator();
        evaluator.addRule(new OrderSpendQualificationRule());
        evaluator.addRule(new CohortQualificationRule());

        SubscriptionService subscriptionService = new SubscriptionService(tierRegistry);

        subscriptionService.addPlan(new MembershipPlan("MONTHLY_PLAN", DurationType.MONTHLY, 99));
        subscriptionService.addPlan(new MembershipPlan("YEARLY_PLAN", DurationType.YEARLY,999));

        TierProgressionEngine progressionEngine = new TierProgressionEngine(subscriptionService, tierRegistry, evaluator);

        UserSubscription subscription = subscriptionService.createSubscription("USER_1","YEARLY_PLAN", "SILVER");
        UserSubscription subscription2 = subscriptionService.createSubscription("USER_2","YEARLY_PLAN", "SILVER");
        subscriptionService.printAllActiveSubscriptions();

        System.out.println("Initial Effective Tier = "+ subscription.getEffectiveTier().getTierName());
        //this can also be called through an async event after orders are fulfulled, since we didn't simulate ordering 
        //Calling directly here by passing orders and spent amount to test or maybe through a job everyday
        progressionEngine.evaluateAndApplyProgression("USER_1",15,7000);

        System.out.println("After Activity Effective Tier = "+ subscription.getEffectiveTier().getTierName());

        subscriptionService.upgradeTier("USER_1", "PLATINUM");

        System.out.println("After Purchased Upgrade = "+ subscription.getEffectiveTier().getTierName());

        progressionEngine.evaluateAndApplyProgression("USER_1",0,0);

        System.out.println("After Earned Tier Drop = "+ subscription.getEffectiveTier().getTierName());

        subscriptionService.downgradeTier( "USER_1",  "SILVER");

        System.out.println("After Purchased Downgrade = " + subscription.getEffectiveTier().getTierName());

        subscriptionService.cancelSubscription(               "USER_1");

        System.out.println("Subscription Status = " + subscription.getStatus());

    }
}

