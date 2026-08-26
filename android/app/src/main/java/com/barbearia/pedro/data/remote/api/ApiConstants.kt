package com.barbearia.pedro.data.remote.api

import com.barbearia.pedro.BuildConfig

/**
 * API configuration constants.
 *
 * BASE_URL is set via BuildConfig:
 * - Debug: http://10.0.2.2:8000/ (emulator -> host localhost)
 * - Release: https://api.barbearia.com/
 */
object ApiConstants {
    val BASE_URL: String = BuildConfig.API_BASE_URL
}
