package mage.cards.p;

import java.util.Collections;
import java.util.UUID;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.EntersBattlefieldTriggeredAbility;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.AttachEffect;
import mage.abilities.keyword.CyclingAbility;
import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.cards.repository.CardCriteria;
import mage.cards.repository.CardInfo;
import mage.cards.repository.CardRepository;
import mage.constants.CardType;
import mage.constants.Outcome;
import mage.constants.SubType;
import mage.constants.Zone;
import mage.filter.StaticFilters;
import mage.game.Game;
import mage.game.permanent.Permanent;
import mage.players.Player;
import mage.util.CardUtil;

/**
 * @author Copilot
 */
public final class PerforatorCrocodile extends CardImpl {

    public PerforatorCrocodile(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{3}{B}{B}{B}");

        this.subtype.add(SubType.CROCODILE);
        this.power = new MageInt(6);
        this.toughness = new MageInt(5);

        // When Perforator Crocodile enters, for each creature an opponent controls,
        // conjure a card named Stab Wound onto the battlefield attached to that creature.
        this.addAbility(new EntersBattlefieldTriggeredAbility(new PerforatorCrocodileEffect()));

        // Cycling {1}{B}
        this.addAbility(new CyclingAbility(new mage.abilities.costs.mana.ManaCostsImpl<>("{1}{B}")));
    }

    private PerforatorCrocodile(final PerforatorCrocodile card) {
        super(card);
    }

    @Override
    public PerforatorCrocodile copy() {
        return new PerforatorCrocodile(this);
    }
}

class PerforatorCrocodileEffect extends OneShotEffect {

    PerforatorCrocodileEffect() {
        super(Outcome.Detriment);
        staticText = "for each creature an opponent controls, conjure a card named Stab Wound " +
                "onto the battlefield attached to that creature";
    }

    private PerforatorCrocodileEffect(final PerforatorCrocodileEffect effect) {
        super(effect);
    }

    @Override
    public PerforatorCrocodileEffect copy() {
        return new PerforatorCrocodileEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player controller = game.getPlayer(source.getControllerId());
        if (controller == null) {
            return false;
        }

        CardInfo cardInfo = CardRepository.instance
                .findCards(new CardCriteria().name("Stab Wound"))
                .stream()
                .findFirst()
                .orElse(null);
        if (cardInfo == null) {
            return false;
        }

        boolean applied = false;
        for (Permanent creature : game.getBattlefield().getActivePermanents(
                StaticFilters.FILTER_OPPONENTS_PERMANENT_CREATURE,
                source.getControllerId(), source, game
        )) {
            Card aura = cardInfo.createCard();
            game.loadCards(Collections.singleton(aura), source.getControllerId());
            if (creature.cantBeAttachedBy(aura, source, game, true)) {
                continue;
            }
            AttachEffect.setAttachTo(game, aura.getId(), creature);
            if (controller.moveCards(aura, Zone.BATTLEFIELD, source, game)) {
                Permanent attachment = CardUtil.getPermanentFromCardPutToBattlefield(aura, game);
                if (attachment != null && creature.addAttachment(attachment.getId(), source, game)) {
                    applied = true;
                }
            }
        }
        return applied;
    }
}
