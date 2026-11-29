package com.iqoption.neo.domain.model

/**
 * Modo de conta travado exclusivamente em DEMO/PRACTICE.
 * Não existe variante REAL no domínio do aplicativo por design de segurança.
 */
enum class AccountMode(val wireValue: String, val displayLabel: String) {
    PRACTICE(wireValue = "PRACTICE", displayLabel = "Modo DEMO")
}
