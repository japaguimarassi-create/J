package br.com.japa.calamity.vow;

import br.com.japa.calamity.data.CalamityData;
import java.util.Collection;

public final class VowService {
    private VowService() {
    }

    public static int calculateLinks(Collection<String> sacrificeIds) {
        int total = 0;
        for (String id : sacrificeIds) {
            VowOption option = VowCatalog.sacrifice(id)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown sacrifice: " + id));
            total = Math.addExact(total, option.links());
        }
        return total;
    }

    public static int calculateCost(Collection<String> rewardIds) {
        int total = 0;
        for (String id : rewardIds) {
            VowOption option = VowCatalog.reward(id)
                    .orElseThrow(() -> new IllegalArgumentException("Unknown reward: " + id));
            total = Math.addExact(total, option.links());
        }
        return total;
    }

    public static int resultingLinks(long currentLinks, Collection<String> sacrificeIds,
                                     Collection<String> rewardIds) {
        int earned = calculateLinks(sacrificeIds);
        int spent = calculateCost(rewardIds);
        long result = currentLinks + (long) earned - spent;
        if (result < 0 || result > CalamityData.MAX_VOW_LINKS) {
            throw new IllegalArgumentException("The vow would leave the character outside the 0-12 link range.");
        }
        return (int) result;
    }
}
