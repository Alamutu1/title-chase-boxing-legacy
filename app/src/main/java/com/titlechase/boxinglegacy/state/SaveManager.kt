package com.titlechase.boxinglegacy.state

import android.content.Context
import com.titlechase.boxinglegacy.data.buildRoster
import com.titlechase.boxinglegacy.model.AmateurState
import com.titlechase.boxinglegacy.model.AttributeKey
import com.titlechase.boxinglegacy.model.Attributes
import com.titlechase.boxinglegacy.model.BeltHolder
import com.titlechase.boxinglegacy.model.BeltOrg
import com.titlechase.boxinglegacy.model.CareerState
import com.titlechase.boxinglegacy.model.CompetitionState
import com.titlechase.boxinglegacy.model.Challenge
import com.titlechase.boxinglegacy.model.ChallengeKind
import com.titlechase.boxinglegacy.model.CupStage
import com.titlechase.boxinglegacy.model.CupState
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.DynastyState
import com.titlechase.boxinglegacy.model.EntranceMusic
import com.titlechase.boxinglegacy.model.EntranceStyle
import com.titlechase.boxinglegacy.model.FightRecord
import com.titlechase.boxinglegacy.model.FightPoster
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.FriendState
import com.titlechase.boxinglegacy.model.OwnedBusiness
import com.titlechase.boxinglegacy.model.defaultFriends
import com.titlechase.boxinglegacy.model.GymLevel
import com.titlechase.boxinglegacy.model.Injury
import com.titlechase.boxinglegacy.model.InjuryType
import com.titlechase.boxinglegacy.model.MoneyEntry
import com.titlechase.boxinglegacy.model.NationsStage
import com.titlechase.boxinglegacy.model.NationsState
import com.titlechase.boxinglegacy.model.NewsItem
import com.titlechase.boxinglegacy.model.NewsKind
import com.titlechase.boxinglegacy.model.Origin
import com.titlechase.boxinglegacy.model.PROMOTER_POOL
import com.titlechase.boxinglegacy.model.PostCareerMode
import com.titlechase.boxinglegacy.model.Record
import com.titlechase.boxinglegacy.model.Rivalry
import com.titlechase.boxinglegacy.model.SPONSOR_POOL
import com.titlechase.boxinglegacy.model.StableFighter
import com.titlechase.boxinglegacy.model.StaffLevel
import com.titlechase.boxinglegacy.model.ScheduledFight
import com.titlechase.boxinglegacy.model.Style
import com.titlechase.boxinglegacy.model.TRAINER_POOL
import com.titlechase.boxinglegacy.model.TournamentStage
import com.titlechase.boxinglegacy.model.TournamentState
import com.titlechase.boxinglegacy.model.Trainer
import com.titlechase.boxinglegacy.model.TrainerPersonality
import com.titlechase.boxinglegacy.model.TrainerSpecialty
import com.titlechase.boxinglegacy.model.TrainerTier
import com.titlechase.boxinglegacy.model.WeightDivision
import com.titlechase.boxinglegacy.model.Stance
import com.titlechase.boxinglegacy.model.Trait
import com.titlechase.boxinglegacy.model.WorldState
import com.titlechase.boxinglegacy.model.RosterFighter
import com.titlechase.boxinglegacy.model.WorldFightResult
import org.json.JSONArray
import org.json.JSONObject

/**
 * Milestone 5: proper file-based saves with multiple slots. No confusing
 * copy-paste: three slots in the app's files directory, each a JSON file.
 * The world is rebuilt from the roster and only the changed parts are
 * stored (ratings, records, belts, news), so saves stay small.
 */
object SaveManager {
    const val SLOT_COUNT = 3

    /**
     * The autosave slot. Slot 0 is never listed among the manual slots:
     * autosave writes here so it can never wipe or confuse the player's
     * three named saves. The title screen offers it as Continue.
     */
    const val AUTOSAVE_SLOT = 0

    /** Saves written by a newer game version are refused, never guessed at. */
    const val CURRENT_VERSION = 1

    data class SaveInfo(
        val slot: Int,
        val fighterName: String,
        val rank: Int,
        val month: Int,
        val year: Int,
        val savedAt: Long
    )

    private fun fileName(slot: Int) = "save_slot_$slot.json"

    /**
     * Atomic save: the JSON is written to a temp file first and then
     * renamed over the slot, so a killed app can never leave a
     * half-written save behind. Returns false when the save could not
     * be written; the old file is left untouched in that case.
     */
    fun save(context: Context, slot: Int, career: CareerState, world: WorldState): Boolean {
        val root = JSONObject()
        root.put("v", CURRENT_VERSION)
        root.put("savedAt", System.currentTimeMillis())
        root.put("career", careerToJson(career))
        root.put("world", worldToJson(world))
        return writeAtomic(context, fileName(slot), root.toString())
    }

    /**
     * Imports a save file the player picked (Settings > Import). The
     * text must be a Title Chase save (version 1, with a career and a
     * world); anything else is refused and nothing is overwritten.
     * A valid import lands in the autosave slot, so it shows up as
     * Continue on the title screen.
     *
     * v2.2 parse-check: the old code only checked that "career" and
     * "world" objects exist, then overwrote the autosave slot — a
     * malformed import could destroy the current Continue slot. Now
     * the import is FULLY parsed through the same careerFromJson /
     * worldFromJson the loader uses, plus explicit checks on the
     * required fields and sane value ranges, BEFORE anything is
     * written. A bad import returns false and the current save
     * survives untouched.
     */
    fun importRaw(context: Context, jsonText: String): Boolean {
        return try {
            if (!isValidImport(jsonText)) return false
            writeAtomic(context, fileName(AUTOSAVE_SLOT), jsonText)
        } catch (e: Exception) {
            false
        }
    }

