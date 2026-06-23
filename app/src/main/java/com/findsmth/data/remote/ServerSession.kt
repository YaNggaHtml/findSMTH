package com.findsmth.data.remote

object ServerSession {
    @Volatile
    var token: String? = null
}
