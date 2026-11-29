package com.iqoption.neo.domain.risk

import com.iqoption.neo.domain.model.AccountMode

class RealAccountBlockedException(message: String) : SecurityException(message)

/**
 * Trava de segurança inegociável (equivalente ao src/safety.py do relatório técnico):
 * Qualquer tentativa de operar ou alternar para conta REAL é bloqueada imediatamente.
 */
object AccountSafetyGuard {

    private val allowedModes = setOf("PRACTICE", "DEMO")
    val lockedMode: AccountMode = AccountMode.PRACTICE

    fun enforceDemoOnly(requestedMode: String): AccountMode {
        val normalized = requestedMode.trim().uppercase()
        if (normalized !in allowedModes) {
            throw RealAccountBlockedException(
                "BLOQUEIO DE SEGURANÇA: Conta '$requestedMode' proibida. " +
                    "Este aplicativo opera exclusivamente em modo DEMO (PRACTICE)."
            )
        }
        return AccountMode.PRACTICE
    }
}