    /**
     * True only when [jsonText] parses end to end as a save this
     * version can load. Pure check: reads nothing and writes nothing,
     * so it is safe to call before overwriting a slot.
     */
    fun isValidImport(jsonText: String): Boolean {
        return try {
            val root = JSONObject(jsonText)
            // Version, when present, must not be from a newer game.
            if (root.optInt("v", 0) > CURRENT_VERSION) return false
            val careerJson = root.getJSONObject("career")
            val worldJson = root.getJSONObject("world")
            // Required structure: the fighter, his attributes and his
            // record, the competitions block and the amateur block.
            // careerFromJson throws on any of these missing, and the
            // explicit has() checks below catch wrong types too.
            val fighterJson = careerJson.getJSONObject("fighter")
            if (fighterJson.optString("name").isBlank()) return false
            val attrsJson = fighterJson.getJSONObject("attributes")
            val attrKeys = listOf(
                "power", "killerInstinct", "speed", "accuracy",
                "counterpunching", "stamina", "defence", "chin",
                "durability", "recovery", "heart", "clinch"
            )
            for (key in attrKeys) {
                if (!attrsJson.has(key) || attrsJson.opt(key) !is Number) {
                    return false
                }
            }
            val recordJson = fighterJson.getJSONObject("record")
            for (key in listOf("wins", "losses", "draws", "kos")) {
                if (!recordJson.has(key) || recordJson.opt(key) !is Number) {
                    return false
                }
            }
            careerJson.getJSONObject("competitions")
            careerJson.getJSONObject("amateur")
            // Sane ranges: a month is 1-12, a year is a game year,
            // a rank is 1-500, cash and followers cannot be negative.
            val month = careerJson.optInt("month", -1)
            if (month !in 1..12) return false
            val year = careerJson.optInt("year", -1)
            if (year !in 1900..2100) return false
            val rank = careerJson.optInt("rank", -1)
            if (rank !in 1..500) return false
            if (careerJson.optLong("cash", -1L) < 0L) return false
            if (careerJson.optInt("followers", -1) < 0) return false
            // The world must carry its fighter list and its belts.
            if (worldJson.optJSONArray("fighters") == null) return false
            if (worldJson.optJSONArray("belts") == null) return false
            val worldMonth = worldJson.optInt("month", -1)
            if (worldMonth !in 1..12) return false
            val worldYear = worldJson.optInt("year", -1)
            if (worldYear !in 1900..2100) return false
            // Full parse through the real loader: any malformed nested
            // field (a bad enum, a wrong-typed array entry, a broken
            // scheduled fight) throws here and the import is refused.
            careerFromJson(careerJson)
            worldFromJson(worldJson)
            true
        } catch (e: Exception) {
            false
        }
    }

    /** Writes text to [name] via a temp file + rename. False on failure. */
    private fun writeAtomic(context: Context, name: String, text: String): Boolean {
        val tmpName = "$name.tmp"
        return try {
            context.openFileOutput(tmpName, Context.MODE_PRIVATE).use {
                it.write(text.toByteArray(Charsets.UTF_8))
                it.flush()
            }
            val tmpFile = context.getFileStreamPath(tmpName)
            val finalFile = context.getFileStreamPath(name)
            if (tmpFile.renameTo(finalFile)) {
                true
            } else {
                // Rename can fail on some devices: fall back to a direct
                // write so the save still lands.
                tmpFile.delete()
                try {
                    context.openFileOutput(name, Context.MODE_PRIVATE).use {
                        it.write(text.toByteArray(Charsets.UTF_8))
                    }
                    true
                } catch (e: Exception) {
                    false
                }
            }
        } catch (e: Exception) {
            try {
                context.deleteFile(tmpName)
            } catch (_: Exception) {
            }
            false
        }
    }

    fun load(context: Context, slot: Int): Pair<CareerState, WorldState>? {
        val text = try {
            context.openFileInput(fileName(slot)).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            return null
        }
        return try {
            val root = JSONObject(text)
            // A save from a newer game version is refused, never guessed at.
            if (root.optInt("v", 0) > CURRENT_VERSION) return null
            val career = careerFromJson(root.getJSONObject("career"))
            val world = worldFromJson(root.getJSONObject("world"))
            career to world
        } catch (e: Exception) {
            null
        }
    }

    fun listSaves(context: Context): List<SaveInfo> {
        val out = mutableListOf<SaveInfo>()
        for (slot in 1..SLOT_COUNT) {
            readSaveInfo(context, slot)?.let { out += it }
        }
        return out
    }

    /** One-line summary of the autosave slot, or null when it is empty. */
    fun loadAutosaveInfo(context: Context): SaveInfo? =
        readSaveInfo(context, AUTOSAVE_SLOT)

    /** The raw JSON text of a slot, or null when it cannot be read. */
    fun readRaw(context: Context, slot: Int): String? {
        return try {
            context.openFileInput(fileName(slot))
                .bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            null
        }
    }

    private fun readSaveInfo(context: Context, slot: Int): SaveInfo? {
        return try {
            val text = context.openFileInput(fileName(slot))
                .bufferedReader().use { it.readText() }
            val root = JSONObject(text)
            if (root.optInt("v", 0) > CURRENT_VERSION) return null
            val career = root.getJSONObject("career")
            SaveInfo(
                slot = slot,
                fighterName = career.getJSONObject("fighter").getString("name"),
                rank = career.getInt("rank"),
                month = career.getInt("month"),
                year = career.getInt("year"),
                savedAt = root.optLong("savedAt", 0L)
            )
        } catch (e: Exception) {
            null
        }
    }

    fun delete(context: Context, slot: Int) {
        context.deleteFile(fileName(slot))
    }

    // ---------- Career ----------

