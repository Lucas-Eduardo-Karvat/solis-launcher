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
  * `StyleModels`: define `LauncherStylePreset` (12 suites autorais do Solis), `WallpaperStyle` (12 wallpapers `.webp` + foto da galeria + sistema transparente), `LauncherFont` (5 fontes), `IconVisualStyle` (8 estilos: `LAWN_LINE`, `SOLIS_DOTS`, `SOLIS_GOLD`, `SOFT_STICKER`, `PASTEL_TONAL`, `FROSTED_GLASS`, `ORIGINAL`, `HIDDEN`), `AlphabetFontSize`, `AlphabetWaveIntensity`, `ListDensity`, `ListAlignment`, `TextSizeScale` e `IconSizeScale`.
  * `HomeWidgetModels`: define `GeocodedCity`, `NextAlarmInfo`, `WeatherInfo`, `WeatherConditionType` e `HomeWidgetSnapshot`.
  * `LauncherPreferences`: estado completo de personalização (incluindo customização da barra alfabética, localização fixa do clima e contador leve local de frequência de abertura `appLaunchCounts`).

### `:core:data` (Android Library)
* **Responsabilidade:** Acesso a dados do sistema Android e persistência local.
* **Principais arquivos:**
  * `InstalledAppsDataSource`: usa a API oficial **`LauncherApps` + `UserManager`** em `Dispatchers.IO` para listar todos os perfis (Pessoal e Work Profile / Dual Apps), abrir apps por `UserHandle`, consultar **App Shortcuts** no toque longo (`hasShortcutHostPermission`) e disparar atalhos nativos.
  * `PackageChangeMonitor`: `LauncherApps.Callback` reativo (`callbackFlow`) escutando instalação, remoção, atualização e suspensão de apps em todos os perfis.
  * `CalendarDataSource`: lê o próximo evento de hoje via `CalendarContract.Instances` (permissão opcional `READ_CALENDAR`, fallback silencioso).
  * `UsageStatsDataSource`: calcula o tempo total de tela hoje e Top 3 apps via `UsageStatsManager` (opt-in `PACKAGE_USAGE_STATS`, fallback silencioso).
  * `SolisNotificationListener` & `NotificationRepositoryBus`: `NotificationListenerService` 100% local e opt-in alimentando badges/prévias de notificação nos Favoritos e controles de mídia via `MediaSessionManager`.
  * `PreferencesDataSource` & `BackupManager`: persistência reativa com **Jetpack Preferences DataStore** (incluindo `customAppLabels`, `favoriteFolders`, `mindfulPausePackages`, `applyStylePreset()` atômico e migração de chaves legadas) + exportação/restauração portátil em 1 arquivo JSON (`schemaVersion = 1`).
  * `NextAlarmDataSource`: observa o próximo alarme do sistema via `AlarmManager.nextAlarmClock` + `ACTION_NEXT_ALARM_CLOCK_CHANGED` (zero permissões extras, zero polling) e abre o app de relógio no toque.
  * `WeatherDataSource`: cliente leve Open-Meteo (sem chave de API) com suporte prioritário a **cidade fixa** via **Open-Meteo Geocoding API** (`searchCities`, 0% GPS / 0% permissão de localização) + fallback opcional por `ACCESS_COARSE_LOCATION` (`getLastKnownLocation`), cache de 45 minutos por coordenada e fallback silencioso `null`.
  * `AppRepository`: fachada única consumida pelas features.

### `:core:ui` (Android Library + Jetpack Compose)
* **Responsabilidade:** Motor visual de nível estúdio (wallpapers em alta resolução `.webp`, catálogo vetorial `Lawnicons`, fontes embarcadas e paletas adaptativas).
* **Principais arquivos:**
  * `res/drawable-nodpi/wp_*.webp`: 12 wallpapers curados em `1080x2400` WebP (incluindo NASA/JWST, Campos Verdes, Oceano Sereno e Arquitetura Minimalista) + suporte a foto da galeria salva em `filesDir/custom_wallpaper.webp`.
  * `res/drawable/ic_lawn_*.xml`: 106 ícones vetoriais convertidos do projeto open-source **Lawnicons** (Apache 2.0) + `ic_lawn_generic_app.xml`.
  * `LawniconsCatalog`: mapeia 150+ pacotes populares com cache `ConcurrentHashMap` (`O(1)` no scroll) e fallback universal por categoria (`camera`, `clock`, `calendar`, `chat`, `bank`, `maps`, `music`, `video`, `files`, `settings`, etc.).
  * `AppIconCache`: cache global limitado em `LruCache` (`8 MB`, bitmaps `96×96`) + `ConcurrentHashMap` de acentos vibrantes, carregando e rasterizando ícones exclusivamente em `Dispatchers.IO` (zero `PackageManager` IPC ou `toBitmap()` na UI thread).
  * `res/font/*.ttf`: 5 famílias reais embarcadas (*Plus Jakarta Sans*, *Quicksand*, *Space Mono*, *Fredoka*, *Playfair Display*).
  * `SolisTheme`: `SolisStylePalette` + `LocalSolisPalette` com `ColorScheme` e `Typography` totalmente memoizados via `remember`.
  * `SolisWallpapers`: decodifica os `.webp` fora da UI thread em `RGB_565` (50% menos RAM em tela cheia) e `inSampleSize = 4` (`270×600`, ~324 KB) para miniaturas do Solis Studio, com `importCustomWallpaperFromUri()` para fotos da galeria.
  * `AppIconImage` & `ExternalIconPackManager`: `StyledAppIcon` implementa os 8 estilos visuais do Solis + suporte a pacotes de ícones externos da Play Store via `appfilter.xml` (descoberta automática e rasterização `96×96` off-thread).

