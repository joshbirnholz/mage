package mage.cards.s;

import mage.abilities.Ability;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.ConjureRandomArtifactEffect;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Outcome;
import mage.game.Game;
import mage.util.CardUtil;

import java.util.UUID;

public final class SalvagedImitations extends CardImpl {

    public SalvagedImitations(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.SORCERY}, "{X}{R}{G}");

        this.getSpellAbility().addEffect(new SalvagedImitationsEffect());
        this.getSpellAbility().setVariableCostsMinMax(1, Integer.MAX_VALUE);
    }

    private SalvagedImitations(final SalvagedImitations card) {
        super(card);
    }

    @Override
    public SalvagedImitations copy() {
        return new SalvagedImitations(this);
    }
}

class SalvagedImitationsEffect extends OneShotEffect {

    SalvagedImitationsEffect() {
        super(Outcome.PutCardInPlay);
        this.staticText = "For each number between 1 and X, conjure a random artifact card with that mana value "
                + "onto the battlefield. X can't be 0";
    }

    private SalvagedImitationsEffect(final SalvagedImitationsEffect effect) {
        super(effect);
    }

    @Override
    public SalvagedImitationsEffect copy() {
        return new SalvagedImitationsEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        int xValue = CardUtil.getSourceCostsTag(game, source, "X", 0);
        if (xValue < 1) {
            return false;
        }

        boolean success = true;
        for (int manaValue = 1; manaValue <= xValue; manaValue++) {
            success = new ConjureRandomArtifactEffect(manaValue, 1).apply(game, source) && success;
        }
        return success;
    }
}
