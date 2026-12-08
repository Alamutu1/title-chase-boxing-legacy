#!/usr/bin/env python3
"""Headless mirror of FightSim.kt knockdown / count / injury logic.

Mirrors the Kotlin formulas (hit chance, damage, chin factor, traits,
3-KD TKO, cut, between-round recovery) so knockdown and injury rates can
be measured BEFORE and AFTER the v2 tuning without running the app.
v2.1: also mirrors Power-scaled damage, the Durability defence factor,
the clinch exchange, and the Slow Starter hit-chance penalty.
v2.3: also mirrors the stamina/hurt fight maths (item 52), the
per-exchange stamina drain, and the round plans (item 1, player only).

Archetypes x NORMAL difficulty, 10 rounds, NATURAL strategy.
Run: python3 tools/fight-sim.py
"""
import random

ROUNDS = 10
EXCHANGES = 6
N = 500

# ---- archetype attribute sets (power, killer, speed, accuracy, counter,
#      stamina, defence, chin, durability, recovery, heart, clinch) ----
def attrs(**kw):
    base = dict(power=65, killer=60, speed=65, accuracy=65, counter=50,
                stamina=70, defence=65, chin=65, durability=65,
                recovery=65, heart=65, clinch=60)
    base.update(kw)
    return base

ARCHETYPES = {
    "slugger-vs-weak-chin": (
        attrs(power=85, killer=80, speed=60, accuracy=65, defence=60, chin=70),
        attrs(power=60, killer=55, speed=65, accuracy=60, defence=60,
              chin=55, durability=55, heart=60, recovery=55),
        set(), set(),  # player traits, opp traits
    ),
    "average-vs-average": (
        attrs(), attrs(), set(), set(),
    ),
    "featherfist-vs-iron-chin": (
        attrs(power=45, killer=45, speed=75, accuracy=75),
        attrs(power=60, chin=90, durability=90, heart=85, recovery=80),
        set(), {"IRON_CHIN"},
    ),
    "slugger-vs-iron-chin": (
        attrs(power=85, killer=80, speed=60, accuracy=65, defence=60, chin=70),
        attrs(power=60, chin=90, durability=90, heart=85, recovery=80),
        set(), {"IRON_CHIN"},
    ),
}

NORMAL_ACTIONS = [("JAB", 0.35, 0.6), ("CROSS", 0.25, 1.0), ("HOOK", 0.20, 1.2),
                  ("BODY_SHOT", 0.12, 0.5), ("COMBINATION", 0.08, 1.1)]
BIG_ACTIONS = [("HOOK", 0.30, 1.2), ("CROSS", 0.30, 1.0),
               ("UPPERCUT", 0.25, 1.4), ("HURT", 0.15, 1.0)]


def pick_action(table, rng):
    r = rng.random()
    acc = 0.0
    for name, w, mult in table:
        acc += w
        if r <= acc:
            return name, mult
    return table[-1][0], table[-1][2]


def kd_chance_new(is_big, punch_mult, power, killer, chin, dur, health, traits,
                  victim_stamina=100, attacker_stamina_mult=1.0):
    """Multiplicative: a jab almost never drops a man, a big uppercut
    from a puncher onto a hurt, weak chin does. Per landed punch.
    v2.3 (item 52): a gassed victim goes down easier, and a tired
    attacker's shots have less snap — same factors as FightSim.kt."""
    base = 0.045 if is_big else 0.006
    c = base
    c *= 0.6 + power / 100.0            # power 45 -> 1.05, 85 -> 1.45
    c *= 1.6 - chin / 100.0             # chin 55 -> 1.05, 90 -> 0.70
    c *= 1.0 + (100 - health) / 100.0   # fresh -> 1.0, hurt (30) -> 1.7
    c *= punch_mult
    c *= 1 + (killer - 50) * 0.004
    if "GLASS_JAW" in traits:
        c *= 1.5
    if "IRON_CHIN" in traits:
        c *= 0.5
    c *= 1.0 + (100 - victim_stamina) * 0.004   # gassed victim: easier to drop
    c *= attacker_stamina_mult                  # tired attacker: less snap
    return max(0.002, min(0.20, c))


