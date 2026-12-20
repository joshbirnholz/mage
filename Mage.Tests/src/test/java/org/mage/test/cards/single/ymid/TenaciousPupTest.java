package org.mage.test.cards.single.ymid;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

public class TenaciousPupTest extends CardTestPlayerBase {

    @Test
    public void testLifeGainAndNextCreatureGetsAllCounters() {
        addCard(Zone.HAND, playerA, "Tenacious Pup");
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 3);
        addCard(Zone.HAND, playerA, "Grizzly Bears");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Tenacious Pup");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Grizzly Bears");
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertLife(playerA, 21);
        assertCounterCount(playerA, "Grizzly Bears", CounterType.P1P1, 1);
        assertCounterCount(playerA, "Grizzly Bears", CounterType.TRAMPLE, 1);
        assertCounterCount(playerA, "Grizzly Bears", CounterType.VIGILANCE, 1);
    }

    @Test
    public void testBoonPersistsUntilNextCreatureSpell() {
        addCard(Zone.HAND, playerA, "Tenacious Pup");
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 3);
        addCard(Zone.HAND, playerA, "Giant Growth");
        addCard(Zone.HAND, playerA, "Grizzly Bears");
        addCard(Zone.HAND, playerA, "Memnite");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Tenacious Pup");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(3, PhaseStep.PRECOMBAT_MAIN, playerA, "Giant Growth", "Tenacious Pup");
        waitStackResolved(3, PhaseStep.PRECOMBAT_MAIN);
        castSpell(3, PhaseStep.PRECOMBAT_MAIN, playerA, "Grizzly Bears");
        waitStackResolved(3, PhaseStep.PRECOMBAT_MAIN);
        castSpell(3, PhaseStep.PRECOMBAT_MAIN, playerA, "Memnite");
        setStopAt(3, PhaseStep.END_TURN);
        execute();

        assertCounterCount(playerA, "Grizzly Bears", CounterType.P1P1, 1);
        assertCounterCount(playerA, "Grizzly Bears", CounterType.TRAMPLE, 1);
        assertCounterCount(playerA, "Grizzly Bears", CounterType.VIGILANCE, 1);
        assertCounterCount(playerA, "Memnite", CounterType.P1P1, 0);
        assertCounterCount(playerA, "Memnite", CounterType.TRAMPLE, 0);
        assertCounterCount(playerA, "Memnite", CounterType.VIGILANCE, 0);
    }
}
