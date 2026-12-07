#!/usr/bin/env python3
"""Headless mirror of FightSim.kt knockdown / count / injury logic.

Mirrors the Kotlin formulas (hit chance, damage, chin factor, traits,
3-KD TKO, cut, between-round recovery) so knockdown and injury rates can
be measured BEFORE and AFTER the v2 tuning without running the app.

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


def kd_chance_new(is_big, punch_mult, power, killer, chin, dur, health, traits):
    """Multiplicative: a jab almost never drops a man, a big uppercut
    from a puncher onto a hurt, weak chin does. Per landed punch."""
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
    return max(0.002, min(0.20, c))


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


def simulate_one(pa, oa, p_traits, o_traits, new_model, rng):
    """Returns dict of fight events."""
    ph, oh = 100, 100
    p_stam, o_stam = 100, 100
    ev = dict(kd_on_opp=0, kd_on_player=0, count_outs=0, beats=0,
              counts=0, p_cut=False, o_cut=False, p_swell=False,
              o_swell=False, ref_stop=False, doctor_stop=False,
              method="DECISION", rounds=ROUNDS)
    for rnd in range(1, ROUNDS + 1):
        p_kds = o_kds = 0
        p_hurt_shown = o_hurt_shown = False
        for _ in range(EXCHANGES):
            # ---- player attacks ----
            hc = (0.45 + (pa["accuracy"] + pa["speed"] - oa["defence"]
                          - oa["speed"]) * 0.004 - 0.03)  # slugger evasion approx
            if ev["p_swell"]:
                hc -= 0.03
            hc = max(0.15, min(0.85, hc))
            if "IRON_CHIN" in o_traits:
                pass
            if rng.random() < hc:
                big = rng.random() < 0.16
                base = rng.randint(10, 16) if big else rng.randint(3, 8)
                dmg = max(1, round(base * 1.0))
                chin_f = max(0.55, min(1.0, 1.0 - oa["chin"] / 220.0))
                dealt = max(1, round(dmg * chin_f))
                if ev["o_cut"]:
                    dealt = max(1, round(dealt * 1.1))
                oh -= dealt
                act, mult = pick_action(BIG_ACTIONS if big else NORMAL_ACTIONS, rng)
                kd = False
                if new_model:
                    if rng.random() < kd_chance_new(
                            big, mult, pa["power"], pa["killer"],
                            oa["chin"], oa["durability"], max(oh, 0), o_traits):
                        kd = True
                else:
                    if big and 0 < oh <= 35:
                        kd = True
                if kd:
                    oh -= 12 if not new_model else 8
                    o_kds += 1
                    ev["kd_on_opp"] += 1
                    ev["counts"] += 1
                    if new_model:
                        if rng.random() < beat_count_chance(
                                oa["chin"], oa["heart"], oa["recovery"],
                                max(oh, 0), o_kds - 1):
                            ev["beats"] += 1
                            oh -= 5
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
            hc = (0.45 + (oa["accuracy"] + oa["speed"] - pa["defence"]
                          - pa["speed"]) * 0.004)
            if ev["o_swell"]:
                hc -= 0.03
            hc = max(0.15, min(0.85, hc))
            if rng.random() < hc:
                big = rng.random() < 0.14
                base = rng.randint(9, 15) if big else rng.randint(3, 8)
                dmg = max(1, round(base * 1.0))
                chin_f = max(0.55, min(1.0, 1.0 - pa["chin"] / 220.0))
                dealt = max(1, round(dmg * chin_f))
                if "IRON_CHIN" in p_traits:
                    dealt = max(1, round(dealt * 0.7))
                if "GLASS_JAW" in p_traits:
                    dealt = round(dealt * 1.4)
                if ev["p_cut"]:
                    dealt = max(1, round(dealt * 1.1))
                ph -= dealt
                act, mult = pick_action(BIG_ACTIONS if big else NORMAL_ACTIONS, rng)
                kd = False
                if new_model:
                    if rng.random() < kd_chance_new(
                            big, mult, oa["power"], oa["killer"],
                            pa["chin"], pa["durability"], max(ph, 0), p_traits):
                        kd = True
                else:
                    if big and 0 < ph <= 35:
                        kd = True
                if kd:
                    ph -= 12 if not new_model else 8
                    p_kds += 1
                    ev["kd_on_player"] += 1
                    ev["counts"] += 1
                    if new_model:
                        if rng.random() < beat_count_chance(
                                pa["chin"], pa["heart"], pa["recovery"],
                                max(ph, 0), p_kds - 1):
                            ev["beats"] += 1
                            ph -= 5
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
        # between rounds
        ph = min(100, ph + pa["recovery"] // 8)
        oh = min(100, oh + oa["recovery"] // 8)
        p_stam = min(100, p_stam + 8 + pa["recovery"] // 6)
        o_stam = min(100, o_stam + 8 + oa["recovery"] // 6)
    return finish_lingering(ev, rng)


def run(new_model, seed=7):
    rng = random.Random(seed)
    print(("NEW MODEL" if new_model else "OLD MODEL") + f" — {N} fights each, NORMAL, 10 rounds")
    print(f"{'archetype':28} {'fights w/ KD':>12} {'KD/fight':>9} "
          f"{'KD on opp':>9} {'KD on you':>9} {'count-outs':>10} {'beat%':>6} "
          f"{'injury':>7} {'lingering':>9}")
    for name, (pa, oa, pt, ot) in ARCHETYPES.items():
        tot_kd = tot_inj = tot_co = tot_counts = tot_beats = tot_ling = 0
        tot_ko = tot_kp = 0
        fights_with_kd = 0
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
        beat_pct = (100.0 * tot_beats / tot_counts) if tot_counts else 0.0
        print(f"{name:28} {100.0*fights_with_kd/N:11.1f}% {tot_kd/N:9.2f} "
              f"{tot_ko/N:9.2f} {tot_kp/N:9.2f} "
              f"{100.0*tot_co/N:9.1f}% {beat_pct:5.1f}% "
              f"{100.0*tot_inj/N:6.1f}% {100.0*tot_ling/N:8.1f}%")
    print()


if __name__ == "__main__":
    run(False)
    run(True)
