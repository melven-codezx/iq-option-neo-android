package com.iqoption.neo

import android.app.Application
import com.iqoption.neo.domain.risk.AccountSafetyGuard

class IqOptionNeoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AccountSafetyGuard.enforceDemoOnly("PRACTICE")
    }
}
