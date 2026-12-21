package de.robnice.alarmstrong.core.ha

import okhttp3.OkHttpClient
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * OkHttp client for Home Assistant. [allowInsecure] accepts self-signed certificates and is only
 * meant for debug builds (as in HomeShopList).
 */
fun haHttpClient(allowInsecure: Boolean): OkHttpClient {
    val builder = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.SECONDS)
        // Ping frames detect a dead connection (e.g. after a network change); Home Assistant answers them
        .pingInterval(20, TimeUnit.SECONDS)
    if (allowInsecure) {
        val trustAll = object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) = Unit
            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) = Unit
            override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
        }
        val context = SSLContext.getInstance("TLS").apply { init(null, arrayOf<TrustManager>(trustAll), SecureRandom()) }
        builder.sslSocketFactory(context.socketFactory, trustAll).hostnameVerifier { _, _ -> true }
    }
    return builder.build()
}