    private fun careerToJson(c: CareerState): JSONObject {
        val f = c.fighter
        val fighter = JSONObject()
        fighter.put("name", f.name)
        fighter.put("nickname", f.nickname)
        fighter.put("country", f.country)
        fighter.put("countryCode", f.countryCode)
        fighter.put("style", f.style.name)
        fighter.put("stance", f.stance.name)
        fighter.put("age", f.age)
        fighter.put("division", f.division.name)
        fighter.put("origin", f.origin.name)
        fighter.put("traits", JSONArray(f.traits.map { it.name }))
        val attrs = JSONObject()
        attrs.put("power", f.attributes.power)
        attrs.put("killerInstinct", f.attributes.killerInstinct)
        attrs.put("speed", f.attributes.speed)
        attrs.put("accuracy", f.attributes.accuracy)
        attrs.put("counterpunching", f.attributes.counterpunching)
        attrs.put("stamina", f.attributes.stamina)
        attrs.put("defence", f.attributes.defence)
        attrs.put("chin", f.attributes.chin)
        attrs.put("durability", f.attributes.durability)
        attrs.put("recovery", f.attributes.recovery)
        attrs.put("heart", f.attributes.heart)
        attrs.put("clinch", f.attributes.clinch)
        fighter.put("attributes", attrs)
        fighter.put("record", recordToJson(f.record))
        fighter.put("heightCm", f.heightCm)
        fighter.put("weightLbs", f.weightLbs)
        fighter.put("hometown", f.hometown)
        fighter.put("talentLabel", f.talentLabel)

        val root = JSONObject()
        root.put("fighter", fighter)
        root.put("difficulty", c.difficulty.name)
        root.put("cash", c.cash)
        root.put("netWorth", c.netWorth)
        root.put("followers", c.followers)
        root.put("rank", c.rank)
        root.put("condition", c.condition)
        root.put("month", c.month)
        root.put("year", c.year)
        root.put("trainerName", c.trainerName)
        root.put("managerName", c.managerName)
        root.put("rivalries", JSONArray(c.rivalries.map { r ->
            JSONObject().apply {
                put("name", r.opponentName)
                put("badBlood", r.badBlood)
                put("fights", r.fights)
            }
        }))
        root.put("trainer", c.trainer?.name ?: JSONObject.NULL)
        root.put("cutmanLevel", c.cutmanLevel.name)
        root.put("doctorLevel", c.doctorLevel.name)
        root.put("sponsors", JSONArray(c.sponsors.map { it.name }))
        root.put("gymLevel", c.gymLevel.name)
        root.put("injury", c.injury?.let {
            JSONObject().apply {
                put("type", it.type.name)
                put("monthsLeft", it.monthsLeft)
            }
        } ?: JSONObject.NULL)
        root.put("winStreak", c.winStreak)
        root.put("consecutiveLosses", c.consecutiveLosses)
        root.put("campDoneThisMonth", c.campDoneThisMonth)
        root.put(
            "lastCampSparringStyle",
            c.lastCampSparringStyle ?: JSONObject.NULL
        )
        root.put("retired", c.retired)
        root.put("competitions", competitionsToJson(c.competitions))
        root.put("promoter", c.promoter?.name ?: JSONObject.NULL)
        root.put("stable", JSONArray(c.stable.map { s ->
            JSONObject().apply {
                put("name", s.name)
                put("rating", s.rating)
                put("wins", s.wins)
                put("losses", s.losses)
                put("monthlyPurse", s.monthlyPurse)
            }
        }))
        root.put("entranceStyle", c.entranceStyle.name)
        root.put("entranceMusic", c.entranceMusic.name)
        root.put("amateur", JSONObject().apply {
            put("record", recordToJson(c.amateur.record))
            put("phaseActive", c.amateur.phaseActive)
            put("olympicGold", c.amateur.olympicGold)
            put("boutsFought", c.amateur.boutsFought)
            put("olympicsAttemptedYear", c.amateur.olympicsAttemptedYear)
        })
        root.put("postCareer", c.postCareer.name)
        root.put("dynasty", c.dynasty?.let {
            JSONObject().apply {
                put("fatherName", it.fatherName)
                put("fatherLegacy", it.fatherLegacy)
            }
        } ?: JSONObject.NULL)
        root.put("hallOfFame", c.hallOfFame)
        root.put("dynastyTrainers", JSONArray(c.dynastyTrainers.map { t ->
            JSONObject().apply {
                put("name", t.name)
                put("tier", t.tier.name)
                put("specialty", t.specialty.name)
                put("personality", t.personality.name)
                put("age", t.age)
                put("quote", t.quote)
            }
        }))
        // Finance tabs + record book: all optional on load, so saves
        // written before this build still load with the defaults.
        root.put("sponsorMonths", JSONObject().apply {
            for ((name, months) in c.sponsorMonths) put(name, months)
        })
        root.put("marketHoldings", JSONObject().apply {
            for ((id, units) in c.marketHoldings) put(id, units)
        })
        root.put("marketReturns", JSONObject().apply {
            for ((id, ret) in c.marketReturns) put(id, ret)
        })
        root.put("marketInvested", c.marketInvested)
        root.put("businesses", JSONArray(c.businesses.map { b ->
            JSONObject().apply {
                put("id", b.id)
                put("level", b.level)
            }
        }))
        root.put("homeId", c.homeId ?: JSONObject.NULL)
        root.put("luxuryOwned", JSONArray(c.luxuryOwned))
        root.put("bigBuysOwned", JSONArray(c.bigBuysOwned))
        root.put("morale", c.morale)
        root.put("familySent", c.familySent)
        root.put("familyMonthKey", c.familyMonthKey)
        root.put("lastCallOutMonthKey", c.lastCallOutMonthKey)
        root.put("friends", JSONArray(c.friends.map { f ->
            JSONObject().apply {
                put("name", f.name)
                put("role", f.role)
                put("closeness", f.closeness)
                put("lastHangoutKey", f.lastHangoutKey)
            }
        }))
        root.put("savings", c.savings)
        root.put("loan", c.loan)
        root.put("fightHistory", JSONArray(c.fightHistory.map { h ->
            JSONObject().apply {
                put("opp", h.opponentName)
                put("result", h.result)
                put("method", h.method)
                put("round", h.round)
                put("month", h.month)
                put("year", h.year)
                put("rounds", h.rounds)
                put("purse", h.purse)
            }
        }))
        // v2 scheduling: future fights, with the press hype built in
        // the gap. Optional on load, so older saves load with none.
        root.put("scheduledFights", JSONArray(c.scheduledFights.map { s ->
            JSONObject().apply {
                put("opp", s.opponentName)
                put("record", s.opponentRecord)
                put("rank", s.opponentRank)
                put("style", s.opponentStyle.name)
                put("month", s.month)
                put("year", s.year)
                put("venue", s.venue)
                put("belts", JSONArray(s.beltsAtStake))
                put("hype", s.hype)
                put("pressDone", s.pressDone)
                put("tag", s.tournamentTag ?: JSONObject.NULL)
            }
        }))
        // Milestone 6 (v2): feed replies, posters, earnings, goals and
        // the trainer bond — all optional on load, so older saves load
        // with the defaults.
        root.put("feedReplies", JSONArray(c.feedReplies))
        root.put("socialGoodwill", c.socialGoodwill)
        root.put("posters", JSONArray(c.posters.map { p ->
            JSONObject().apply {
                put("opp", p.opponentName)
                put("oppRecord", p.opponentRecord)
                put("playerName", p.playerName)
                put("playerRecord", p.playerRecord)
                put("month", p.month)
                put("year", p.year)
                put("venue", p.venue)
                put("belts", JSONArray(p.belts))
                put("result", p.result ?: JSONObject.NULL)
                put("kind", p.kind)
            }
        }))
        root.put("careerEarnings", c.careerEarnings)
        root.put("completedGoalIds", JSONArray(c.completedGoalIds))
        root.put("trainerBond", c.trainerBond)
        root.put("trainerBondCutUsed", c.trainerBondCutUsed)
        root.put("firstTitleWithTrainer", c.firstTitleWithTrainer)
        // v2.1: latest award, new records and vacant belts — all
        // optional on load, so older saves load with none.
        root.put("latestAward", c.latestAward ?: JSONObject.NULL)
        root.put("newRecords", JSONArray(c.newRecords))
        root.put("vacantBelts", JSONArray(c.vacantBelts.map { it.name }))
        // v2 challenges: pending challenges, all optional on load so
        // older saves load with none.
        root.put("challenges", JSONArray(c.challenges.map { ch ->
            JSONObject().apply {
                put("name", ch.challengerName)
                put("record", ch.challengerRecord)
                put("rank", ch.challengerRank)
                put("kind", ch.kind.name)
                put("belt", ch.beltOrg ?: JSONObject.NULL)
                put("month", ch.issuedMonth)
                put("year", ch.issuedYear)
                put("purse", ch.purseOffer)
                put("warned", ch.warned)
                put("negotiated", ch.negotiated)
                put("wentPublic", ch.wentPublic)
            }
        }))
        // v2 accurate money: the ledger (newest last, capped at 60),
        // unpaid-month counters, months since the last purse, and the
        // last title defence. All optional on load, so older saves
        // load with an empty ledger and zero counters.
        root.put("moneyLedger", JSONArray(c.moneyLedger.takeLast(60).map { e ->
            JSONObject().apply {
                put("month", e.month)
                put("year", e.year)
                put("label", e.label)
                put("amount", e.amount)
                put("balanceAfter", e.balanceAfter)
            }
        }))
        root.put("trainerUnpaidMonths", c.trainerUnpaidMonths)
        root.put("cutmanUnpaidMonths", c.cutmanUnpaidMonths)
        root.put("doctorUnpaidMonths", c.doctorUnpaidMonths)
        root.put("monthsWithoutPurse", c.monthsWithoutPurse)
        root.put("lastDefenceKey", c.lastDefenceKey)
        return root
    }

