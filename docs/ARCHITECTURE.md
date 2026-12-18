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
* **Responsabilidade:** Conter entidades de domínio e enums sem dependência do Android SDK.
* **Principais arquivos:**
  * `AppInfo`: representa um app instalável (`packageName`, `activityName`, `label`, `indexLetter`) com normalização Unicode (`Á -> A`, dígitos/símbolos -> `#`).
  * `StyleModels`: define `LauncherStylePreset` (6 suites completas), `WallpaperStyle` (6 fundos), `LauncherFont` (5 fontes), `IconVisualStyle` (7 estilos de ícones), `ListDensity`, `ListAlignment`, `TextSizeScale` e `IconSizeScale`.
  * `LauncherPreferences`: estado completo de personalização (com `alphabetAlwaysVisible = false` por padrão).

### `:core:data` (Android Library)
* **Responsabilidade:** Acesso a dados do sistema Android e persistência local.
* **Principais arquivos:**
  * `InstalledAppsDataSource`: consulta `PackageManager`, ordena com `Collator`, mantém cache em memória de ícones (`ConcurrentHashMap`) e expõe `launchApp`, `openAppInfo` e `requestUninstall`.
  * `PackageChangeMonitor`: `BroadcastReceiver` reativo (`callbackFlow`) para `ACTION_PACKAGE_ADDED`, `REMOVED`, `CHANGED` e `REPLACED`.
  * `PreferencesDataSource`: persistência reativa com **Jetpack Preferences DataStore**, incluindo `applyStylePreset()` atômico, setters granulares e `resetCustomizationToDefaults()`.
  * `AppRepository`: fachada única consumida pelas features.

### `:core:ui` (Android Library + Jetpack Compose)
* **Responsabilidade:** Motor visual completo (wallpapers vetoriais, fontes embarcadas, estilos de ícones e paletas).
* **Principais arquivos:**
  * `res/font/*.ttf`: fontes reais embarcadas (*Plus Jakarta Sans*, *Quicksand*, *Space Mono*, *Fredoka*, *Playfair Display*).
  * `res/drawable/ic_solis_sun.xml`: ícone vetorial do Solis Launcher.
  * `SolisFonts`: mapeia `LauncherFont` para `FontFamily`.
  * `SolisTheme`: `SolisStylePalette` + `LocalSolisPalette`, garantindo alto contraste automático entre temas claros/cartunescos e escuros/AMOLED.
  * `SolisWallpapers`: `SolisWallpaperBackground` e `WallpaperMiniPreview` em Compose `Canvas` (Floresta & Sol, Obsidian AMOLED, Aurora Colorida, Céu & Colinas HQ, Noir & Champagne e Sistema Transparente).
  * `AppIconImage`: `StyledAppIcon` aplica os 7 estilos visuais de ícones (Original, Cápsula Natureza, Monocromático P&B, Pop Colorido, Sticker Cartoon, Champagne Dourado e Oculto).
  * `SolisClockHeader`: relógio 12h/24h e data sincronizados à virada de minuto.

### `:feature:launcher` (Android Library + Compose + ViewModel)
* **Responsabilidade:** Experiência da tela inicial estilo Niagara e tela completa de configurações.
* **Principais arquivos:**
  * `LauncherUiState` & `LauncherViewModel`: combina apps instalados, favoritos, busca (incluindo busca por *"Solis Launcher"*), overlays e preferências. `buildAlphabetIndex()` calcula o offset exato de cada letra na `LazyColumn` considerando se o relógio e favoritos estão ativos.
  * `AlphabetRail`: barra compacta e centralizada verticalmente na borda da tela. Mantém a faixa de toque sempre montada e anima apenas `graphicsLayer.alpha`, permitindo que fique oculta por padrão (`alphabetAlwaysVisible = false`) e apareça instantaneamente ao tocar/arrastar na borda.
  * `LauncherScreen`: lista principal com gesto `NestedScrollConnection` (puxar para baixo no topo abre a busca), menu de contexto (toque longo) e o item dedicado **"Solis Launcher"** ao final da lista.
  * `SolisSettingsScreen`: tela cheia com grade visual dos 6 estilos (live mini-previews), personalização individual de cada propriedade, gerenciamento de favoritos/ocultos e ações de sistema.

### `:app` (Android Application)
* **Responsabilidade:** Integração com o Android OS.
* **Principais arquivos:**
  * `AndroidManifest.xml`: `<queries>` para `CATEGORY_LAUNCHER`, `MainActivity` com `CATEGORY_HOME` + `CATEGORY_DEFAULT` e ícone adaptativo `@mipmap/ic_launcher`.
  * `themes.xml`: `windowShowWallpaper="true"` e fundo transparente.
  * `MainActivity`: aplica `SolisTheme(uiState.preferences)`, ajusta dinamicamente `isAppearanceLightStatusBars` / `isAppearanceLightNavigationBars` para legibilidade em fundos claros (como *Toon HQ*) e escuros, e intercepta `BackHandler`.

---

## 2. Evolução Futura (Roadmap Modular)

* **`:core:database`** (Room): armazenamento estruturado para tarefas, lembretes e alarmes.
* **`:feature:tasks`**: lista rápida de tarefas exibida logo abaixo do `SolisClockHeader` ou em painel lateral.
* **`:feature:alarm`**: despertador com `AlarmManager.setAlarmClock()`, `USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM` e `FullScreenIntent`.
