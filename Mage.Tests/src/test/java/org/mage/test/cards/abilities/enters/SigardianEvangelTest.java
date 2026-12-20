package org.mage.test.cards.abilities.enters;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

public class SigardianEvangelTest extends CardTestPlayerBase {

    @Test
    public void testConjuresCardAndTapsTargetPermanent() {
        addCard(Zone.HAND, playerA, "Sigardian Evangel", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        addCard(Zone.BATTLEFIELD, playerB, "Forest", 1);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Sigardian Evangel");

        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertTapped("Forest", true);
        assertHandCount(playerA, "Sigardian Evangel", 2);
    }

    @Test
    public void testDiscardsConjuredCardAtNextEndStep() {
        addCard(Zone.HAND, playerA, "Sigardian Evangel", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        addCard(Zone.BATTLEFIELD, playerB, "Forest", 1);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Sigardian Evangel");

        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertTapped("Forest", true);
        assertHandCount(playerA, "Sigardian Evangel", 1);
    }
}