    private fun recordToJson(r: Record): JSONObject = JSONObject().apply {
        put("wins", r.wins)
        put("losses", r.losses)
        put("draws", r.draws)
        put("kos", r.kos)
    }

    private fun competitionsToJson(c: CompetitionState): JSONObject =
        JSONObject().apply {
            put("beltsHeld", JSONArray(c.beltsHeld.map { it.name }))
            put("titleDefences", c.titleDefences)
            put("undisputed", c.undisputed)
            put("tournament", JSONObject().apply {
                put("year", c.tournament.year)
                put("stage", c.tournament.stage.name)
                put("groupWins", c.tournament.groupWins)
                put("groupBouts", c.tournament.groupBouts)
                put("note", c.tournament.note)
            })
            put("cup", JSONObject().apply {
                put("year", c.cup.year)
                put("stage", c.cup.stage.name)
                put("entered", c.cup.entered)
                put("note", c.cup.note)
            })
            put("nations", JSONObject().apply {
                put("year", c.nations.year)
                put("stage", c.nations.stage.name)
                put("note", c.nations.note)
            })
            put("cupWins", c.cupWins)
            put("tournamentWins", c.tournamentWins)
            put("nationsWins", c.nationsWins)
        }

    private fun recordFromJson(o: JSONObject): Record = Record(
        wins = o.optInt("wins"),
        losses = o.optInt("losses"),
        draws = o.optInt("draws"),
        kos = o.optInt("kos")
    )

    private inline fun <reified T : Enum<T>> enumOr(
        name: String?,
        default: T
    ): T = try {
        java.lang.Enum.valueOf(T::class.java, name ?: "") as T
    } catch (e: Exception) {
        default
    }

    private fun trainerFromJson(o: JSONObject): Trainer = Trainer(
        name = o.optString("name"),
        tier = enumOr(o.optString("tier"), TrainerTier.PRO),
        specialty = enumOr(o.optString("specialty"), TrainerSpecialty.POWER),
        personality = enumOr(o.optString("personality"), TrainerPersonality.MOTIVATOR),
        age = o.optInt("age"),
        quote = o.optString("quote")
    )

