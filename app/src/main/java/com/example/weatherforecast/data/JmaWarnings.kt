package com.example.weatherforecast.data

import retrofit2.http.GET
import retrofit2.http.Path

interface JmaApi {
    @GET("{office}.json")
    suspend fun getWarnings(@Path("office") office: String): JmaWarningResponse
}

data class JmaWarningResponse(
    val reportDatetime: String? = null,
    val areaTypes: List<JmaAreaType>? = null,
)

data class JmaAreaType(val areas: List<JmaArea>? = null)

data class JmaArea(val code: String? = null, val warnings: List<JmaWarning>? = null)

data class JmaWarning(val code: String? = null, val status: String? = null)

// The warnings in force for the city's area, ready to show.
data class JmaReport(
    val area: String,
    val names: List<String>,
    val reportedAt: String?,
)

// The prefecture the city belongs to (Open-Meteo's admin1) and the JMA office
// that publishes its warnings. Hokkaido has several offices; the Sapporo one
// covers the Ishikari area, which is where most of the cities are.
private val JMA_OFFICES = mapOf(
    "北海道" to "016000",
    "青森県" to "020000",
    "岩手県" to "030000",
    "宮城県" to "040000",
    "秋田県" to "050000",
    "山形県" to "060000",
    "福島県" to "070000",
    "茨城県" to "080000",
    "栃木県" to "090000",
    "群馬県" to "100000",
    "埼玉県" to "110000",
    "千葉県" to "120000",
    "東京都" to "130000",
    "神奈川県" to "140000",
    "新潟県" to "150000",
    "富山県" to "160000",
    "石川県" to "170000",
    "福井県" to "180000",
    "山梨県" to "190000",
    "長野県" to "200000",
    "岐阜県" to "210000",
    "静岡県" to "220000",
    "愛知県" to "230000",
    "三重県" to "240000",
    "滋賀県" to "250000",
    "京都府" to "260000",
    "大阪府" to "270000",
    "兵庫県" to "280000",
    "奈良県" to "290000",
    "和歌山県" to "300000",
    "鳥取県" to "310000",
    "島根県" to "320000",
    "岡山県" to "330000",
    "広島県" to "340000",
    "山口県" to "350000",
    "徳島県" to "360000",
    "香川県" to "370000",
    "愛媛県" to "380000",
    "高知県" to "390000",
    "福岡県" to "400000",
    "佐賀県" to "410000",
    "長崎県" to "420000",
    "熊本県" to "430000",
    "大分県" to "440000",
    "宮崎県" to "450000",
    "鹿児島県" to "460100",
    "沖縄県" to "471000",
)

private val JMA_WARNINGS = mapOf(
    "02" to "暴風雪警報",
    "03" to "大雨警報",
    "04" to "洪水警報",
    "05" to "暴風警報",
    "06" to "大雪警報",
    "07" to "波浪警報",
    "08" to "高潮警報",
    "10" to "大雨注意報",
    "11" to "大雪注意報",
    "12" to "風雪注意報",
    "13" to "洪水注意報",
    "14" to "雷注意報",
    "15" to "強風注意報",
    "16" to "波浪注意報",
    "17" to "融雪注意報",
    "20" to "濃霧注意報",
    "21" to "乾燥注意報",
    "22" to "なだれ注意報",
    "23" to "低温注意報",
    "24" to "霜注意報",
    "25" to "着氷注意報",
    "26" to "着雪注意報",
    "32" to "暴風雪特別警報",
    "33" to "大雨特別警報",
    "35" to "暴風特別警報",
    "36" to "大雪特別警報",
    "37" to "波浪特別警報",
    "38" to "高潮特別警報",
)

fun jmaOffice(admin1: String?): String? = JMA_OFFICES[admin1]

// Only the warnings that are actually in force: the list also carries "解除"
// and "発表警報・注意報はなし" entries.
fun jmaReport(response: JmaWarningResponse, area: String): JmaReport? {
    val warnings = response.areaTypes?.firstOrNull()?.areas?.firstOrNull()?.warnings.orEmpty()
    val names = warnings
        .filter { warning ->
            val status = warning.status
            status != null && status != "解除" && status != "発表警報・注意報はなし"
        }
        .mapNotNull { JMA_WARNINGS[it.code] }
        .distinct()
    if (names.isEmpty()) return null
    return JmaReport(area = area, names = names, reportedAt = response.reportDatetime)
}