CLINCH_CHANCE = 0.12
CLINCH_DAMAGE_MULT = 0.85


def power_factor(power):
    """v2.1 mirror of FightSim.kt powerDamageFactor: Power 50 is neutral
    (x1.0), 99 hits at x1.245, 1 at x0.755 — clamped 0.75..1.25."""
    return max(0.75, min(1.25, 0.75 + power / 200.0))


def durability_factor(durability):
    """v2.1 mirror of FightSim.kt durabilityFactor: a durable man absorbs
    punishment — damage he takes is reduced by up to 25%."""
    return max(0.75, min(1.0, 1.0 - durability / 400.0))


# ---- v2.3 (item 52): stamina and health change how a man fights ----
# Mirror of the private helpers in FightSim.kt: same formulas, same
# thresholds. A fighter at stamina 5 hits exactly as hard as at 100
# no longer; every factor applies equally to both men.

def stamina_damage_mult(stamina):
    """Damage dealt: stamina 100 -> x1.0, stamina 5 -> x0.57."""
    return max(0.55, min(1.0, 0.55 + stamina * 0.0045))


def stamina_hit_penalty(stamina):
    """Hit-chance penalty on the attacker's own punches: 0 at 100."""
    return (100 - stamina) * 0.0015


def hurt_damage_mult(health):
    """Damage a hurt man deals: full strength at health 50+, x0.70
    as his health approaches zero."""
    if health >= 50:
        return 1.0
    return max(0.70, min(1.0, 0.70 + health * 0.006))


def hurt_hit_penalty(health):
    """Hit-chance penalty on a hurt man's own punches: 0 at 50+."""
    if health >= 50:
        return 0.0
    return (50 - health) * 0.002


def victim_vulnerability(victim_stamina, victim_health):
    """Attacker's hit-chance bonus vs a gassed or hurt man: up to
    +0.10 for stamina, +0.05 for health."""
    v = min((100 - victim_stamina) * 0.001, 0.10)
    if victim_health < 50:
        v += min((50 - victim_health) * 0.001, 0.05)
    return v


# ---- v2.3 (item 1): round-by-round plans (Fight.kt RoundPlan) ----
# Player only, one round only. The mirror emits no commentary lines,
# so the plan announcement lines live in FightSim.kt only.
ROUND_PLANS = {
    # name: (damage dealt, damage taken, stamina cost, hit chance)
    "PUSH_HARDER": (1.25, 1.15, 1.5, 0.03),
    "PROTECT_LEAD": (0.75, 0.70, 0.6, -0.02),
    "GO_FOR_KO": (1.5, 1.3, 2.0, -0.02),
}


def score_round_new(p_dmg, o_dmg, p_kds, o_kds, ph, oh, p_stam, o_stam, rng):
    """Mirror of the v2 Kotlin round scoring. Returns (round_winner,
    [(p, o) x 3]) where round_winner is 1 (player), -1 (opponent) or 0
    (even). A knockdown ALWAYS costs the round: the man who scored
    more knockdowns wins it 10-8 (one) or 10-7 (two+), even if he was
    behind on punch damage. A hurt or gassed man cannot win an
    otherwise even round. Only a genuinely even round goes to the
    judges' lean, one judge at a time."""
    kd_edge = o_kds - p_kds  # > 0: player scored more KDs
    p_hurt, o_hurt = ph < 30, oh < 30
    p_gassed, o_gassed = p_stam <= 20, o_stam <= 20
    if kd_edge > 0:
        winner = 1
    elif kd_edge < 0:
        winner = -1
    elif p_dmg > o_dmg + 2:
        winner = 1
    elif o_dmg > p_dmg + 2:
        winner = -1
    elif o_hurt and not p_hurt:
        winner = 1
    elif p_hurt and not o_hurt:
        winner = -1
    elif o_gassed and not p_gassed:
        winner = 1
    elif p_gassed and not o_gassed:
        winner = -1
    elif p_dmg > o_dmg:
        winner = 1
    elif o_dmg > p_dmg:
        winner = -1
    else:
        winner = 0
    cards = []
    for _ in range(3):
        if winner != 0:
            kd = abs(kd_edge)
            if winner > 0:
                cards.append((10, 8) if kd == 1 else (10, 7) if kd >= 2 else (10, 9))
            else:
                cards.append((8, 10) if kd == 1 else (7, 10) if kd >= 2 else (9, 10))
        else:
            # genuinely even: judge lean ~0.565 (avg judge lean 0.53
            # blended with NORMAL home bias 0.6)
            cards.append((10, 9) if rng.random() < 0.565 else (9, 10))
    return winner, cards


