package com.multirium.mobile.launcher.web

import retrofit2.Call
import retrofit2.http.GET

interface Interface {
    @get:GET("https://www.dropbox.com/scl/fi/1qtf5knh5he5fx71o68g0/servers.json?rlkey=fkca6dn3fyc0gt973wvqp43yn&st=hkbpuf96&dl=1")
    val servers: Call<List<ServerInfoResponse?>?>?

    @get:GET("https://www.dropbox.com/scl/fi/anxlvi22wyrbjmheauwko/news.json?rlkey=i9b68legb069mij0u0off01lu&st=bqp1lyet&dl=1")
    val news: Call<List<NewsInfoResponse?>?>?
}