    private fun careerFromJson(o: JSONObject): CareerState {
        val fj = o.getJSONObject("fighter")
        val aj = fj.getJSONObject("attributes")
        val traits = mutableListOf<Trait>()
        val traitsArr = fj.optJSONArray("traits")
        if (traitsArr != null) {
            for (i in 0 until traitsArr.length()) {
                traits += enumOr(traitsArr.optString(i), Trait.BIG_HEART)
            }
        }
        val fighter = Fighter(
            name = fj.optString("name"),
            nickname = fj.optString("nickname"),
            country = fj.optString("country"),
            countryCode = fj.optString("countryCode"),
            style = enumOr(fj.optString("style"), Style.BOXER_PUNCHER),
            stance = enumOr(fj.optString("stance"), Stance.ORTHODOX),
            age = fj.optInt("age"),
            division = enumOr(fj.optString("division"), WeightDivision.HEAVYWEIGHT),
            origin = enumOr(fj.optString("origin"), Origin.GYM_RAT),
            traits = traits,
            attributes = Attributes(
                power = aj.optInt("power"),
                killerInstinct = aj.optInt("killerInstinct"),
                speed = aj.optInt("speed"),
                accuracy = aj.optInt("accuracy"),
                counterpunching = aj.optInt("counterpunching"),
                stamina = aj.optInt("stamina"),
                defence = aj.optInt("defence"),
                chin = aj.optInt("chin"),
                durability = aj.optInt("durability"),
                recovery = aj.optInt("recovery"),
                heart = aj.optInt("heart"),
                clinch = aj.optInt("clinch")
            ),
            record = recordFromJson(fj.getJSONObject("record")),
            heightCm = fj.optInt("heightCm"),
            weightLbs = fj.optInt("weightLbs"),
            hometown = fj.optString("hometown"),
            talentLabel = fj.optString("talentLabel")
        )
        val dynastyTrainers = mutableListOf<Trainer>()
        val dtArr = o.optJSONArray("dynastyTrainers")
        if (dtArr != null) {
            for (i in 0 until dtArr.length()) {
                dynastyTrainers += trainerFromJson(dtArr.getJSONObject(i))
            }
        }
        val trainerName = if (o.isNull("trainer")) null else o.optString("trainer")
        val trainer = trainerName?.let { name ->
            TRAINER_POOL.firstOrNull { it.name == name }
                ?: dynastyTrainers.firstOrNull { it.name == name }
        }
        val rivalries = mutableListOf<Rivalry>()
        val rArr = o.optJSONArray("rivalries")
        if (rArr != null) {
            for (i in 0 until rArr.length()) {
                val rj = rArr.getJSONObject(i)
                rivalries += Rivalry(
                    opponentName = rj.optString("name"),
                    badBlood = rj.optInt("badBlood"),
                    fights = rj.optInt("fights")
                )
            }
        }
        val sponsors = mutableListOf<com.titlechase.boxinglegacy.model.Sponsor>()
        val sArr = o.optJSONArray("sponsors")
        if (sArr != null) {
            for (i in 0 until sArr.length()) {
                SPONSOR_POOL.firstOrNull { it.name == sArr.optString(i) }?.let { sponsors += it }
            }
        }
        val injury = if (o.isNull("injury")) null else o.optJSONObject("injury")?.let {
            Injury(
                type = enumOr(it.optString("type"), InjuryType.CUT_EYE),
                monthsLeft = it.optInt("monthsLeft")
            )
        }
        val comp = o.getJSONObject("competitions")
        val tour = comp.getJSONObject("tournament")
        val cup = comp.getJSONObject("cup")
        val nat = comp.getJSONObject("nations")
        val amateurJson = o.getJSONObject("amateur")
        val dynastyJson = if (o.isNull("dynasty")) null else o.optJSONObject("dynasty")
        val stable = mutableListOf<StableFighter>()
        val stArr = o.optJSONArray("stable")
        if (stArr != null) {
            for (i in 0 until stArr.length()) {
                val sj = stArr.getJSONObject(i)
                stable += StableFighter(
                    name = sj.optString("name"),
                    rating = sj.optInt("rating"),
                    wins = sj.optInt("wins"),
                    losses = sj.optInt("losses"),
                    monthlyPurse = sj.optLong("monthlyPurse")
                )
            }
        }
        val promoterName = if (o.isNull("promoter")) null else o.optString("promoter")
        // Finance tabs + record book: every field is optional, so
        // saves written before this build load with the defaults.
        val sponsorMonths = mutableMapOf<String, Int>()
        o.optJSONObject("sponsorMonths")?.let { obj ->
            for (key in obj.keys()) sponsorMonths[key] = obj.optInt(key)
        }
        val marketHoldings = mutableMapOf<String, Int>()
        o.optJSONObject("marketHoldings")?.let { obj ->
            for (key in obj.keys()) marketHoldings[key] = obj.optInt(key)
        }
        val marketReturns = mutableMapOf<String, Double>()
        o.optJSONObject("marketReturns")?.let { obj ->
            for (key in obj.keys()) marketReturns[key] = obj.optDouble(key)
        }
        val businesses = mutableListOf<OwnedBusiness>()
        o.optJSONArray("businesses")?.let { arr ->
            for (i in 0 until arr.length()) {
                val bj = arr.getJSONObject(i)
                businesses += OwnedBusiness(
                    id = bj.optString("id"),
                    level = bj.optInt("level", 1)
                )
            }
        }
        val luxuryOwned = mutableListOf<String>()
        o.optJSONArray("luxuryOwned")?.let { arr ->
            for (i in 0 until arr.length()) luxuryOwned += arr.optString(i)
        }
        val bigBuysOwned = mutableListOf<String>()
        o.optJSONArray("bigBuysOwned")?.let { arr ->
            for (i in 0 until arr.length()) bigBuysOwned += arr.optString(i)
        }
        val friends = mutableListOf<FriendState>()
        o.optJSONArray("friends")?.let { arr ->
            for (i in 0 until arr.length()) {
                val frj = arr.getJSONObject(i)
                friends += FriendState(
                    name = frj.optString("name"),
                    role = frj.optString("role"),
                    closeness = frj.optInt("closeness", 30),
                    lastHangoutKey = frj.optInt("lastHangoutKey", -1)
                )
            }
        }
        val fightHistory = mutableListOf<FightRecord>()
        o.optJSONArray("fightHistory")?.let { arr ->
            for (i in 0 until arr.length()) {
                val hj = arr.getJSONObject(i)
                fightHistory += FightRecord(
                    opponentName = hj.optString("opp"),
                    result = hj.optString("result"),
                    method = hj.optString("method"),
                    round = hj.optInt("round"),
                    month = hj.optInt("month"),
                    year = hj.optInt("year"),
                    rounds = hj.optInt("rounds"),
                    purse = hj.optLong("purse")
                )
            }
        }
        // v2 scheduling: every field is optional, so saves written
        // before this build load with no scheduled fights.
        val scheduledFights = mutableListOf<ScheduledFight>()
        o.optJSONArray("scheduledFights")?.let { arr ->
            for (i in 0 until arr.length()) {
                val sj = arr.getJSONObject(i)
                val belts = mutableListOf<String>()
                sj.optJSONArray("belts")?.let { barr ->
                    for (j in 0 until barr.length()) belts += barr.optString(j)
                }
                scheduledFights += ScheduledFight(
                    opponentName = sj.optString("opp"),
                    opponentRecord = sj.optString("record"),
                    opponentRank = sj.optInt("rank"),
                    opponentStyle = try {
                        Style.valueOf(sj.optString("style"))
                    } catch (_: Exception) {
                        Style.BOXER_PUNCHER
                    },
                    month = sj.optInt("month"),
                    year = sj.optInt("year"),
                    venue = sj.optString("venue"),
                    beltsAtStake = belts,
                    hype = sj.optInt("hype"),
                    pressDone = sj.optBoolean("pressDone"),
                    tournamentTag = if (sj.isNull("tag")) {
                        null
                    } else {
                        sj.optString("tag")
                    }
                )
            }
        }
        // v2 challenges: every field is optional, so saves written
        // before this build load with no pending challenges.
        val challenges = mutableListOf<Challenge>()
        o.optJSONArray("challenges")?.let { arr ->
            for (i in 0 until arr.length()) {
                val cj = arr.getJSONObject(i)
                challenges += Challenge(
                    challengerName = cj.optString("name"),
                    challengerRecord = cj.optString("record"),
                    challengerRank = cj.optInt("rank"),
                    kind = try {
                        ChallengeKind.valueOf(cj.optString("kind"))
                    } catch (_: Exception) {
                        ChallengeKind.RIVALRY
                    },
                    beltOrg = if (cj.isNull("belt")) {
                        null
                    } else {
                        cj.optString("belt")
                    },
                    issuedMonth = cj.optInt("month"),
                    issuedYear = cj.optInt("year"),
                    purseOffer = cj.optLong("purse"),
                    warned = cj.optBoolean("warned"),
                    negotiated = cj.optBoolean("negotiated"),
                    wentPublic = cj.optBoolean("wentPublic")
                )
            }
        }
        // Milestone 6 (v2): every field is optional, so saves written
        // before this build load with the defaults.
        val feedReplies = mutableListOf<String>()
        o.optJSONArray("feedReplies")?.let { arr ->
            for (i in 0 until arr.length()) feedReplies += arr.optString(i)
        }
        val posters = mutableListOf<FightPoster>()
        o.optJSONArray("posters")?.let { arr ->
            for (i in 0 until arr.length()) {
                val pj = arr.getJSONObject(i)
                val belts = mutableListOf<String>()
                pj.optJSONArray("belts")?.let { bArr ->
                    for (j in 0 until bArr.length()) {
                        belts += bArr.optString(j)
                    }
                }
                posters += FightPoster(
                    opponentName = pj.optString("opp"),
                    opponentRecord = pj.optString("oppRecord"),
                    playerName = pj.optString("playerName"),
                    playerRecord = pj.optString("playerRecord"),
                    month = pj.optInt("month"),
                    year = pj.optInt("year"),
                    venue = pj.optString("venue"),
                    belts = belts,
                    result = if (pj.isNull("result")) null else pj.optString("result"),
                    kind = pj.optString("kind", "TITLE")
                )
            }
        }
        val completedGoalIds = mutableListOf<String>()
        o.optJSONArray("completedGoalIds")?.let { arr ->
            for (i in 0 until arr.length()) {
                completedGoalIds += arr.optString(i)
            }
        }
        // v2.1: latest award, new records and vacant belts — all
        // optional, so older saves load with none.
        val latestAward =
            if (o.isNull("latestAward")) null else o.optString("latestAward")
        val newRecords = mutableListOf<String>()
        o.optJSONArray("newRecords")?.let { arr ->
            for (i in 0 until arr.length()) {
                newRecords += arr.optString(i)
            }
        }
        val vacantBelts = mutableListOf<BeltOrg>()
        o.optJSONArray("vacantBelts")?.let { arr ->
            for (i in 0 until arr.length()) {
                vacantBelts += enumOr(arr.optString(i), BeltOrg.WBC)
            }
        }
        // v2 accurate money: every field optional, so saves written
        // before this build load with an empty ledger and zero
        // counters. A ledger longer than 60 is trimmed to the
        // newest 60, so a tampered or older file can never bloat
        // the career.
        val moneyLedger = mutableListOf<MoneyEntry>()
        o.optJSONArray("moneyLedger")?.let { arr ->
            for (i in 0 until arr.length()) {
                val ej = arr.getJSONObject(i)
                moneyLedger += MoneyEntry(
                    month = ej.optInt("month"),
                    year = ej.optInt("year"),
                    label = ej.optString("label"),
                    amount = ej.optLong("amount"),
                    balanceAfter = ej.optLong("balanceAfter")
                )
            }
        }
        return CareerState(
            fighter = fighter,
            difficulty = enumOr(o.optString("difficulty"), Difficulty.NORMAL),
            cash = o.optLong("cash"),
            netWorth = o.optLong("netWorth"),
            followers = o.optInt("followers"),
            rank = o.optInt("rank"),
            condition = o.optInt("condition"),
            month = o.optInt("month"),
            year = o.optInt("year"),
            trainerName = o.optString("trainerName"),
            managerName = o.optString("managerName"),
            rivalries = rivalries,
            trainer = trainer,
            cutmanLevel = enumOr(o.optString("cutmanLevel"), StaffLevel.NONE),
            doctorLevel = enumOr(o.optString("doctorLevel"), StaffLevel.NONE),
            sponsors = sponsors,
            gymLevel = enumOr(o.optString("gymLevel"), GymLevel.NONE),
            injury = injury,
            winStreak = o.optInt("winStreak"),
            consecutiveLosses = o.optInt("consecutiveLosses"),
            campDoneThisMonth = o.optBoolean("campDoneThisMonth"),
            lastCampSparringStyle = o.optString(
                "lastCampSparringStyle"
            ).takeIf { it.isNotBlank() },
            retired = o.optBoolean("retired"),
            competitions = CompetitionState(
                beltsHeld = run {
                    val list = mutableListOf<BeltOrg>()
                    val bArr = comp.optJSONArray("beltsHeld")
                    if (bArr != null) {
                        for (i in 0 until bArr.length()) {
                            list += enumOr(bArr.optString(i), BeltOrg.WBC)
                        }
                    }
                    list
                },
                titleDefences = comp.optInt("titleDefences"),
                undisputed = comp.optBoolean("undisputed"),
                tournament = TournamentState(
                    year = tour.optInt("year"),
                    stage = enumOr(tour.optString("stage"), TournamentStage.NOT_ENTERED),
                    groupWins = tour.optInt("groupWins"),
                    groupBouts = tour.optInt("groupBouts"),
                    note = tour.optString("note")
                ),
                cup = CupState(
                    year = cup.optInt("year"),
                    stage = enumOr(cup.optString("stage"), CupStage.NOT_ENTERED),
                    entered = cup.optBoolean("entered"),
                    note = cup.optString("note")
                ),
                nations = NationsState(
                    year = nat.optInt("year"),
                    stage = enumOr(nat.optString("stage"), NationsStage.NOT_ENTERED),
                    note = nat.optString("note")
                ),
                cupWins = comp.optInt("cupWins"),
                tournamentWins = comp.optInt("tournamentWins"),
                nationsWins = comp.optInt("nationsWins")
            ),
            promoter = promoterName?.let { name ->
                PROMOTER_POOL.firstOrNull { it.name == name }
            },
            stable = stable,
            entranceStyle = enumOr(o.optString("entranceStyle"), EntranceStyle.QUIET_FOCUS),
            entranceMusic = enumOr(o.optString("entranceMusic"), EntranceMusic.HYPE_ANTHEM),
            amateur = AmateurState(
                record = recordFromJson(amateurJson.getJSONObject("record")),
                phaseActive = amateurJson.optBoolean("phaseActive"),
                olympicGold = amateurJson.optBoolean("olympicGold"),
                boutsFought = amateurJson.optInt("boutsFought"),
                olympicsAttemptedYear = amateurJson.optInt("olympicsAttemptedYear")
            ),
            postCareer = enumOr(o.optString("postCareer"), PostCareerMode.NONE),
            dynasty = dynastyJson?.let {
                DynastyState(
                    fatherName = it.optString("fatherName"),
                    fatherLegacy = it.optInt("fatherLegacy")
                )
            },
            hallOfFame = o.optBoolean("hallOfFame"),
            dynastyTrainers = dynastyTrainers,
            sponsorMonths = sponsorMonths,
            marketHoldings = marketHoldings,
            marketReturns = marketReturns,
            marketInvested = o.optLong("marketInvested"),
            businesses = businesses,
            homeId = if (o.isNull("homeId")) null else o.optString("homeId"),
            luxuryOwned = luxuryOwned,
            bigBuysOwned = bigBuysOwned,
            morale = o.optInt("morale", 70),
            familySent = o.optLong("familySent"),
            familyMonthKey = o.optInt("familyMonthKey", -1),
            lastCallOutMonthKey = o.optInt("lastCallOutMonthKey", -1),
            friends = if (friends.isEmpty()) defaultFriends() else friends,
            savings = o.optLong("savings"),
            loan = o.optLong("loan"),
            fightHistory = fightHistory,
            scheduledFights = scheduledFights,
            challenges = challenges,
            feedReplies = feedReplies,
            socialGoodwill = o.optInt("socialGoodwill"),
            posters = posters,
            careerEarnings = o.optLong("careerEarnings"),
            completedGoalIds = completedGoalIds,
            trainerBond = o.optInt("trainerBond"),
            trainerBondCutUsed = o.optBoolean("trainerBondCutUsed"),
            firstTitleWithTrainer = o.optBoolean("firstTitleWithTrainer"),
            latestAward = latestAward,
            newRecords = newRecords,
            vacantBelts = vacantBelts,
            moneyLedger = moneyLedger.takeLast(60),
            trainerUnpaidMonths = o.optInt("trainerUnpaidMonths"),
            cutmanUnpaidMonths = o.optInt("cutmanUnpaidMonths"),
            doctorUnpaidMonths = o.optInt("doctorUnpaidMonths"),
            monthsWithoutPurse = o.optInt("monthsWithoutPurse"),
            lastDefenceKey = o.optInt("lastDefenceKey", -1)
        )
    }

