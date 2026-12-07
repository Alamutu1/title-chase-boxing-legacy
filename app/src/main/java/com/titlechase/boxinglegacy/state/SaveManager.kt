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
import com.titlechase.boxinglegacy.model.CupStage
import com.titlechase.boxinglegacy.model.CupState
import com.titlechase.boxinglegacy.model.Difficulty
import com.titlechase.boxinglegacy.model.DynastyState
import com.titlechase.boxinglegacy.model.EntranceMusic
import com.titlechase.boxinglegacy.model.EntranceStyle
import com.titlechase.boxinglegacy.model.Fighter
import com.titlechase.boxinglegacy.model.GymLevel
import com.titlechase.boxinglegacy.model.Injury
import com.titlechase.boxinglegacy.model.InjuryType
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

    data class SaveInfo(
        val slot: Int,
        val fighterName: String,
        val rank: Int,
        val month: Int,
        val year: Int,
        val savedAt: Long
    )

    private fun fileName(slot: Int) = "save_slot_$slot.json"

    fun save(context: Context, slot: Int, career: CareerState, world: WorldState) {
        val root = JSONObject()
        root.put("v", 1)
        root.put("savedAt", System.currentTimeMillis())
        root.put("career", careerToJson(career))
        root.put("world", worldToJson(world))
        context.openFileOutput(fileName(slot), Context.MODE_PRIVATE).use {
            it.write(root.toString().toByteArray(Charsets.UTF_8))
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
            val info = try {
                val text = context.openFileInput(fileName(slot))
                    .bufferedReader().use { it.readText() }
                val root = JSONObject(text)
                val career = root.getJSONObject("career")
                SaveInfo(
                    slot = slot,
                    fighterName = career.getJSONObject("fighter").getString("name"),
                    rank = career.getInt("rank"),
                    month = career.getInt("month"),
                    year = career.getInt("year"),
                    savedAt = root.getLong("savedAt")
                )
            } catch (e: Exception) {
                null
            }
            if (info != null) out += info
        }
        return out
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
                put("note", c.tournament.note)
            })
            put("cup", JSONObject().apply {
                put("year", c.cup.year)
                put("stage", c.cup.stage.name)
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
                    note = tour.optString("note")
                ),
                cup = CupState(
                    year = cup.optInt("year"),
                    stage = enumOr(cup.optString("stage"), CupStage.NOT_ENTERED),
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
                boutsFought = amateurJson.optInt("boutsFought")
            ),
            postCareer = enumOr(o.optString("postCareer"), PostCareerMode.NONE),
            dynasty = dynastyJson?.let {
                DynastyState(
                    fatherName = it.optString("fatherName"),
                    fatherLegacy = it.optInt("fatherLegacy")
                )
            },
            hallOfFame = o.optBoolean("hallOfFame"),
            dynastyTrainers = dynastyTrainers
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
                put("rating", f.rating)
                put("wins", f.wins)
                put("losses", f.losses)
                put("draws", f.draws)
                put("kos", f.kos)
                put("retired", f.retired)
                put("hallOfFame", f.hallOfFame)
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
        return root
    }

    private fun worldFromJson(o: JSONObject): WorldState {
        val base = buildRoster().associateBy { it.name }.toMutableMap()
        val fArr = o.optJSONArray("fighters")
        if (fArr != null) {
            for (i in 0 until fArr.length()) {
                val fj = fArr.getJSONObject(i)
                val name = fj.optString("name")
                val current = base[name] ?: continue
                base[name] = current.copy(
                    rating = fj.optInt("rating"),
                    wins = fj.optInt("wins"),
                    losses = fj.optInt("losses"),
                    draws = fj.optInt("draws"),
                    kos = fj.optInt("kos"),
                    retired = fj.optBoolean("retired"),
                    hallOfFame = fj.optBoolean("hallOfFame")
                )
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
        return WorldState(
            fighters = base.values.sortedByDescending { it.rating },
            month = o.optInt("month"),
            year = o.optInt("year"),
            belts = belts,
            news = news
        )
    }
}
