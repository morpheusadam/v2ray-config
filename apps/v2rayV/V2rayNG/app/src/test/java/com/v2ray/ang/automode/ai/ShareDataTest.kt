package com.v2ray.ang.automode.ai

import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import org.junit.Assert.*
import org.junit.Test

class ShareDataTest {
    private val secrets = listOf(
        "SECRET-PASSWORD-123", "11111111-2222-3333-4444-555555555555", "PRIVATEKEY-ABC", "PUBKEY-XYZ",
        "SHORTID-77", "PSK-999", "OBFS-PW-5", "USERNAME-ZZ", "SNI.secret.example", "/secret/path",
    )

    private fun loaded(t: EConfigType) = ProfileItem(configType = t).apply {
        server = "203.0.113.5"; serverPort = "443"; network = "ws"; security = "tls"; flow = "xtls-rprx-vision"
        password = secrets[0]; username = secrets[7]; method = "aes-256-gcm"
        secretKey = secrets[2]; publicKey = secrets[3]; shortId = secrets[4]; preSharedKey = secrets[5]
        obfsPassword = secrets[6]; sni = secrets[8]; path = secrets[9]; host = "hdr.secret.example"; remarks = "secret-name"
        quicKey = "QUICKEY"; seed = "SEED-1"
    }

    @Test fun everyProtocolIsRedacted() {
        val types = listOf(EConfigType.VLESS, EConfigType.VMESS, EConfigType.TROJAN, EConfigType.SHADOWSOCKS, EConfigType.HYSTERIA2)
        for (t in types) {
            val e = ShareData.entryOf(loaded(t), "https://sub.example/x", 0.9)
            val json = ShareData.redactedConfig(e)
            for (s in secrets + listOf("QUICKEY", "SEED-1", "secret-name", "aes-256-gcm", "hdr.secret.example")) {
                assertFalse("$t leaked $s", json.contains(s))
            }
            assertTrue(json.contains("203.0.113.5"))
            assertTrue(json.contains("443"))
        }
    }

    @Test fun fullPayloadHasNoCredentialsAndCapsTop20() {
        val top = (1..30).map { ShareData.entryOf(loaded(EConfigType.VLESS), "https://s/$it", 0.5) }
        val json = ShareData.build("2.5.0", "1.260327.1", "wifi", "", 800, DoubleArray(11) { 0.1 }, mapOf("https://s/1" to 0.7), mapOf("vless|ws|tls|443" to 0.6), top)
        for (s in secrets) assertFalse(json.contains(s))
        assertTrue(json.startsWith("{\"v\":1"))
        assertEquals(20, Regex("\"proto\"").findAll(json).count())
    }

    @Test fun escapeHandlesQuotesAndControls() {
        assertEquals("\"a\\\"b\\\\c d\"", ShareData.esc("a\"b\\c\nd"))
    }
}
