package com.feder.compose

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean
import javax.net.ssl.SSLSocketFactory
import kotlin.concurrent.thread

class ProWebSocket {
    private var socket: Socket? = null
    private var input: BufferedInputStream? = null
    private var output: BufferedOutputStream? = null
    private val isConnected = AtomicBoolean(false)
    private val sendQueue = ConcurrentLinkedQueue<ByteArray>()
    private var username: String = ""
    private var token: String = ""
    private var host: String = "2.26.71.102"
    private var port: Int = 8002
    private var useTLS: Boolean = false
    private var reconnectThread: Thread? = null
    private val connectGuard = java.util.concurrent.atomic.AtomicBoolean(false)
    private var heartbeatThread: Thread? = null
    private var reconnectAttempts = 0
    private val MAX_RECONNECT_DELAY = 30000L // 30 сек максимум
    private val MAX_PAYLOAD_SIZE = 1048576 * 1024 // 1MB лимит
    private var lastPongTime = System.currentTimeMillis()
    
    var onMessage: ((String) -> Unit)? = null
    var onOpen: (() -> Unit)? = null
    var onError: ((String) -> Unit)? = null
    var onClose: (() -> Unit)? = null
    
    // Логирование в БД через HTTP
    private fun logToDb(message: String) {
        thread {
            try {
                val url = java.net.URL("http://$host:8006/api/logs")
                val conn = url.openConnection() as java.net.HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                val json = """{"log":"$message"}"""
                conn.outputStream.write(json.toByteArray())
                conn.outputStream.flush()
                conn.inputStream.close()
            } catch (_: Exception) {}
        }
    }
    
    fun connect(username: String, token: String, host: String = "2.26.71.102", port: Int = 8002, tls: Boolean = false) {
        if (!connectGuard.compareAndSet(false, true)) return
        if (isConnected.get() && this.host == host && this.port == port) return
        this.username = username
        this.token = token
        this.host = host
        this.port = port
        this.useTLS = tls
        
        thread(priority = Thread.MAX_PRIORITY) {
            while (true) {
                if (doConnect()) {
                    connectGuard.set(false)
                    startReader()
                    startWriter()
                    startHeartbeat()
                    break
                }
                val delay = minOf(2000L * (1 shl minOf(reconnectAttempts, 4)), MAX_RECONNECT_DELAY)
                reconnectAttempts++
                Thread.sleep(delay)
            }
        }
    }
    
    private fun doConnect(): Boolean {
        try { socket?.close() } catch (_: Exception) {}
        try {
            socket = if (useTLS) {
                SSLSocketFactory.getDefault().createSocket()
            } else {
                Socket()
            }
            socket?.tcpNoDelay = true
            socket?.keepAlive = true
            socket?.receiveBufferSize = 1024 * 1024
            socket?.sendBufferSize = 1024 * 1024
            socket?.connect(InetSocketAddress(host, port), 5000)
            
            input = BufferedInputStream(socket?.getInputStream(), 64 * 1024)
            output = BufferedOutputStream(socket?.getOutputStream(), 64 * 1024)
            
            val key = Base64.getEncoder().encodeToString(ByteArray(16) { (Math.random() * 256).toInt().toByte() })
            val path = if (useTLS) "/ws/$username?token=$token" else "/ws/$username?token=$token"
            val handshake = "GET $path HTTP/1.1\r\n" +
                "Host: $host:$port\r\n" +
                "Upgrade: websocket\r\n" +
                "Connection: Upgrade\r\n" +
                "Sec-WebSocket-Key: $key\r\n" +
                "Sec-WebSocket-Version: 13\r\n\r\n"
            
            output?.write(handshake.toByteArray(StandardCharsets.UTF_8))
            output?.flush()
            
            // === HANDSHAKE_BYTE_BY_BYTE_V1 ===
            // Читаем handshake по 1 байту, чтобы НЕ съесть первый WS-фрейм
            // (сервер сразу после 101 шлёт chats_list — его нельзя проглотить здесь)
            val response = StringBuilder()
            var prev3 = 0
            var prev2 = 0
            var prev1 = 0
            while (true) {
                val b = input?.read() ?: -1
                if (b < 0) break
                response.append(b.toChar())
                // Проверяем 


                if (prev3 == 13 && prev2 == 10 && prev1 == 13 && b == 10) break
                prev3 = prev2
                prev2 = prev1
                prev1 = b
            }
            // === /HANDSHAKE_BYTE_BY_BYTE_V1 ===
            
            logToDb("PRO_WS_HANDSHAKE: ${response.take(100)}")
            
            if (response.contains("101")) {
                isConnected.set(true)
                lastPongTime = System.currentTimeMillis()
                reconnectAttempts = 0 // Сброс при успехе
                logToDb("PRO_WS_CONNECTED")
                onOpen?.invoke()
                return true
            }
        } catch (e: Exception) {
            logToDb("PRO_WS_CONNECT_ERROR: ${e.message}")
        }
        return false
    }
    
