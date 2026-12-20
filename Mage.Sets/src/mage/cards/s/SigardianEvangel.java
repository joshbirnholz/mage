package mage.cards.s;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.EntersBattlefieldTriggeredAbility;
import mage.abilities.common.delayed.AtTheBeginOfNextEndStepDelayedTriggeredAbility;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.TapTargetEffect;
import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.cards.repository.CardCriteria;
import mage.cards.repository.CardInfo;
import mage.cards.repository.CardRepository;
import mage.constants.CardType;
import mage.constants.Outcome;
import mage.constants.SubType;
import mage.constants.TargetController;
import mage.constants.Zone;
import mage.filter.FilterPermanent;
import mage.game.Game;
import mage.players.Player;
import mage.target.TargetPermanent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class SigardianEvangel extends CardImpl {

    private static final FilterPermanent filter = new FilterPermanent("permanent you don't control");

    static {
        filter.add(TargetController.NOT_YOU.getControllerPredicate());
    }

    public SigardianEvangel(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{1}{W}");

        this.subtype.add(SubType.HUMAN);
        this.subtype.add(SubType.CLERIC);
        this.power = new MageInt(3);
        this.toughness = new MageInt(1);

        // When Sigardian Evangel enters the battlefield, conjure a card named Sigardian Evangel into your hand.
        // Discard that card at the beginning of the next end step.
        this.addAbility(new EntersBattlefieldTriggeredAbility(new ConjureAndDiscardSigardianEvangelEffect()));

        // When Sigardian Evangel enters the battlefield, tap target permanent you don't control.
        Ability tapAbility = new EntersBattlefieldTriggeredAbility(new TapTargetEffect());
        tapAbility.addTarget(new TargetPermanent(filter));
        this.addAbility(tapAbility);
    }

    private SigardianEvangel(final SigardianEvangel card) {
        super(card);
    }

    @Override
    public SigardianEvangel copy() {
        return new SigardianEvangel(this);
    }
}

class ConjureAndDiscardSigardianEvangelEffect extends OneShotEffect {

    ConjureAndDiscardSigardianEvangelEffect() {
        super(Outcome.Benefit);
        staticText = "conjure a card named Sigardian Evangel into your hand. Discard that card at the beginning of the next end step";
    }

    private ConjureAndDiscardSigardianEvangelEffect(final ConjureAndDiscardSigardianEvangelEffect effect) {
        super(effect);
    }

    @Override
    public ConjureAndDiscardSigardianEvangelEffect copy() {
        return new ConjureAndDiscardSigardianEvangelEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player player = game.getPlayer(source.getControllerId());
        if (player == null) {
            return false;
        }
        CardInfo cardInfo = CardRepository.instance
                .findCards(new CardCriteria().name("Sigardian Evangel"))
                .stream()
                .findFirst()
                .orElse(null);
        if (cardInfo == null) {
            return false;
        }
        Card card = cardInfo.createCard();
        Set<Card> cards = new HashSet<>();
        cards.add(card);
        game.loadCards(cards, source.getControllerId());
        if (!player.moveCards(cards, Zone.HAND, source, game)) {
            return false;
        }
        game.addDelayedTriggeredAbility(
                new AtTheBeginOfNextEndStepDelayedTriggeredAbility(
                        new DiscardSigardianEvangelEffect(card.getId())
                ),
                source
        );
        return true;
    }
}

class DiscardSigardianEvangelEffect extends OneShotEffect {

    private final UUID cardId;

    DiscardSigardianEvangelEffect(UUID cardId) {
        super(Outcome.Discard);
        this.cardId = cardId;
        staticText = "discard that card";
    }

    private DiscardSigardianEvangelEffect(final DiscardSigardianEvangelEffect effect) {
        super(effect);
        this.cardId = effect.cardId;
    }

    @Override
    public DiscardSigardianEvangelEffect copy() {
        return new DiscardSigardianEvangelEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player player = game.getPlayer(source.getControllerId());
        Card card = game.getCard(cardId);
        if (player == null || card == null || game.getState().getZone(cardId) != Zone.HAND) {
            return false;
        }
        return player.discard(card, false, source, game);
    }
}