def score_round_old(p_dmg, o_dmg, p_kds, o_kds, rng):
    """Mirror of the pre-v2 Kotlin round scoring: damage margin > 2
    decides the round; the knockdown edge only matters when it agrees
    with the damage winner; even rounds are a lean coin flip."""
    if p_dmg > o_dmg + 2:
        winner = 1
    elif o_dmg > p_dmg + 2:
        winner = -1
    else:
        winner = 0
    kd_edge = o_kds - p_kds
    cards = []
    for _ in range(3):
        lean = winner if winner != 0 else (1 if rng.random() < 0.565 else -1)
        if lean > 0 and kd_edge > 0:
            cards.append((10, 8))
        elif lean > 0:
            cards.append((10, 9))
        elif lean < 0 and kd_edge < 0:
            cards.append((8, 10))
        elif lean < 0:
            cards.append((9, 10))
        else:
            cards.append((10, 10))
    return winner, cards


def decide(cards_p, cards_o, rounds_p, rounds_o, rng):
    """Majority of the three cards; robbery 3% in close fights only."""
    judge_wins = [1 if p > o else -1 if o > p else 0
                  for p, o in zip(cards_p, cards_o)]
    pw = judge_wins.count(1)
    ow = judge_wins.count(-1)
    winner = 1 if pw > ow else -1 if ow > pw else 0
    robbery = False
    if winner == 1 and abs(rounds_p - rounds_o) <= 1 and rng.random() < 0.03:
        winner = -1
        robbery = True
    return winner, robbery


def beat_count_chance(chin, heart, recovery, health, extra_kds):
    c = (0.62 + (chin - 60) * 0.006 + (heart - 60) * 0.006
         + (recovery - 60) * 0.003 + health * 0.003 - 0.20 * extra_kds)
    return max(0.10, min(0.95, c))


def finish_lingering(ev, rng):
    if ev["p_cut"]:
        ev["lingering"] = rng.random() < 0.25
    elif ev["p_swell"]:
        ev["lingering"] = rng.random() < 0.15
    else:
        ev["lingering"] = False
    return ev


