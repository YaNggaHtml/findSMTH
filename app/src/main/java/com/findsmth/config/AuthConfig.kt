package com.findsmth.config

import com.findsmth.BuildConfig

object AuthConfig {
    val enabled: Boolean get() = BuildConfig.AUTH_ENABLED
}
