package mage.cards.s;

import mage.abilities.Ability;
import mage.cards.Card;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Assert;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

public class SalvagedImitationsTest extends CardTestPlayerBase {

    @Test
    public void conjuresOneArtifactOfEachManaValueThroughX() {
        addCard(Zone.HAND, playerA, "Salvaged Imitations");
        setStopAt(1, PhaseStep.PRECOMBAT_MAIN);
        execute();

        Card card = playerA.getHand().getCards(currentGame).stream()
                .filter(candidate -> candidate.getName().equals("Salvaged Imitations"))
                .findFirst()
                .orElseThrow(AssertionError::new);
        Ability source = card.getSpellAbility();
        source.setCostsTag("X", 3);

        Assert.assertTrue(new SalvagedImitationsEffect().apply(currentGame, source));
        for (int manaValue = 1; manaValue <= 3; manaValue++) {
            final int expectedManaValue = manaValue;
            long artifacts = currentGame.getBattlefield()
                    .getAllActivePermanents(playerA.getId())
                    .stream()
                    .filter(permanent -> permanent.isArtifact(currentGame)
                            && permanent.getManaValue() == expectedManaValue)
                    .count();
            Assert.assertEquals("one artifact with mana value " + manaValue, 1, artifacts);
        }
        long totalArtifacts = currentGame.getBattlefield()
                .getAllActivePermanents(playerA.getId())
                .stream()
                .filter(permanent -> permanent.isArtifact(currentGame))
                .count();
        Assert.assertEquals(3, totalArtifacts);
    }

    @Test
    public void xCannotBeZero() {
        addCard(Zone.HAND, playerA, "Salvaged Imitations");
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain");

        checkPlayableAbility("cannot cast with X=0", 1, PhaseStep.PRECOMBAT_MAIN,
                playerA, "Cast Salvaged Imitations", false);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();
    }
}
