package com.japaguimarassi.arsenalanomaly;

import com.japaguimarassi.arsenalanomaly.injury.InjuryRulesTest;
import com.japaguimarassi.arsenalanomaly.weapon.WeaponCatalogTest;

public final class CoreVerification {
    private CoreVerification() {
    }

    public static void main(String[] args) {
        InjuryRulesTest.run();
        WeaponCatalogTest.run();
        System.out.println("Arsenal Anomaly core verification passed.");
    }
}
