# IQ Option NEO — App Android (100% Kotlin | Exclusivo DEMO)

Aplicativo Android nativo desenvolvido **100% em Kotlin** (Jetpack Compose + Material 3 + Navigation Compose + DataStore + MVVM/Clean Architecture), fiel ao mockup visual **IQ Option NEO** e às regras de negócio/risco do relatório técnico (`../relatorio_projeto_iq_demo.html`).

## Telas Implementadas
1. **Splash (`SplashScreen`)**: Branding *IQ Option NEO — AI Trading Bot*, ilustração vetorial neon e barra de carregamento.
2. **Início / Dashboard (`DashboardScreen`)**: Saldo DEMO (`$53.54` inicial auditado), lucro do dia, gráfico de *equity* interativo (`1H`, `1D`, `1W`, `1M`), KPIs (`Win Rate`, `Trades`, `Lucro Total`) e CTA `Iniciar Bot`.
3. **AI Bot (`AiBotScreen`)**: Anel pulsante com status `Online`, cronômetro ao vivo, `Stake` dinâmico (G0/G1/G2), `Duração`, `Gestão de Risco`, `Pausar Bot` / `Retomar Bot` e `Parar Tudo`.
4. **Estratégias (`StrategiesScreen`)**: Filtros `Todas`, `Top`, `Ativas`, mini gráficos *sparkline*, ativação/desativação persistente e destaque dourado `Melhor Estratégia` (`PinBar Trend 100.0%`).
5. **Histórico de Trading (`HistoryScreen`)**: Pré-carregado com os **38 trades reais auditados em DEMO** + novas operações simuladas, filtros `Todas`, `Wins`, `Losses` e filtro extra de recuperações `G1/G2`.
6. **Notícias (`NewsScreen`)**: Categorias `Econômicas`, `Mercado`, `Forex` com ilustrações vetoriais offline e tags de impacto (`USD`, `EUR`, `XAU`, `OTC`, `JPY`).
7. **Definições (`SettingsScreen`)**: Cartão **Modo DEMO travado** (bloqueia qualquer tentativa de conta `REAL`), ajustes persistentes de `Stake Padrão`, `Stop Loss`, `Take Profit`, `Nível de Gale (0–2)`, `Duração dos Tickets`, `Notificações` e `Restaurar Base 38 Trades`.
8. **Parabéns (`VictoryScreen`)**: Tela de comemoração com troféu dourado exibida automaticamente em operações vencedoras.

## Blindagem DEMO e Regras de Risco
- `AccountSafetyGuard` bloqueia permanentemente qualquer modo diferente de `PRACTICE` / `DEMO` (`RealAccountBlockedException`).
- `RiskManager` impõe payout mínimo (`≥ 84%`), Stop-Loss (`20%`), Stop-Win (`25%`), Circuit Breaker após `3` losses seguidos, cooldown de `5 min` por ativo após loss e Smart Capped Martingale com teto `G2`.

## Como Compilar no GitHub Actions (CI)
```bash
cd /home/user/iq-option-neo-android
git init
git add .
git commit -m "feat: IQ Option NEO Android app 100% Kotlin (DEMO only)"
git branch -M main
git remote add origin https://github.com/SEU_USUARIO/iq-option-neo-android.git
git push -u origin main
```
O workflow `.github/workflows/build-apk.yml` executará automaticamente os testes unitários (`testDebugUnitTest`), gerará o **APK Debug** e o **AAB Release** e disponibilizará os artefatos na aba **Actions** do GitHub.
