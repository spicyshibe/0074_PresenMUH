package com.example.presenmuh

import android.app.Application
import com.example.presenmuh.data.network.ContainerApp
import com.example.presenmuh.data.network.ContainerDataApp

class PresenMuhApplication : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = ContainerDataApp(this)
    }
}
