package com.findsmth.ui.navigation

object Routes {
    const val HOME = "home"
    const val CAMERA = "camera"
    const val LOADING = "loading/{photoPath}"
    const val REVEAL = "reveal/{cardId}"
    const val CARD_DETAIL = "card/{cardId}"
    const val SETTINGS = "settings"
    const val FEED_DETAIL = "feed/{discoveryId}"
    const val LOGIN = "login"
    const val REGISTER = "register"

    fun loading(photoPath: String): String {
        val encoded = java.net.URLEncoder.encode(photoPath, Charsets.UTF_8.name())
        return "loading/$encoded"
    }

    fun reveal(cardId: Long): String = "reveal/$cardId"
    fun cardDetail(cardId: Long): String = "card/$cardId"
    fun feedDetail(discoveryId: String): String = "feed/$discoveryId"
}
