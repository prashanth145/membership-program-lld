package service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import model.MembershipTier;

public class TierRegistry {
    private final List<MembershipTier> sortedTiers = new CopyOnWriteArrayList<>();
    private final Map<String, MembershipTier> tierMap = new ConcurrentHashMap<>();

    public void registerTier(MembershipTier tier) {
        sortedTiers.add(tier);
        sortedTiers.sort(Comparator.comparingInt(MembershipTier::getRank));
        tierMap.put(tier.getTierName().toUpperCase(), tier);
    }

    public List<MembershipTier> getAllTiersAscending() { return sortedTiers; }
    public MembershipTier getTierByName(String name) { return tierMap.get(name.toUpperCase()); }
}
