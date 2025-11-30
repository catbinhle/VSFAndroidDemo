package com.vsf.app.data.network

data class NetworkConfig(
    val baseUrl: String,
    val defaultHeaders: Map<String, String> = emptyMap(),
    val timeoutSeconds: Long = 30
) {
    fun buildUrl(path: String): String {
        return if (path.startsWith("http")) {
            path
        } else {
            baseUrl.trimEnd('/') + "/" + path.trimStart('/')
        }
    }
}
