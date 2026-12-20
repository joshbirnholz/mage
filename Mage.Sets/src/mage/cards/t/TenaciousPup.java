package mage.cards.t;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.EntersBattlefieldTriggeredAbility;
import mage.abilities.common.delayed.CastNextSpellDelayedTriggeredAbility;
import mage.abilities.effects.ReplacementEffectImpl;
import mage.abilities.effects.common.CreateDelayedTriggeredAbilityEffect;
import mage.abilities.effects.common.GainLifeEffect;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Outcome;
import mage.constants.SubType;
import mage.counters.CounterType;
import mage.filter.common.FilterCreatureSpell;
import mage.game.Game;
import mage.game.events.EntersTheBattlefieldEvent;
import mage.game.events.GameEvent;
import mage.game.permanent.Permanent;
import mage.game.stack.Spell;
import mage.util.CardUtil;

import java.util.Objects;
import java.util.UUID;

public final class TenaciousPup extends CardImpl {

    public TenaciousPup(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{G}");
        this.subtype.add(SubType.WOLF);
        this.power = new MageInt(1);
        this.toughness = new MageInt(2);

        EntersBattlefieldTriggeredAbility ability = new EntersBattlefieldTriggeredAbility(new GainLifeEffect(1));
        ability.addEffect(new CreateDelayedTriggeredAbilityEffect(new TenaciousPupDelayedTriggeredAbility()));
        this.addAbility(ability);
    }

    private TenaciousPup(final TenaciousPup card) {
        super(card);
    }

    @Override
    public TenaciousPup copy() {
        return new TenaciousPup(this);
    }
}

class TenaciousPupDelayedTriggeredAbility extends CastNextSpellDelayedTriggeredAbility {

    TenaciousPupDelayedTriggeredAbility() {
        super(new TenaciousPupEffect(), new FilterCreatureSpell(), false);
        setDuration(Duration.EndOfGame);
        setTriggerPhrase("When you cast a creature spell, ");
    }

    private TenaciousPupDelayedTriggeredAbility(final TenaciousPupDelayedTriggeredAbility ability) {
        super(ability);
    }

    @Override
    public TenaciousPupDelayedTriggeredAbility copy() {
        return new TenaciousPupDelayedTriggeredAbility(this);
    }
}

class TenaciousPupEffect extends ReplacementEffectImpl {

    TenaciousPupEffect() {
        super(Duration.EndOfStep, Outcome.BoostCreature);
        staticText = "that creature enters with an additional +1/+1 counter, trample counter, and vigilance counter on it";
    }

    private TenaciousPupEffect(final TenaciousPupEffect effect) {
        super(effect);
    }

    @Override
    public boolean checksEventType(GameEvent event, Game game) {
        return event.getType() == GameEvent.EventType.ENTERS_THE_BATTLEFIELD;
    }

    @Override
    public boolean applies(GameEvent event, Ability source, Game game) {
        Spell spell = (Spell) getValue("spellCast");
        return spell != null && Objects.equals(
                CardUtil.getMainCardId(game, event.getTargetId()),
                CardUtil.getMainCardId(game, spell.getSourceId())
        );
    }

    @Override
    public boolean replaceEvent(GameEvent event, Ability source, Game game) {
        Permanent creature = ((EntersTheBattlefieldEvent) event).getTarget();
        if (creature == null) {
            return false;
        }
        ((EntersTheBattlefieldEvent) event).addEnteringCounters(
                CounterType.P1P1.createInstance(), source.getControllerId(), source
        );
        ((EntersTheBattlefieldEvent) event).addEnteringCounters(
                CounterType.TRAMPLE.createInstance(), source.getControllerId(), source
        );
        ((EntersTheBattlefieldEvent) event).addEnteringCounters(
                CounterType.VIGILANCE.createInstance(), source.getControllerId(), source
        );
        discard();
        return false;
    }

    @Override
    public TenaciousPupEffect copy() {
        return new TenaciousPupEffect(this);
    }
}
