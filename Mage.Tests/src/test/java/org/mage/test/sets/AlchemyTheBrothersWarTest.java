package org.mage.test.sets;

import mage.cards.ExpansionSet;
import mage.constants.Rarity;
import mage.sets.AlchemyTheBrothersWar;
import org.junit.Assert;
import org.junit.Test;

public class AlchemyTheBrothersWarTest {

    @Test
    public void test_RuskoYBROPrinting() {
        ExpansionSet set = AlchemyTheBrothersWar.getInstance();
        ExpansionSet.SetCardInfo rusko = set.getSetCardInfo().stream()
                .filter(card -> "Rusko, Clockmaker".equals(card.getName()))
                .findFirst()
                .orElse(null);

        Assert.assertNotNull(rusko);
        Assert.assertEquals("Alchemy: The Brothers' War", set.getName());
        Assert.assertEquals("YBRO", set.getCode());
        Assert.assertEquals("Rusko, Clockmaker", rusko.getName());
        Assert.assertEquals("24", rusko.getCardNumber());
        Assert.assertEquals(Rarity.RARE, rusko.getRarity());
        Assert.assertEquals("mage.cards.r.RuskoClockmaker", rusko.getCardClass().getName());
    }
}
