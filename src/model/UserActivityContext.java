package model;

import java.util.Collections;
import java.util.Set;

public class UserActivityContext {
    private final int orderCount;
    private final double totalSpend;
    private final Set<String> cohorts;

    public UserActivityContext(int orderCount, double totalSpend, Set<String> cohorts) {
        this.orderCount = orderCount;
        this.totalSpend = totalSpend;
        this.cohorts = cohorts != null ? cohorts : Collections.emptySet();
    }
    public int getOrderCount() { 
        return orderCount; 
    }
    public double getTotalSpend() { 
        return totalSpend; 
    }
    public Set<String> getCohorts() { 
        return cohorts; 
    }
}