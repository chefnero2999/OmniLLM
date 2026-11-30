package com.omni.llm.agent

import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.URI

/**
 * Pure functions for validating external URLs and addresses requested by the agent loop.
 *
 * Keeps agent network reach strictly bounded to public HTTPS endpoints (port 443),
 * blocking loopback, private RFC1918, link-local, multicast, any-local (0.0.0.0, ::),
 * and IPv6 unique-local (fc00::/7) addresses to prevent SSRF against the host device
 * or local network.
 */
object UrlSecurity {

    enum class AddressClassification {
        SAFE_PUBLIC,
        LOOPBACK,
        SITE_LOCAL,
        LINK_LOCAL,
        MULTICAST,
        ANY_LOCAL,
        UNIQUE_LOCAL_IPV6,
        UNSUPPORTED,
    }

    /**
     * Classifies a resolved [InetAddress] without performing I/O.
     */
    fun classifyAddress(addr: InetAddress): AddressClassification {
        if (addr.isAnyLocalAddress) return AddressClassification.ANY_LOCAL
        if (addr.isLoopbackAddress) return AddressClassification.LOOPBACK
        if (addr.isLinkLocalAddress) return AddressClassification.LINK_LOCAL
        if (addr.isSiteLocalAddress) return AddressClassification.SITE_LOCAL
        if (addr.isMulticastAddress) return AddressClassification.MULTICAST

        when (addr) {
            is Inet4Address -> {
                val b = addr.address
                val b0 = b[0].toInt() and 0xFF
                val b1 = b[1].toInt() and 0xFF

                // 10.0.0.0/8
                if (b0 == 10) return AddressClassification.SITE_LOCAL
                // 172.16.0.0/12 (172.16.0.0 - 172.31.255.255)
                if (b0 == 172 && (b1 in 16..31)) return AddressClassification.SITE_LOCAL
                // 192.168.0.0/16
                if (b0 == 192 && b1 == 168) return AddressClassification.SITE_LOCAL
                // 169.254.0.0/16 (Link Local / APIPA)
                if (b0 == 169 && b1 == 254) return AddressClassification.LINK_LOCAL
                // 0.0.0.0/8
                if (b0 == 0) return AddressClassification.ANY_LOCAL
                // 127.0.0.0/8
                if (b0 == 127) return AddressClassification.LOOPBACK

                return AddressClassification.SAFE_PUBLIC
            }
            is Inet6Address -> {
                val b = addr.address
                val b0 = b[0].toInt() and 0xFF
                val b1 = b[1].toInt() and 0xFF

                // ::1 (Loopback) or :: (Any Local)
                if (addr.isLoopbackAddress) return AddressClassification.LOOPBACK
                if (addr.isAnyLocalAddress) return AddressClassification.ANY_LOCAL

                // Unique-local IPv6: fc00::/7 (0xfc or 0xfd in high byte)
                if ((b0 and 0xFE) == 0xFC) return AddressClassification.UNIQUE_LOCAL_IPV6

                // Link-local IPv6: fe80::/10 (0xfe and top 2 bits of b1 == 0x80)
                if (b0 == 0xFE && (b1 and 0xC0) == 0x80) return AddressClassification.LINK_LOCAL

                // Site-local IPv6 (deprecated): fec0::/10
                if (b0 == 0xFE && (b1 and 0xC0) == 0xC0) return AddressClassification.SITE_LOCAL

                // IPv4-mapped IPv6 (::ffff:x.x.x.x)
                if (isIpv4Mapped(b)) {
                    val ipv4Bytes = b.copyOfRange(12, 16)
                    val ipv4 = InetAddress.getByAddress(ipv4Bytes)
                    return classifyAddress(ipv4)
                }

                return AddressClassification.SAFE_PUBLIC
            }
            else -> return AddressClassification.UNSUPPORTED
        }
    }

    private fun isIpv4Mapped(bytes: ByteArray): Boolean {
        if (bytes.size != 16) return false
        for (i in 0 until 10) {
            if (bytes[i].toInt() != 0) return false
        }
        return (bytes[10].toInt() and 0xFF) == 0xFF && (bytes[11].toInt() and 0xFF) == 0xFF
    }

    data class ValidationResult(val isSafe: Boolean, val reason: String? = null, val uri: URI? = null)

    /**
     * Validates the URL structure and rejects invalid protocols or ports.
     * Enforces https only, port 443 (default), and rejects literal/local hostnames.
     */
    fun validateUrlStructure(urlString: String): ValidationResult {
        if (!urlString.startsWith("https://", ignoreCase = true)) {
            return ValidationResult(false, "URL must start with https://")
        }
        val uri = runCatching { URI(urlString) }.getOrNull()
            ?: return ValidationResult(false, "Unparseable URL: $urlString")

        val scheme = uri.scheme?.lowercase()
        if (scheme != "https") {
            return ValidationResult(false, "Only https scheme is permitted, got '$scheme'")
        }

        val port = uri.port
        if (port != -1 && port != 443) {
            return ValidationResult(false, "Only default HTTPS port (443) is permitted, got port $port")
        }

        val host = uri.host?.trim()
        if (host.isNullOrBlank()) {
            return ValidationResult(false, "URL host is missing or blank")
        }

        // Check literal strings
        val cleanHost = host.removePrefix("[").removeSuffix("]").lowercase()
        if (cleanHost == "localhost" || cleanHost.endsWith(".local") || cleanHost.endsWith(".internal")) {
            return ValidationResult(false, "Local domain names ($host) are prohibited")
        }

        // Check if host is an IP literal or resolves without network (e.g. numeric IP)
        val literalIp = runCatching {
            // If cleanHost is IPv4 or IPv6 literal
            if (cleanHost.contains(':') || cleanHost.matches(Regex("^[0-9.]+$"))) {
                InetAddress.getByName(cleanHost)
            } else {
                null
            }
        }.getOrNull()
        if (literalIp != null) {
            val cls = classifyAddress(literalIp)
            if (cls != AddressClassification.SAFE_PUBLIC) {
                return ValidationResult(false, "IP literal host '$host' is categorized as $cls")
            }
        }

        return ValidationResult(true, uri = uri)
    }

    /**
     * Resolves all addresses for [host] using the supplied [resolver] and ensures EVERY resolved
     * address is [AddressClassification.SAFE_PUBLIC].
     */
    fun validateResolvedHost(
        host: String,
        resolver: (String) -> Array<InetAddress> = { InetAddress.getAllByName(it) }
    ): ValidationResult {
        val cleanHost = host.removePrefix("[").removeSuffix("]").trim()
        val addresses = runCatching { resolver(cleanHost) }.getOrNull()
        if (addresses == null || addresses.isEmpty()) {
            return ValidationResult(false, "Unable to resolve hostname '$host'")
        }

        for (addr in addresses) {
            val cls = classifyAddress(addr)
            if (cls != AddressClassification.SAFE_PUBLIC) {
                return ValidationResult(false, "Resolved address '${addr.hostAddress}' for '$host' is forbidden ($cls)")
            }
        }

        return ValidationResult(true)
    }
}