    private fun startReader() {
        thread(priority = Thread.MAX_PRIORITY) {
            try {
                while (isConnected.get()) {
                    val frame = readFrame() ?: break
                    when (frame.opcode) {
                        0x1 -> {
                            try {
                                val text = String(frame.payload, StandardCharsets.UTF_8)
                                onMessage?.invoke(text)
                            } catch (e: Exception) {
                                logToDb("PRO_WS_UTF8_ERROR: ${e.message}")
                            }
                        }
                        0x8 -> {
                            isConnected.set(false)
                            onClose?.invoke()
                            scheduleReconnect()
                            return@thread
                        }
                        0x9 -> sendFrame(0xA, frame.payload) // Pong
                        0xA -> lastPongTime = System.currentTimeMillis() // Получен Pong
                    }
                }
            } catch (e: Exception) {
                logToDb("PRO_WS_READ_ERROR: ${e.message}")
                isConnected.set(false)
                scheduleReconnect()
            }
        }
    }
    
    private fun startWriter() {
        thread(priority = Thread.MAX_PRIORITY) {
            while (isConnected.get()) {
                val payload = sendQueue.poll()
                if (payload == null) {
                    Thread.sleep(1)
                    continue
                }
                try {
                    sendFrame(0x1, payload)
                    logToDb("PRO_WS_SENT: ${String(payload, StandardCharsets.UTF_8).take(50)}")
                } catch (e: Exception) {
                    logToDb("PRO_WS_SEND_ERROR: ${e.message}")
                }
            }
        }
    }
    
    private fun startHeartbeat() {
        heartbeatThread?.interrupt()
        heartbeatThread = thread {
            while (isConnected.get()) {
                Thread.sleep(30000) // Каждые 30 сек
                
                // Проверяем, получали ли Pong за последние 60 сек
                if (System.currentTimeMillis() - lastPongTime > 60000) {
                    logToDb("PRO_WS_HEARTBEAT_TIMEOUT")
                    isConnected.set(false)
                    scheduleReconnect()
                    return@thread
                }
                
                // Отправляем Ping
                try {
                    sendFrame(0x9, ByteArray(0))
                    logToDb("PRO_WS_PING")
                } catch (e: Exception) {
                    logToDb("PRO_WS_PING_ERROR: ${e.message}")
                }
            }
        }
    }
    
    private fun scheduleReconnect() {
        if (reconnectThread?.isAlive == true) return
        val dead = socket
        reconnectThread = thread {
            Thread.sleep(1000)
            if (socket !== dead) return@thread
            try { dead?.close() } catch (_: Exception) {}
            isConnected.set(false)
            connectGuard.set(false)
            connect(username, token, host, port, useTLS)
        }
    }
    
    fun send(text: String): Boolean {
        if (!isConnected.get()) {
            logToDb("PRO_WS_SEND_FAILED: not connected")
            return false
        }
        logToDb("PRO_WS_SEND_QUEUED: ${text.take(50)}")
        sendQueue.add(text.toByteArray(StandardCharsets.UTF_8))
        return true
    }
    
    private fun readFrame(): Frame? {
        val input = input ?: return null
        
        val first = input.read()
        if (first == -1) return null
        
        val second = input.read()
        if (second == -1) return null
        
        val opcode = first and 0x0F
        val masked = (second and 0x80) != 0
        var length = (second and 0x7F).toLong()
        
        if (length == 126L) {
            length = ((input.read() shl 8) or input.read()).toLong()
        } else if (length == 127L) {
            length = 0
            for (i in 0 until 8) {
                length = (length shl 8) or input.read().toLong()
            }
        }
        
        val maskKey = if (masked) ByteArray(4) { input.read().toByte() } else null
        
        if (length > MAX_PAYLOAD_SIZE) {
            logToDb("PRO_WS_PAYLOAD_TOO_LARGE: $length")
            return null
        }
        val payload = ByteArray(length.toInt())
        var totalRead = 0
        while (totalRead < length) {
            val read = input.read(payload, totalRead, (length - totalRead).toInt())
            if (read <= 0) break
            totalRead += read
        }
        
        if (maskKey != null) {
            for (i in payload.indices) {
                payload[i] = (payload[i].toInt() xor maskKey[i % 4].toInt()).toByte()
            }
        }
        
        return Frame(opcode, payload)
    }
    
    private fun sendFrame(opcode: Int, payload: ByteArray) {
        val output = output ?: return
        synchronized(output) {
            output.write(0x80 or opcode)
            
            val maskKey = ByteArray(4) { (Math.random() * 256).toInt().toByte() }
            
            if (payload.size < 126) {
                output.write(0x80 or payload.size)
            } else if (payload.size < 65536) {
                output.write(0x80 or 126)
                output.write((payload.size shr 8) and 0xFF)
                output.write(payload.size and 0xFF)
            } else {
                output.write(0x80 or 127)
                for (i in 7 downTo 0) {
                    output.write((payload.size shr (i * 8)) and 0xFF)
                }
            }
            
            output.write(maskKey)
            val masked = ByteArray(payload.size)
            for (i in payload.indices) {
                masked[i] = (payload[i].toInt() xor maskKey[i % 4].toInt()).toByte()
            }
            output.write(masked)
            output.flush()
        }
    }
    
    fun close() {
        try {
            sendFrame(0x8, ByteArray(0))
            isConnected.set(false)
            heartbeatThread?.interrupt()
            socket?.close()
        } catch (_: Exception) {}
    }
    
    private data class Frame(val opcode: Int, val payload: ByteArray)
}
