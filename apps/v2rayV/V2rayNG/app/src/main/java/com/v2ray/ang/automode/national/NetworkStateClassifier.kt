package com.v2ray.ang.automode.national

/** Pure logic, no Android: probe results in, verdict out. */
object NetworkStateClassifier {
    private const val OPEN_RATIO = 0.8

    fun classify(p: ProbeResults): NetworkVerdict {
        val fOk = p.foreign.count { it.ok }
        val dOk = p.domestic.count { it.ok }
        val tOk = p.tcp.count { it.ok }
        val publicDns = p.publicDnsUdpOk == true
        val dnsPoisoned = p.systemDnsOk == false && publicDns

        val anyForeignHttp = fOk > 0
        // The system DNS does not count: the phone answers it from its cache, also without any internet.
        val anyForeignAny = anyForeignHttp || tOk > 0 || publicDns
        val anyDomestic = dOk > 0
        // The filter of a cut completes the TCP handshake and then stays silent, so an open port proves nothing.
        val plain = p.foreign.filter { it.kind == ForeignKind.PLAIN }
        val plainGone = plain.isNotEmpty() && plain.none { it.ok } && anyDomestic

        val state = when {
            !anyForeignAny && !anyDomestic -> NetworkState.TOTAL
            !anyForeignHttp && tOk == 0 -> NetworkState.NATIONAL_ONLY // publicDns may still allow a DNS tunnel
            !anyForeignHttp -> if (plainGone) NetworkState.NATIONAL_ONLY else NetworkState.FILTERED // IP/DNS leaks through, web does not
            isAllowlistOnly(p, tOk) || plainGone && p.foreign.none { it.ok && it.kind == ForeignKind.BLOCK } -> NetworkState.TIERED
            fOk.toDouble() / p.foreign.size >= OPEN_RATIO && !dnsPoisoned -> NetworkState.OPEN
            else -> NetworkState.FILTERED
        }
        // An unprobed domestic list must not demote a working foreign link, so domestic is only used above.
        return NetworkVerdict(state, dnsPoisoned, dnsTunnelViable = publicDns)
    }

    /** Only ALLOW-kind endpoints answer, BLOCK-kind ones all fail, and raw IP reach is poor. */
    private fun isAllowlistOnly(p: ProbeResults, tcpOk: Int): Boolean {
        val ok = p.foreign.filter { it.ok }
        val block = p.foreign.filter { it.kind == ForeignKind.BLOCK }
        if (ok.isEmpty() || block.isEmpty()) return false
        if (ok.any { it.kind == ForeignKind.BLOCK }) return false
        val tcpPoor = p.tcp.isEmpty() || tcpOk.toDouble() / p.tcp.size <= 0.5
        return tcpPoor
    }
}