### `:feature:launcher` (Android Library + Compose + ViewModel)
* **Responsabilidade:** Experiência minimalista one-hand da tela inicial e o **Solis Studio**.
* **Principais arquivos:**
  * `LauncherUiState` & `LauncherViewModel`: pré-computa fora da UI thread (`flowOn(Dispatchers.Default)`) a lista plana tipada `homeEntries: List<HomeListEntry>` (incluindo `SolisHeader` + `SolisEntry` no fim da lista), `buildAlphabetIndex` com `★` inicial e `☀` (`SOLIS_SUN`) final, ranking de busca sem acento ponderado por frequência de uso (`rankSearchResults`) e avaliação aritmética segura (`CalculatorEvaluator`); invalida `AppIconCache` automaticamente em eventos de atualização de pacote.
  * `AlphabetRail`: implementada como um **único nó `Spacer` (`40.dp` de faixa de toque precisa + filtro vertical na *thumb zone*) + `Modifier.drawWithCache`** acelerado por hardware (`computeThumbZoneSpan`: teto confortável de `92.dp`, margem inferior de `28.dp`, ~62% da altura, centro em 58%, `minSlot = 17.5.dp`), com `SOLIS_SUN` (`☀`) desenhado nativamente no Canvas, loop único `withFrameNanos`, intensidade de onda e tamanho da fonte configuráveis, abertura vertical das letras vizinhas, anel de foco luminoso, háptica configurável respeitando o sistema e `AlphabetPreviewBubble` opcional.
  * `LauncherScreen`:
    * **Lista única contínua (`mainListState`) com ancoragem central e retorno suave ao topo `(0, 0)`:** renderiza `state.homeEntries` por `key` e `contentType`; ao voltar para os Favoritos (Back/Home/Busca), garante reset suave para `(index = 0, offset = 0)` com `Crossfade` rápido (`180 ms`) entre Home e Busca Universal (calculadora com cópia em 1 toque + atalhos Google/Play Store).
    * **Widgets integrados em `SolisClockHeader`:** relógio reativo via `ACTION_TIME_TICK` (sem *drift* em Doze), formatação sensível ao locale/24h, Clima (atualizado no `ON_RESUME` respeitando cache de 45 min) e Próximo Alarme com fallback silencioso.
    * **Gesto elástico limpo *stretch-and-release*:** atualiza `visualStretchPx` diretamente 1:1 no arrasto e rebate com uma única mola ao soltar, lido exclusivamente em `Modifier.graphicsLayer` (0 recomposições).
    * `ModalBottomSheet` ao toque longo e seção dedicada **`☀ SOLIS`** no fim da lista A–Z.
  * `SolisSettingsScreen`: **Solis Studio** limpo com 4 abas diretas (**Estilos** com `HorizontalPager` em GPU, **Favoritos** com busca + 1-toque + reordenação `↑`/`↓`, **Visual** e **Ajustes**).

### `:app` (Android Application)
* **Responsabilidade:** Integração com o Android OS.
* **Principais arquivos:**
  * `AndroidManifest.xml`: `<queries>` para `CATEGORY_LAUNCHER`, `MainActivity` com `CATEGORY_HOME` + `CATEGORY_DEFAULT` e ícone adaptativo `@mipmap/ic_launcher` (com camada `<monochrome>`).
  * `MainActivity`: aplica `SolisTheme(uiState.preferences)`, controla dinamicamente `isAppearanceLightStatusBars` / `isAppearanceLightNavigationBars`, trata `onNewIntent` (botão Home volta aos Favoritos fechando overlays) e intercepta `BackHandler` (fecha menu -> Studio -> Busca -> Lista A–Z -> permanece nos Favoritos).

---

## 2. Evolução Futura (Roadmap Modular)

* **`:core:database`** (Room): armazenamento estruturado para tarefas, lembretes e alarmes.
* **`:feature:tasks`**: lista rápida de tarefas exibida logo abaixo do `SolisClockHeader` ou em painel lateral.
* **`:feature:alarm`**: despertador com `AlarmManager.setAlarmClock()`, `USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM` e `FullScreenIntent`.
