package org.mage.test.cards.single.ymkm;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.game.permanent.Permanent;
import mage.cards.ExpansionSet;
import mage.constants.Rarity;
import mage.sets.AlchemyMurdersAtKarlovManor;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

public class PerforatorCrocodileTest extends CardTestPlayerBase {

    private static final String CROCODILE = "Perforator Crocodile";
    private static final String STAB_WOUND = "Stab Wound";

    @Test
    public void testConjuresAndAttachesForEachOpponentCreature() {
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 6);
        addCard(Zone.HAND, playerA, CROCODILE);
        addCard(Zone.BATTLEFIELD, playerB, "Giant Spider");
        addCard(Zone.BATTLEFIELD, playerB, "Craw Wurm");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, CROCODILE);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, CROCODILE, 1);
        assertPermanentCount(playerA, STAB_WOUND, 2);

        Permanent spider = getPermanent("Giant Spider", playerB);
        Permanent wurm = getPermanent("Craw Wurm", playerB);
        Assert.assertNotNull(spider);
        Assert.assertNotNull(wurm);
        Assert.assertEquals(1, spider.getAttachments().size());
        Assert.assertEquals(1, wurm.getAttachments().size());

        Assert.assertTrue(spider.getAttachments().stream()
                .map(currentGame::getPermanent)
                .anyMatch(permanent -> permanent != null
                        && STAB_WOUND.equals(permanent.getName())
                        && spider.getId().equals(permanent.getAttachedTo())));
        Assert.assertTrue(wurm.getAttachments().stream()
                .map(currentGame::getPermanent)
                .anyMatch(permanent -> permanent != null
                        && STAB_WOUND.equals(permanent.getName())
                        && wurm.getId().equals(permanent.getAttachedTo())));
    }

    @Test
    public void testNoOpponentCreatures() {
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 6);
        addCard(Zone.HAND, playerA, CROCODILE);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, CROCODILE);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, CROCODILE, 1);
        assertPermanentCount(playerA, STAB_WOUND, 0);
    }

    @Test
    public void testCycling() {
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 2);
        addCard(Zone.HAND, playerA, CROCODILE);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cycling");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, CROCODILE, 0);
        assertHandCount(playerA, 1); // one draw from cycling
    }

    @Test
    public void testSetRegistration() {
        ExpansionSet.SetCardInfo info = AlchemyMurdersAtKarlovManor.getInstance()
                .getSetCardInfo()
                .stream()
                .filter(card -> CROCODILE.equals(card.getName()))
                .findFirst()
                .orElse(null);

        Assert.assertNotNull(info);
        Assert.assertEquals("11", info.getCardNumber());
        Assert.assertEquals(Rarity.MYTHIC, info.getRarity());
        Assert.assertEquals(mage.cards.p.PerforatorCrocodile.class, info.getCardClass());
    }
}