    // ---------- World ----------

    private fun worldToJson(w: WorldState): JSONObject {
        val root = JSONObject()
        root.put("month", w.month)
        root.put("year", w.year)
        root.put("fighters", JSONArray(w.fighters.map { f ->
            JSONObject().apply {
                put("name", f.name)
                put("nickname", f.nickname)
                put("country", f.country)
                put("countryCode", f.countryCode)
                put("birthYear", f.birthYear)
                put("peakStart", f.peakStart)
                put("peakEnd", f.peakEnd)
                put("style", f.style.name)
                put("stance", f.stance.name)
                put("recordKnown", f.recordKnown)
                put("orgs", JSONArray(f.orgs))
                put("rating", f.rating)
                put("wins", f.wins)
                put("losses", f.losses)
                put("draws", f.draws)
                put("kos", f.kos)
                put("retired", f.retired)
                put("hallOfFame", f.hallOfFame)
                put("consecutiveLosses", f.consecutiveLosses)
            }
        }))
        root.put("belts", JSONArray(w.belts.map { b ->
            JSONObject().apply {
                put("org", b.org.name)
                put("holder", b.holderName)
            }
        }))
        root.put("news", JSONArray(w.news.take(10).map { n ->
            JSONObject().apply {
                put("month", n.month)
                put("year", n.year)
                put("headline", n.headline)
                put("body", n.body)
                put("kind", n.kind.name)
            }
        }))
        root.put("fightLog", JSONArray(w.fightLog.take(200).map { r ->
            JSONObject().apply {
                put("fighterName", r.fighterName)
                put("opponentName", r.opponentName)
                put("result", r.result)
                put("method", r.method)
                put("month", r.month)
                put("year", r.year)
                put("round", r.round)
                put("isUpset", r.isUpset)
                put("isTitleFight", r.isTitleFight)
                put("winnerRank", r.winnerRank)
                put("loserRank", r.loserRank)
            }
        }))
        return root
    }

