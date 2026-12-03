package io.github.deianvn.kitmobile.example

import android.app.Application
import io.github.deianvn.kitmobile.KitMobile

class ExampleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        KitMobile.initialize(this)
    }
}
