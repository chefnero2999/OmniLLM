package com.omni.llm.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress

class UrlSecurityTest {

    @Test
    fun `IPv4 loopback range 127_0_0_0_8 is rejected`() {
        val addrs = listOf(
            InetAddress.getByName("127.0.0.1"),
            InetAddress.getByName("127.0.0.254"),
            InetAddress.getByName("127.1.2.3")
        )
        for (a in addrs) {
            assertEquals(UrlSecurity.AddressClassification.LOOPBACK, UrlSecurity.classifyAddress(a))
        }
    }

    @Test
    fun `IPv4 site-local RFC1918 ranges are rejected`() {
        // 10.0.0.0/8
        assertEquals(UrlSecurity.AddressClassification.SITE_LOCAL, UrlSecurity.classifyAddress(InetAddress.getByName("10.0.0.1")))
        assertEquals(UrlSecurity.AddressClassification.SITE_LOCAL, UrlSecurity.classifyAddress(InetAddress.getByName("10.255.255.254")))

        // 172.16.0.0/12
        assertEquals(UrlSecurity.AddressClassification.SITE_LOCAL, UrlSecurity.classifyAddress(InetAddress.getByName("172.16.0.1")))
        assertEquals(UrlSecurity.AddressClassification.SITE_LOCAL, UrlSecurity.classifyAddress(InetAddress.getByName("172.24.1.1")))
        assertEquals(UrlSecurity.AddressClassification.SITE_LOCAL, UrlSecurity.classifyAddress(InetAddress.getByName("172.31.255.254")))
        // 172.32.0.1 is public
        assertEquals(UrlSecurity.AddressClassification.SAFE_PUBLIC, UrlSecurity.classifyAddress(InetAddress.getByName("172.32.0.1")))

        // 192.168.0.0/16
        assertEquals(UrlSecurity.AddressClassification.SITE_LOCAL, UrlSecurity.classifyAddress(InetAddress.getByName("192.168.1.1")))
        assertEquals(UrlSecurity.AddressClassification.SITE_LOCAL, UrlSecurity.classifyAddress(InetAddress.getByName("192.168.254.254")))
    }

    @Test
    fun `IPv4 link-local and any-local are rejected`() {
        // 169.254.0.0/16
        assertEquals(UrlSecurity.AddressClassification.LINK_LOCAL, UrlSecurity.classifyAddress(InetAddress.getByName("169.254.1.1")))
        // 0.0.0.0/8
        assertEquals(UrlSecurity.AddressClassification.ANY_LOCAL, UrlSecurity.classifyAddress(InetAddress.getByName("0.0.0.0")))
    }

    @Test
    fun `IPv6 loopback any-local unique-local and link-local are rejected`() {
        // ::1 loopback
        assertEquals(UrlSecurity.AddressClassification.LOOPBACK, UrlSecurity.classifyAddress(InetAddress.getByName("::1")))
        // :: any-local
        assertEquals(UrlSecurity.AddressClassification.ANY_LOCAL, UrlSecurity.classifyAddress(InetAddress.getByName("::")))

        // fc00::/7 unique local (ULA)
        assertEquals(UrlSecurity.AddressClassification.UNIQUE_LOCAL_IPV6, UrlSecurity.classifyAddress(InetAddress.getByName("fc00::1")))
        assertEquals(UrlSecurity.AddressClassification.UNIQUE_LOCAL_IPV6, UrlSecurity.classifyAddress(InetAddress.getByName("fd12:3456:789a::1")))

        // fe80::/10 link-local
        assertEquals(UrlSecurity.AddressClassification.LINK_LOCAL, UrlSecurity.classifyAddress(InetAddress.getByName("fe80::1")))
    }

    @Test
    fun `IPv4-mapped IPv6 address correctly extracts and classifies IPv4 payload`() {
        val mappedLoopback = InetAddress.getByName("::ffff:127.0.0.1")
        assertEquals(UrlSecurity.AddressClassification.LOOPBACK, UrlSecurity.classifyAddress(mappedLoopback))

        val mappedPrivate = InetAddress.getByName("::ffff:192.168.1.5")
        assertEquals(UrlSecurity.AddressClassification.SITE_LOCAL, UrlSecurity.classifyAddress(mappedPrivate))

        val mappedPublic = InetAddress.getByName("::ffff:8.8.8.8")
        assertEquals(UrlSecurity.AddressClassification.SAFE_PUBLIC, UrlSecurity.classifyAddress(mappedPublic))
    }

    @Test
    fun `public IP addresses are accepted as SAFE_PUBLIC`() {
        assertEquals(UrlSecurity.AddressClassification.SAFE_PUBLIC, UrlSecurity.classifyAddress(InetAddress.getByName("8.8.8.8")))
        assertEquals(UrlSecurity.AddressClassification.SAFE_PUBLIC, UrlSecurity.classifyAddress(InetAddress.getByName("1.1.1.1")))
        assertEquals(UrlSecurity.AddressClassification.SAFE_PUBLIC, UrlSecurity.classifyAddress(InetAddress.getByName("2606:4700:4700::1111")))
    }

    @Test
    fun `validateUrlStructure enforces https and port 443 only`() {
        // http rejected
        assertFalse(UrlSecurity.validateUrlStructure("http://example.com/test.png").isSafe)
        // non-443 port rejected
        assertFalse(UrlSecurity.validateUrlStructure("https://example.com:8443/test.png").isSafe)
        assertFalse(UrlSecurity.validateUrlStructure("https://example.com:80/test.png").isSafe)
        // localhost and local domain names rejected
        assertFalse(UrlSecurity.validateUrlStructure("https://localhost/test.png").isSafe)
        assertFalse(UrlSecurity.validateUrlStructure("https://myrouter.local/test.png").isSafe)
        // IP literals in forbidden ranges rejected
        assertFalse(UrlSecurity.validateUrlStructure("https://127.0.0.1/test.png").isSafe)
        assertFalse(UrlSecurity.validateUrlStructure("https://[::1]/test.png").isSafe)
        assertFalse(UrlSecurity.validateUrlStructure("https://192.168.1.1/test.png").isSafe)
        assertFalse(UrlSecurity.validateUrlStructure("https://[fd00::1]/test.png").isSafe)

        // Valid public HTTPS URL accepted
        assertTrue(UrlSecurity.validateUrlStructure("https://api.github.com/repos").isSafe)
        assertTrue(UrlSecurity.validateUrlStructure("https://raw.githubusercontent.com:443/file.png").isSafe)
    }

    @Test
    fun `validateResolvedHost checks mock resolver outputs`() {
        val resolverLoopback = { _: String -> arrayOf(InetAddress.getByName("127.0.0.1")) }
        assertFalse(UrlSecurity.validateResolvedHost("some-cname-to-localhost.com", resolverLoopback).isSafe)

        val resolverMultiMixed = { _: String ->
            arrayOf(
                InetAddress.getByName("93.184.216.34"),
                InetAddress.getByName("10.0.0.5")
            )
        }
        assertFalse(UrlSecurity.validateResolvedHost("dual-homed.evil.com", resolverMultiMixed).isSafe)

        val resolverPublic = { _: String ->
            arrayOf(
                InetAddress.getByName("93.184.216.34"),
                InetAddress.getByName("2606:2800:220:1:248:1893:25c8:1946")
            )
        }
        assertTrue(UrlSecurity.validateResolvedHost("example.com", resolverPublic).isSafe)
    }
}