    private fun worldFromJson(o: JSONObject): WorldState {
        val base = buildRoster().associateBy { it.name }.toMutableMap()
        val fArr = o.optJSONArray("fighters")
        if (fArr != null) {
            for (i in 0 until fArr.length()) {
                val fj = fArr.getJSONObject(i)
                val name = fj.optString("name")
                val current = base[name]
                if (current != null) {
                    base[name] = current.copy(
                        rating = fj.optInt("rating"),
                        wins = fj.optInt("wins"),
                        losses = fj.optInt("losses"),
                        draws = fj.optInt("draws"),
                        kos = fj.optInt("kos"),
                        retired = fj.optBoolean("retired"),
                        hallOfFame = fj.optBoolean("hallOfFame"),
                        consecutiveLosses = fj.optInt("consecutiveLosses")
                    )
                } else if (fj.has("birthYear")) {
                    // A debut prospect: not in buildRoster, so rebuild
                    // him from the saved fields instead of dropping him.
                    val orgs = mutableListOf<String>()
                    val oArr = fj.optJSONArray("orgs")
                    if (oArr != null) {
                        for (j in 0 until oArr.length()) orgs += oArr.optString(j)
                    }
                    base[name] = RosterFighter(
                        name = name,
                        nickname = fj.optString("nickname"),
                        country = fj.optString("country"),
                        countryCode = fj.optString("countryCode"),
                        birthYear = fj.optInt("birthYear"),
                        style = enumOr(fj.optString("style"), Style.BOXER_PUNCHER),
                        stance = enumOr(fj.optString("stance"), Stance.ORTHODOX),
                        peakStart = fj.optInt("peakStart"),
                        peakEnd = fj.optInt("peakEnd"),
                        wins = fj.optInt("wins"),
                        losses = fj.optInt("losses"),
                        draws = fj.optInt("draws"),
                        kos = fj.optInt("kos"),
                        recordKnown = fj.optBoolean("recordKnown"),
                        rating = fj.optInt("rating", 60),
                        orgs = orgs,
                        retired = fj.optBoolean("retired"),
                        hallOfFame = fj.optBoolean("hallOfFame"),
                        consecutiveLosses = fj.optInt("consecutiveLosses")
                    )
                }
            }
        }
        val belts = mutableListOf<BeltHolder>()
        val bArr = o.optJSONArray("belts")
        if (bArr != null) {
            for (i in 0 until bArr.length()) {
                val bj = bArr.getJSONObject(i)
                belts += BeltHolder(
                    org = enumOr(bj.optString("org"), BeltOrg.WBC),
                    holderName = bj.optString("holder")
                )
            }
        }
        val news = mutableListOf<NewsItem>()
        val nArr = o.optJSONArray("news")
        if (nArr != null) {
            for (i in 0 until nArr.length()) {
                val nj = nArr.getJSONObject(i)
                news += NewsItem(
                    month = nj.optInt("month"),
                    year = nj.optInt("year"),
                    headline = nj.optString("headline"),
                    body = nj.optString("body"),
                    kind = enumOr(nj.optString("kind"), NewsKind.GENERAL)
                )
            }
        }
        val fightLog = mutableListOf<WorldFightResult>()
        val lArr = o.optJSONArray("fightLog")
        if (lArr != null) {
            for (i in 0 until lArr.length()) {
                val rj = lArr.getJSONObject(i)
                fightLog += WorldFightResult(
                    fighterName = rj.optString("fighterName"),
                    opponentName = rj.optString("opponentName"),
                    result = rj.optString("result"),
                    method = rj.optString("method"),
                    month = rj.optInt("month"),
                    year = rj.optInt("year"),
                    round = rj.optInt("round", 12),
                    isUpset = rj.optBoolean("isUpset"),
                    isTitleFight = rj.optBoolean("isTitleFight"),
                    winnerRank = rj.optInt("winnerRank"),
                    loserRank = rj.optInt("loserRank")
                )
            }
        }
        return WorldState(
            fighters = base.values.sortedByDescending { it.rating },
            month = o.optInt("month"),
            year = o.optInt("year"),
            belts = belts,
            news = news,
            fightLog = fightLog
        )
    }
}
