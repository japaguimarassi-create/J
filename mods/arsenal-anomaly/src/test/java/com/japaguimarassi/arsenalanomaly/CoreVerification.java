package com.japaguimarassi.arsenalanomaly;

import com.japaguimarassi.arsenalanomaly.injury.InjuryRulesTest;
import com.japaguimarassi.arsenalanomaly.profile.EntityProfileTest;
import com.japaguimarassi.arsenalanomaly.weapon.WeaponCatalogTest;
import com.japaguimarassi.arsenalanomaly.vengeance.VengeanceRuleTest;

public final class CoreVerification {
    private CoreVerification() {
    }

    public static void main(String[] args) {
        InjuryRulesTest.run();
        EntityProfileTest.run();
        WeaponCatalogTest.run();
        VengeanceRuleTest.run();
        System.out.println("Arsenal Anomaly core verification passed.");
    }
}
