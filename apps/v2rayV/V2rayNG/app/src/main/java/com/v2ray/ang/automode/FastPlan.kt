package com.v2ray.ang.automode

/**
 * Scores every candidate before any packet is sent, keeps the top [TOP_N] by Thompson draw
 * (20% exploration), and learns online from each probe outcome.
 */
class FastPlan(
    poolBySource: Map<String, List<AutoModeEngine.ServerRef>>,
    sources: List<AutoModeSource>,
) {
    private val feats = HashMap<String, ConfigFeatures>()
    private val draws = HashMap<String, Double>()
    private val srcOf = HashMap<String, String>()
    private val tmplOf = HashMap<String, String>()
    private val nInSub = HashMap<String, Int>()
    private val pool = NamePool()

    init {
        val mu = sources.associate { it.url to it.score }
        poolBySource.forEach { (url, refs) -> refs.forEach { pool.add(url, it.profile.remarks) } }
        poolBySource.forEach { (url, refs) ->
            val div = pool.subDiversity(url)
            val per = pool.subPersianShare(url)
            refs.forEachIndexed { i, r ->
                val t = NameScore.template(r.profile.remarks)
                srcOf[r.guid] = url
                tmplOf[r.guid] = t
                nInSub[r.guid] = refs.size
                val f = ConfigFeatures(
                    muSource = mu[url] ?: 0.5,
                    muTemplate = TemplateBook.mean(t),
                    nameD = pool.nameD(r.profile.remarks),
                    persian = per,
                    subDiversity = div,
                    fresh = 0.5,
                    proto = ConfigFeatures.protoTier(r.profile.configType, r.profile.network),
                    seen = if (AutoModeHistory.mean(r.guid) > 0) 1.0 else 0.0,
                    host = 0.0,
                    subPosition = ConfigFeatures.subPositionScore(i, refs.size),
                )
                feats[r.guid] = f
                val pr = r.profile
                val bucket = com.v2ray.ang.automode.ai.StabilityLearner.bucket(pr.configType.name, pr.network, pr.security, pr.serverPort)
                val stab = com.v2ray.ang.automode.ai.StabilityLearner.global.draw(ZombieGuard.fingerprint(pr), url, bucket)
                val base = ConfigScorer.draw(ConfigScorer.pWorks(f), FastConnect.random())
                draws[r.guid] = com.v2ray.ang.automode.ai.StabilityLearner.global.finalScore(base, stab)
            }
        }
    }

    fun sourceOf(r: AutoModeEngine.ServerRef): String = srcOf[r.guid] ?: ""

    private val pinned = HashSet<String>()
    fun pin(refs: List<AutoModeEngine.ServerRef>) { refs.forEach { pinned.add(it.guid) } }

    fun priority(r: AutoModeEngine.ServerRef): Double = if (r.guid in pinned) 10.0 else (draws[r.guid] ?: 0.0)

    /** Dedupe, drop Trash and static-deny, then the best [n] by draw. */
    fun top(all: List<AutoModeEngine.ServerRef>, n: Int = TOP_N): List<AutoModeEngine.ServerRef> {
        val d = ConfigDedupe.dedupeProfiles(all) { it.profile }
        val k = ZombieGuard.prefilter(d) { it.profile }
        return k.sortedByDescending { priority(it) }.take(n)
    }

    fun learn(r: AutoModeEngine.ServerRef, ok: Boolean) {
        if (ok) LastGoodPool.record(r.guid, r.profile) else LastGoodPool.drop(r.guid)
        feats[r.guid]?.let { ConfigScorer.learn(it, ok) }
        tmplOf[r.guid]?.let { TemplateBook.credit(it, ok, nInSub[r.guid] ?: 1) }
    }

    fun finish() = TemplateBook.save()

    companion object { const val TOP_N = 100 }
}
