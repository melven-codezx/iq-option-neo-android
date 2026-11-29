package com.iqoption.neo

import com.iqoption.neo.domain.model.AccountMode
import com.iqoption.neo.domain.risk.AccountSafetyGuard
import com.iqoption.neo.domain.risk.RealAccountBlockedException
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountSafetyGuardTest {

    @Test
    fun `enforceDemoOnly permite apenas PRACTICE ou DEMO`() {
        assertEquals(AccountMode.PRACTICE, AccountSafetyGuard.enforceDemoOnly("PRACTICE"))
        assertEquals(AccountMode.PRACTICE, AccountSafetyGuard.enforceDemoOnly("demo"))
    }

    @Test(expected = RealAccountBlockedException::class)
    fun `enforceDemoOnly bloqueia conta REAL imediatamente`() {
        AccountSafetyGuard.enforceDemoOnly("REAL")
    }
}