def simulate_one(pa, oa, p_traits, o_traits, new_model, rng, round_plan=None):
    """Returns dict of fight events.
    v2.3: round_plan is a ROUND_PLANS key (or None) applied to the
    player for the whole fight — the mirror has no per-round UI, so a
    plan here stands in for "picked every round"."""
    ph, oh = 100, 100
    p_stam, o_stam = 100, 100
    if round_plan is not None:
        plan_dealt, plan_taken, plan_stam, plan_hit = ROUND_PLANS[round_plan]
    else:
        plan_dealt, plan_taken, plan_stam, plan_hit = 1.0, 1.0, 1.0, 0.0
    p_stam_cost_carry = 0.0
    ev = dict(kd_on_opp=0, kd_on_player=0, count_outs=0, beats=0,
              counts=0, p_cut=False, o_cut=False, p_swell=False,
              o_swell=False, ref_stop=False, doctor_stop=False,
              method="DECISION", rounds=ROUNDS,
              judge_p=[0, 0, 0], judge_o=[0, 0, 0],
              rounds_p=0, rounds_o=0, true_rounds_p=0, true_rounds_o=0,
              dmg_p=0, dmg_o=0, kd_violations=0,
              dec_winner=0, robbery=False, true_winner=0, dmg_winner=0)
    for rnd in range(1, ROUNDS + 1):
        p_kds = o_kds = 0
        p_dmg = o_dmg = 0
        p_hurt_shown = o_hurt_shown = False
        for _ in range(EXCHANGES):
            # ---- clinch (v2.1): 12% per exchange, higher Clinch controls ----
            clinch_ctrl = 0  # 1 = player controls, -1 = opponent controls
            if rng.random() < CLINCH_CHANCE:
                diff = pa["clinch"] - oa["clinch"]
                if diff > 0:
                    clinch_ctrl = 1
                    o_stam = max(5, o_stam - (2 + diff // 25))
                elif diff < 0:
                    clinch_ctrl = -1
                    p_stam = max(5, p_stam - (2 + (-diff) // 25))
            # ---- player attacks ----
            hc = (0.45 + (pa["accuracy"] + pa["speed"] - oa["defence"]
                          - oa["speed"]) * 0.004 - 0.03)  # slugger evasion approx
            # v2.3 (item 52): a tired or hurt attacker lands less, and
            # a gassed or hurt victim is easier to hit. (item 1): the
            # round plan shifts the player's own hit chance.
            hc -= stamina_hit_penalty(p_stam) + hurt_hit_penalty(ph)
            hc += victim_vulnerability(o_stam, oh) + plan_hit
            if rnd == 1 and "SLOW_STARTER" in p_traits:
                hc -= 0.05
            if ev["p_swell"]:
                hc -= 0.03
            hc = max(0.15, min(0.85, hc))
            if "IRON_CHIN" in o_traits:
                pass
            if rng.random() < hc:
                big = rng.random() < 0.16
                base = rng.randint(10, 16) if big else rng.randint(3, 8)
                # v2.3: a tired or hurt attacker hits softer; the plan
                # scales the player's damage dealt.
                dmg = max(1, round(base * power_factor(pa["power"])
                                  * stamina_damage_mult(p_stam)
                                  * hurt_damage_mult(ph) * plan_dealt))
                chin_f = max(0.55, min(1.0, 1.0 - oa["chin"] / 220.0))
                def_f = max(0.50, min(1.0,
                               chin_f * durability_factor(oa["durability"])))
                dealt = max(1, round(dmg * def_f))
                if clinch_ctrl < 0:
                    dealt = max(1, round(dealt * CLINCH_DAMAGE_MULT))
                if ev["o_cut"]:
                    dealt = max(1, round(dealt * 1.1))
                oh -= dealt
                p_dmg += dealt
                act, mult = pick_action(BIG_ACTIONS if big else NORMAL_ACTIONS, rng)
                kd = False
                if new_model:
                    if rng.random() < kd_chance_new(
                            big, mult, pa["power"], pa["killer"],
                            oa["chin"], oa["durability"], max(oh, 0), o_traits,
                            o_stam, stamina_damage_mult(p_stam)):
                        kd = True
                else:
                    if big and 0 < oh <= 35:
                        kd = True
                if kd:
                    oh -= 12 if not new_model else 8
                    if new_model:
                        p_dmg += 8  # v2: the fall is damage dealt
                    o_kds += 1
                    ev["kd_on_opp"] += 1
                    ev["counts"] += 1
                    if new_model:
                        if rng.random() < beat_count_chance(
                                oa["chin"], oa["heart"], oa["recovery"],
                                max(oh, 0), o_kds - 1):
                            ev["beats"] += 1
                            oh -= 5
                            p_dmg += 5  # v2: the rise is damage dealt
                            o_stam = max(5, o_stam - 10)
                            if o_kds >= 3:
                                ev["method"] = "TKO"
                                ev["rounds"] = rnd
                                return finish_lingering(ev, rng)
                        else:
                            ev["count_outs"] += 1
                            ev["method"] = "KO"
                            ev["rounds"] = rnd
                            return finish_lingering(ev, rng)
                    else:
                        if o_kds >= 3:
                            ev["method"] = "TKO"
                            ev["rounds"] = rnd
                            return finish_lingering(ev, rng)
                # opponent cut / swelling (new model only; old: never)
                if new_model and big and oh < 80 and not ev["o_cut"] and rng.random() < 0.03:
                    ev["o_cut"] = True
                if new_model and big and oh < 50 and not ev["o_swell"] \
                        and rng.random() < 0.04:
                    ev["o_swell"] = True
                # referee stoppage: big punch, already badly hurt, nearly gone
                if new_model and big and 0 < oh <= 10 and ev["kd_on_opp"] > 0:
                    ev["ref_stop"] = True
                    ev["method"] = "TKO"
                    ev["rounds"] = rnd
                    return finish_lingering(ev, rng)
                if oh <= 0:
                    ev["method"] = "KO"
                    ev["rounds"] = rnd
                    return finish_lingering(ev, rng)
            # ---- opponent attacks ----
            # (No Slow Starter term: opponents carry no such trait in the
            # Kotlin engine; only the player's own trait slows the player.)
            hc = (0.45 + (oa["accuracy"] + oa["speed"] - pa["defence"]
                          - pa["speed"]) * 0.004)
            # v2.3 (item 52): the same stamina/hurt maths, mirrored.
            # The round plan never touches the opponent.
            hc -= stamina_hit_penalty(o_stam) + hurt_hit_penalty(oh)
            hc += victim_vulnerability(p_stam, ph)
            if ev["o_swell"]:
                hc -= 0.03
            hc = max(0.15, min(0.85, hc))
            if rng.random() < hc:
                big = rng.random() < 0.14
                base = rng.randint(9, 15) if big else rng.randint(3, 8)
                # v2.3: a tired or hurt opponent hits softer; the plan
                # scales the damage the PLAYER takes.
                dmg = max(1, round(base * power_factor(oa["power"])
                                  * stamina_damage_mult(o_stam)
                                  * hurt_damage_mult(oh) * plan_taken))
                chin_f = max(0.55, min(1.0, 1.0 - pa["chin"] / 220.0))
                def_f = max(0.50, min(1.0,
                               chin_f * durability_factor(pa["durability"])))
                dealt = max(1, round(dmg * def_f))
                if clinch_ctrl > 0:
                    dealt = max(1, round(dealt * CLINCH_DAMAGE_MULT))
                if "IRON_CHIN" in p_traits:
                    dealt = max(1, round(dealt * 0.7))
                if "GLASS_JAW" in p_traits:
                    dealt = round(dealt * 1.4)
                if ev["p_cut"]:
                    dealt = max(1, round(dealt * 1.1))
                ph -= dealt
                o_dmg += dealt
                act, mult = pick_action(BIG_ACTIONS if big else NORMAL_ACTIONS, rng)
                kd = False
                if new_model:
                    if rng.random() < kd_chance_new(
                            big, mult, oa["power"], oa["killer"],
                            pa["chin"], pa["durability"], max(ph, 0), p_traits,
                            p_stam, stamina_damage_mult(o_stam)):
                        kd = True
                else:
                    if big and 0 < ph <= 35:
                        kd = True
                if kd:
                    ph -= 12 if not new_model else 8
                    if new_model:
                        o_dmg += 8  # v2: the fall is damage dealt
                    p_kds += 1
                    ev["kd_on_player"] += 1
                    ev["counts"] += 1
                    if new_model:
                        if rng.random() < beat_count_chance(
                                pa["chin"], pa["heart"], pa["recovery"],
                                max(ph, 0), p_kds - 1):
                            ev["beats"] += 1
                            ph -= 5
                            o_dmg += 5  # v2: the rise is damage dealt
                            p_stam = max(5, p_stam - 10)
                            if p_kds >= 3:
                                ev["method"] = "TKO"
                                ev["rounds"] = rnd
                                return finish_lingering(ev, rng)
                        else:
                            ev["count_outs"] += 1
                            ev["method"] = "KO"
                            ev["rounds"] = rnd
                            return finish_lingering(ev, rng)
                    else:
                        if p_kds >= 3:
                            ev["method"] = "TKO"
                            ev["rounds"] = rnd
                            return finish_lingering(ev, rng)
                if big and ph < 80 and not ev["p_cut"] and rng.random() < 0.03:
                    ev["p_cut"] = True
                if new_model and big and ph < 50 and not ev["p_swell"] \
                        and rng.random() < 0.04:
                    ev["p_swell"] = True
                if ph <= 0:
                    ev["method"] = "KO"
                    ev["rounds"] = rnd
                    return finish_lingering(ev, rng)
                # doctor stoppage on the player's cut (old model too)
                if ev["p_cut"] and 0 < ph < 30 and rng.random() < 0.25:
                    ev["doctor_stop"] = True
                    ev["method"] = "TKO"
                    ev["rounds"] = rnd
                    return finish_lingering(ev, rng)
                if new_model and ev["o_cut"] and 0 < oh < 30 and rng.random() < 0.25:
                    ev["doctor_stop"] = True
                    ev["method"] = "TKO"
                    ev["rounds"] = rnd
                    return finish_lingering(ev, rng)
            # ---- v2.3: stamina drains every exchange (Kotlin NATURAL
            # 6/6 = 1 for the player, 1 for the opponent). A round plan
            # multiplies the player's cost, with the same fractional
            # carry as FightSim.kt so 0.6x really saves stamina.
            # The mirror emits no lines, so there is no GASSED line
            # here — the gassed effect is in the maths above.
            if round_plan is not None:
                raw = 1.0 * plan_stam + p_stam_cost_carry
                cost = int(raw)
                p_stam_cost_carry = raw - cost
                p_stam = max(5, p_stam - cost)
            else:
                p_stam = max(5, p_stam - 1)
            o_stam = max(5, o_stam - 1)
        # ---- round scoring (mirror of FightSim.kt) ----
        if new_model:
            rw, cards = score_round_new(p_dmg, o_dmg, p_kds, o_kds,
                                        ph, oh, p_stam, o_stam, rng)
        else:
            rw, cards = score_round_old(p_dmg, o_dmg, p_kds, o_kds, rng)
        ev["dmg_p"] += p_dmg
        ev["dmg_o"] += o_dmg
        if rw == 1:
            ev["true_rounds_p"] += 1
        elif rw == -1:
            ev["true_rounds_o"] += 1
        rc_p = rc_o = 0
        for j, (ps, os_) in enumerate(cards):
            ev["judge_p"][j] += ps
            ev["judge_o"][j] += os_
            if ps > os_:
                rc_p += 1
            else:
                rc_o += 1
        if rc_p >= 2:
            ev["rounds_p"] += 1
        elif rc_o >= 2:
            ev["rounds_o"] += 1
        # A knockdown round must go to the man who scored it, on all
        # three cards. Any violation is a scoring bug, not noise.
        if o_kds > p_kds and any(ps <= os_ for ps, os_ in cards):
            ev["kd_violations"] += 1
        if p_kds > o_kds and any(os_ <= ps for ps, os_ in cards):
            ev["kd_violations"] += 1
        # between rounds
        ph = min(100, ph + pa["recovery"] // 8)
        oh = min(100, oh + oa["recovery"] // 8)
        p_stam = min(100, p_stam + 8 + pa["recovery"] // 6)
        o_stam = min(100, o_stam + 8 + oa["recovery"] // 6)
    # ---- decision (only fights that go the distance) ----
    if ev["method"] == "DECISION":
        winner, robbery = decide(ev["judge_p"], ev["judge_o"],
                                 ev["rounds_p"], ev["rounds_o"], rng)
        ev["dec_winner"] = winner
        ev["robbery"] = robbery
        ev["true_winner"] = (1 if ev["true_rounds_p"] > ev["true_rounds_o"]
                             else -1 if ev["true_rounds_o"] > ev["true_rounds_p"]
                             else 0)
        ev["dmg_winner"] = (1 if ev["dmg_p"] > ev["dmg_o"]
                            else -1 if ev["dmg_o"] > ev["dmg_p"] else 0)
    return finish_lingering(ev, rng)


def run(new_model, seed=7):
    rng = random.Random(seed)
    print(("NEW MODEL" if new_model else "OLD MODEL") + f" — {N} fights each, NORMAL, 10 rounds")
    print(f"{'archetype':28} {'fights w/ KD':>12} {'KD/fight':>9} "
          f"{'KD on opp':>9} {'KD on you':>9} {'count-outs':>10} {'beat%':>6} "
          f"{'injury':>7} {'lingering':>9}")
    print(f"{'':28} {'decisions':>12} {'dec agrees':>9} "
          f"{'clear agree':>9} {'robberies':>9} {'KD viol':>9}")
    for name, (pa, oa, pt, ot) in ARCHETYPES.items():
        tot_kd = tot_inj = tot_co = tot_counts = tot_beats = tot_ling = 0
        tot_ko = tot_kp = 0
        fights_with_kd = 0
        dec_n = dec_agree = clear_n = clear_agree = rob_n = kd_viol = 0
        clear_wrong = clear_draw = 0
        for _ in range(N):
            ev = simulate_one(pa, oa, pt, ot, new_model, rng)
            kds = ev["kd_on_opp"] + ev["kd_on_player"]
            tot_kd += kds
            tot_ko += ev["kd_on_opp"]
            tot_kp += ev["kd_on_player"]
            if kds > 0:
                fights_with_kd += 1
            inj = (ev["p_cut"] or ev["o_cut"] or ev["p_swell"] or ev["o_swell"])
            tot_inj += 1 if inj else 0
            tot_co += ev["count_outs"]
            tot_counts += ev["counts"]
            tot_beats += ev["beats"]
            tot_ling += 1 if ev.get("lingering") else 0
            kd_viol += ev["kd_violations"]
            if ev["method"] == "DECISION":
                dec_n += 1
                tw, dw, w = ev["true_winner"], ev["dmg_winner"], ev["dec_winner"]
                if tw != 0 and tw == dw:
                    clear_n += 1
                    if w == tw:
                        clear_agree += 1
                    elif w == 0:
                        clear_draw += 1
                    else:
                        clear_wrong += 1
                if w == tw and w != 0:
                    dec_agree += 1
                if ev["robbery"]:
                    rob_n += 1
        beat_pct = (100.0 * tot_beats / tot_counts) if tot_counts else 0.0
        print(f"{name:28} {100.0*fights_with_kd/N:11.1f}% {tot_kd/N:9.2f} "
              f"{tot_ko/N:9.2f} {tot_kp/N:9.2f} "
              f"{100.0*tot_co/N:9.1f}% {beat_pct:5.1f}% "
              f"{100.0*tot_inj/N:6.1f}% {100.0*tot_ling/N:8.1f}%")
        print(f"{'':28} {dec_n:12d} {100.0*dec_agree/max(dec_n, 1):8.1f}% "
              f"{100.0*clear_agree/max(clear_n, 1):8.1f}% "
              f"{100.0*rob_n/max(dec_n, 1):8.1f}% {kd_viol:9d}")
        print(f"{'':28} {'clear fights':>12} {'wrong winner':>9} "
              f"{'draws':>9}")
        print(f"{'':28} {clear_n:12d} {100.0*clear_wrong/max(clear_n, 1):8.1f}% "
              f"{100.0*clear_draw/max(clear_n, 1):8.1f}%")
    print()


if __name__ == "__main__":
    run(False)
    run(True)
