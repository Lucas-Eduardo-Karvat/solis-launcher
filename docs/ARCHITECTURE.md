# Arquitetura — Solis Launcher

Este documento descreve a organização modular do **Solis Launcher**, as responsabilidades de cada camada e como novos módulos (como Tarefas e Alarme) serão acoplados no futuro.

---

## 1. Visão Geral dos Módulos

```text
                ┌──────────────┐
                │     :app     │
                └──────┬───────┘
                       │
         ┌─────────────┼─────────────┐
         ▼             ▼             ▼
┌─────────────────┐ ┌────────┐ ┌───────────┐
│:feature:launcher│ │:core:ui│ │:core:data │
└────────┬────────┘ └───┬────┘ └─────┬─────┘
         │              │            │
         └──────────────┼────────────┘
                        ▼
                 ┌─────────────┐
                 │ :core:model │
                 └─────────────┘
```

### `:core:model` (Kotlin JVM puro)
* **Responsabilidade:** Conter apenas entidades de domínio e enums sem dependência do Android SDK.
* **Principais arquivos:**
  * `AppInfo`: representa um app instalável (`packageName`, `activityName`, `label`, `indexLetter`). Inclui `computeIndexLetter()` com normalização Unicode (`Á -> A`, números/símbolos -> `#`).
  * `AlphabetSide`: `RIGHT` ou `LEFT`.
  * `LauncherPreferences`: estado das preferências do usuário (`favoritePackages`, `hiddenPackages`, `alphabetSide`, `showAppIcons`).

### `:core:data` (Android Library)
* **Responsabilidade:** Acesso a dados do sistema Android e persistência local.
* **Principais arquivos:**
  * `InstalledAppsDataSource`: consulta `PackageManager` (`ACTION_MAIN` + `CATEGORY_LAUNCHER`), ordena com `Collator` respeitando o idioma, mantém cache em memória de ícones (`ConcurrentHashMap`) e expõe `launchApp`, `openAppInfo` e `requestUninstall`.
  * `PackageChangeMonitor`: `BroadcastReceiver` reativo (`callbackFlow`) para `ACTION_PACKAGE_ADDED`, `REMOVED`, `CHANGED` e `REPLACED`, atualizando a lista automaticamente.
  * `PreferencesDataSource`: persistência reativa com **Jetpack Preferences DataStore** (preservando a ordem dos favoritos).
  * `AppRepository`: fachada única consumida pelas features.

### `:core:ui` (Android Library + Jetpack Compose)
* **Responsabilidade:** Identidade visual e componentes reutilizáveis.
* **Principais arquivos:**
  * `SolisTheme`: tema Material 3 escuro com fundo transparente para exibir o papel de parede do sistema.
  * `SolisClockHeader`: relógio e data com atualização sincronizada à virada de minuto.
  * `AppIconImage`: renderização de `Drawable` em Compose com memoização de `ImageBitmap`.

### `:feature:launcher` (Android Library + Compose + ViewModel)
* **Responsabilidade:** Toda a experiência da tela inicial estilo Niagara.
* **Principais arquivos:**
  * `LauncherUiState` & `LauncherViewModel`: combina `installedApps()`, `preferences`, busca e overlays em um `StateFlow` único. Calcula `letterToListIndex` (`buildAlphabetIndex`) para que a barra A–Z role exatamente até a seção correspondente.
  * `AlphabetRail` & `AlphabetPreviewBubble`: barra vertical com `detectTapGestures` e `detectVerticalDragGestures`, feedback tátil e bolha flutuante.
  * `LauncherScreen`: lista principal (`LazyColumn`), barra de busca (com launch instantâneo ao restar 1 resultado), menu de contexto (long press) e diálogo de configurações.

### `:app` (Android Application)
* **Responsabilidade:** Integração com o sistema operacional Android.
* **Principais arquivos:**
  * `AndroidManifest.xml`: declara `<queries>` para `CATEGORY_LAUNCHER` e configura `MainActivity` com `CATEGORY_HOME`, `CATEGORY_DEFAULT`, `launchMode="singleTask"` e `stateNotNeeded="true"`.
  * `themes.xml`: habilita `windowShowWallpaper="true"` e fundo transparente.
  * `SolisAppContainer` & `SolisApplication`: injeção de dependências manual, explícita e leve.
  * `MainActivity`: intercepta o botão Voltar (`BackHandler`) para fechar busca/diálogos sem sair do launcher.

---

## 2. Evolução Futura (Roadmap Modular)

* **`:core:database`** (Room): armazenamento estruturado para tarefas, lembretes e alarmes.
* **`:feature:tasks`**: lista rápida de tarefas exibida logo abaixo do `SolisClockHeader` ou em painel lateral.
* **`:feature:alarm`**: despertador com `AlarmManager.setAlarmClock()`, `USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM` e `FullScreenIntent`.
