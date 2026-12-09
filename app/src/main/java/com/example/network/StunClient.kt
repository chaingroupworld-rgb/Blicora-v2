package com.example.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.ByteBuffer
import java.security.SecureRandom

data class StunServerConfig(
    val host: String,
    val port: Int = 19302
) {
    val uri: String get() = "stun:$host:$port"
}

data class StunDiscoveryResult(
    val isSuccess: Boolean,
    val stunServerUri: String,
    val localPort: Int = 0,
    val publicIp: String? = null,
    val publicPort: Int? = null,
    val rttMs: Long = 0L,
    val iceCandidateLine: String? = null,
    val errorMessage: String? = null
)

/**
 * Lightweight RFC 5389 STUN Binding client over UDP.
 * Contacts public Google STUN servers to discover the NAT-mapped public IP & port
 * and generate an ICE server-reflexive (srflx) candidate for 1-on-1 P2P voice/video calls.
 */
object StunClient {

    private const val STUN_BINDING_REQUEST: Short = 0x0001
    private const val STUN_BINDING_SUCCESS: Int = 0x0101
    private const val STUN_MAGIC_COOKIE: Int = 0x2112A442
    private const val ATTR_MAPPED_ADDRESS: Int = 0x0001
    private const val ATTR_XOR_MAPPED_ADDRESS: Int = 0x0020

    val defaultIceServers: List<StunServerConfig> = listOf(
        StunServerConfig("stun.l.google.com", 19302),
        StunServerConfig("stun1.l.google.com", 19302),
        StunServerConfig("stun2.l.google.com", 19302),
        StunServerConfig("stun3.l.google.com", 19302)
    )

    suspend fun discoverMappedEndpoint(
        servers: List<StunServerConfig> = defaultIceServers,
        timeoutMs: Int = 3500
    ): StunDiscoveryResult = withContext(Dispatchers.IO) {
        var lastError = "STUN সার্ভারে সংযোগ করা যায়নি"
        var lastUri = servers.firstOrNull()?.uri ?: "stun:stun.l.google.com:19302"

        for (server in servers) {
            lastUri = server.uri
            val result = probeSingleServer(server, timeoutMs)
            if (result.isSuccess) {
                return@withContext result
            }
            if (!result.errorMessage.isNullOrBlank()) {
                lastError = result.errorMessage
            }
        }

        StunDiscoveryResult(
            isSuccess = false,
            stunServerUri = lastUri,
            errorMessage = lastError
        )
    }

    private fun probeSingleServer(
        server: StunServerConfig,
        timeoutMs: Int
    ): StunDiscoveryResult {
        var socket: DatagramSocket? = null
        return try {
            socket = DatagramSocket().apply {
                soTimeout = timeoutMs
            }
            val localPort = socket.localPort
            val address = InetAddress.getByName(server.host)

            // Build 20-byte RFC 5389 STUN Binding Request
            val txId = ByteArray(12)
            SecureRandom().nextBytes(txId)

            val requestBuffer = ByteBuffer.allocate(20).apply {
                putShort(STUN_BINDING_REQUEST)
                putShort(0) // Message length = 0
                putInt(STUN_MAGIC_COOKIE)
                put(txId)
            }
            val reqBytes = requestBuffer.array()

            val startNs = System.nanoTime()
            socket.send(DatagramPacket(reqBytes, reqBytes.size, address, server.port))

            val respBytes = ByteArray(512)
            val respPacket = DatagramPacket(respBytes, respBytes.size)
            socket.receive(respPacket)
            val rttMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)

            val parsed = parseStunResponse(respBytes, respPacket.length, txId)
            if (parsed != null) {
                val (publicIp, publicPort) = parsed
                val iceCandidate =
                    "candidate:1 1 udp 1694498815 $publicIp $publicPort typ srflx raddr 0.0.0.0 rport $localPort"
                StunDiscoveryResult(
                    isSuccess = true,
                    stunServerUri = server.uri,
                    localPort = localPort,
                    publicIp = publicIp,
                    publicPort = publicPort,
                    rttMs = rttMs,
                    iceCandidateLine = iceCandidate
                )
            } else {
                StunDiscoveryResult(
                    isSuccess = false,
                    stunServerUri = server.uri,
                    localPort = localPort,
                    errorMessage = "STUN রেসপন্স পার্স করা যায়নি"
                )
            }
        } catch (e: Exception) {
            StunDiscoveryResult(
                isSuccess = false,
                stunServerUri = server.uri,
                errorMessage = e.localizedMessage ?: "নেটওয়ার্ক টাইমআউট"
            )
        } finally {
            try {
                socket?.close()
            } catch (_: Exception) {
            }
        }
    }

    private fun parseStunResponse(
        data: ByteArray,
        length: Int,
        expectedTxId: ByteArray
    ): Pair<String, Int>? {
        if (length < 20) return null
        val buf = ByteBuffer.wrap(data, 0, length)
        val msgType = buf.short.toInt() and 0xFFFF
        val msgLen = buf.short.toInt() and 0xFFFF
        val magic = buf.int
        if (msgType != STUN_BINDING_SUCCESS || magic != STUN_MAGIC_COOKIE) return null

        val respTxId = ByteArray(12)
        buf.get(respTxId)
        if (!respTxId.contentEquals(expectedTxId)) return null

        val endOffset = (20 + msgLen).coerceAtMost(length)
        var fallbackMapped: Pair<String, Int>? = null

        while (buf.position() + 4 <= endOffset) {
            val attrType = buf.short.toInt() and 0xFFFF
            val attrLen = buf.short.toInt() and 0xFFFF
            val valueStart = buf.position()
            if (valueStart + attrLen > endOffset) break

            if (attrType == ATTR_XOR_MAPPED_ADDRESS && attrLen >= 8) {
                buf.get() // reserved
                val family = buf.get().toInt() and 0xFF
                val xPort = buf.short.toInt() and 0xFFFF
                val port = xPort xor (STUN_MAGIC_COOKIE ushr 16)
                if (family == 0x01) { // IPv4
                    val xAddr = buf.int
                    val addr = xAddr xor STUN_MAGIC_COOKIE
                    val ip = formatIpv4(addr)
                    return Pair(ip, port)
                }
            } else if (attrType == ATTR_MAPPED_ADDRESS && attrLen >= 8) {
                buf.get() // reserved
                val family = buf.get().toInt() and 0xFF
                val port = buf.short.toInt() and 0xFFFF
                if (family == 0x01) {
                    val addr = buf.int
                    fallbackMapped = Pair(formatIpv4(addr), port)
                }
            }

            // Attributes are 4-byte padded in STUN
            val paddedLen = (attrLen + 3) and 0xFFFFFFFC.toInt()
            val nextPos = valueStart + paddedLen
            if (nextPos > endOffset) break
            buf.position(nextPos)
        }
        return fallbackMapped
    }

    private fun formatIpv4(addr: Int): String {
        val b1 = (addr ushr 24) and 0xFF
        val b2 = (addr ushr 16) and 0xFF
        val b3 = (addr ushr 8) and 0xFF
        val b4 = addr and 0xFF
        return "$b1.$b2.$b3.$b4"
    }
}
