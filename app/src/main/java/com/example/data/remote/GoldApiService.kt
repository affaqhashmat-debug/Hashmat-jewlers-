package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET

@JsonClass(generateAdapter = true)
data class GoldPriceOrgResponse(
    @Json(name = "ts") val timestamp: Long? = null,
    @Json(name = "items") val items: List<GoldPriceOrgItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class GoldPriceOrgItem(
    @Json(name = "curr") val currency: String? = null,
    @Json(name = "xauPrice") val xauPrice: Double = 0.0,
    @Json(name = "chgXau") val chgXau: Double = 0.0,
    @Json(name = "pcXau") val pcXau: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class GoldApiComResponse(
    @Json(name = "name") val name: String? = null,
    @Json(name = "price") val price: Double = 0.0,
    @Json(name = "symbol") val symbol: String? = null
)

@JsonClass(generateAdapter = true)
data class ExchangeRateResponse(
    @Json(name = "result") val result: String? = null,
    @Json(name = "rates") val rates: Map<String, Double> = emptyMap()
)

interface GoldPriceOrgApi {
    @GET("dbXRates/PKR")
    suspend fun getGoldRatePkr(): GoldPriceOrgResponse

    @GET("dbXRates/USD")
    suspend fun getGoldRateUsd(): GoldPriceOrgResponse
}

interface GoldApiComApi {
    @GET("price/XAU")
    suspend fun getXauUsd(): GoldApiComResponse
}

interface ExchangeRateApi {
    @GET("v1/latest/USD")
    suspend fun getUsdRates(): ExchangeRateResponse
}
