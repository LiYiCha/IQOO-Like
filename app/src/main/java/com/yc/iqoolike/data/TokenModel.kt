package com.yc.iqoolike.data

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * iQOO 社区全量凭证数据模型（9项完整参数）
 */
data class TokenModel(
    @SerializedName("id")
    val id: String = UUID.randomUUID().toString(),

    @SerializedName("accessToken")
    val accessToken: String = "",

    @SerializedName("userId")
    val userId: Long = 0L,

    @SerializedName("expiresIn")
    val expiresIn: Long = 2592000L, // 默认 30 天

    @SerializedName("vivotoken")
    val vivotoken: String = "",

    @SerializedName("openid")
    val openid: String = "",

    @SerializedName("nickname")
    val nickname: String = "",

    @SerializedName("mobile")
    val mobile: String = "",

    @SerializedName("versionCode")
    val versionCode: Int = 0,

    @SerializedName("xVisitor")
    val xVisitor: String = "",

    @SerializedName("timestamp")
    val timestamp: Long = System.currentTimeMillis() / 1000,

    @SerializedName("source")
    val source: String = "广播" // "广播" 或 "快照"
) {
    /** 剩余秒数 */
    val remainingSeconds: Long
        get() {
            val elapsed = (System.currentTimeMillis() / 1000) - timestamp
            return (expiresIn - elapsed).coerceAtLeast(0)
        }

    /** 剩余天数 */
    val remainingDays: Long
        get() = remainingSeconds / 86400

    /** 剩余小时数 */
    val remainingHours: Long
        get() = remainingSeconds / 3600

    /** 适合大号数值展示的 (主数值, 单位说明) */
    val remainingHeroDisplay: Pair<String, String>
        get() {
            val seconds = remainingSeconds
            return when {
                seconds <= 0 -> "0" to "已过期"
                seconds >= 86400 -> "${seconds / 86400}" to "天剩余"
                seconds >= 3600 -> "${seconds / 3600}" to "小时剩余"
                else -> "<1" to "小时剩余"
            }
        }

    /** 适合列表/胶囊展示的简短剩余时间 */
    val remainingSummary: String
        get() {
            val seconds = remainingSeconds
            return when {
                seconds <= 0 -> "已过期"
                seconds >= 86400 -> "剩 ${seconds / 86400} 天"
                seconds >= 3600 -> "剩 ${seconds / 3600} 小时"
                else -> "剩不足 1 小时"
            }
        }

    /** 是否已过期 */
    val isExpired: Boolean
        get() = remainingSeconds <= 0

    /** 是否临期（<= 7 天） */
    val isExpiringSoon: Boolean
        get() = !isExpired && remainingSeconds <= 7L * 86400L

    /** 剩余进度比例 (0.0 ~ 1.0) */
    val progressRatio: Float
        get() = if (expiresIn > 0) (remainingSeconds.toFloat() / expiresIn.toFloat()).coerceIn(0f, 1f) else 0f

    /** 格式化日期 */
    val formattedTime: String
        get() = fullDateFormat.get()?.format(Date(timestamp * 1000)).orEmpty()

    val shortTime: String
        get() = shortDateFormat.get()?.format(Date(timestamp * 1000)).orEmpty()

    /** 转为 KEY=VALUE 格式 */
    fun toKeyValueString(): String {
        return buildString {
            appendLine("accessToken=$accessToken")
            appendLine("userId=$userId")
            appendLine("expiresIn=$expiresIn")
            appendLine("openid=$openid")
            appendLine("vivotoken=$vivotoken")
            appendLine("nickname=$nickname")
            appendLine("mobile=$mobile")
            appendLine("versionCode=$versionCode")
            appendLine("x-visitor=$xVisitor")
            appendLine("timestamp=$timestamp")
        }
    }

    /** 转为 JSON 格式 */
    fun toJson(): String = sharedGson.toJson(this)

    companion object {
        private val sharedGson = Gson()

        private val fullDateFormat = object : ThreadLocal<SimpleDateFormat>() {
            override fun initialValue(): SimpleDateFormat =
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        }

        private val shortDateFormat = object : ThreadLocal<SimpleDateFormat>() {
            override fun initialValue(): SimpleDateFormat =
                SimpleDateFormat("HH:mm", Locale.getDefault())
        }

        fun fromJson(json: String): TokenModel? {
            return try {
                sharedGson.fromJson(json, TokenModel::class.java)
            } catch (_: Exception) {
                null
            }
        }
    }
}
