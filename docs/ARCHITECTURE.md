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
  * `StyleModels`: define `LauncherStylePreset` (8 suites Niagara-inspired), `WallpaperStyle` (7 wallpapers `.webp` + sistema transparente), `LauncherFont` (5 fontes), `IconVisualStyle` (7 estilos Anycons: `LAWN_LINE`, `NIAGARA_DOTS`, `SOFT_STICKER`, `PASTEL_TONAL`, `FROSTED_GLASS`, `ORIGINAL`, `HIDDEN`), `AlphabetFontSize`, `AlphabetWaveIntensity`, `ListDensity`, `ListAlignment`, `TextSizeScale` e `IconSizeScale`.
  * `HomeWidgetModels`: define `NextAlarmInfo`, `WeatherInfo`, `WeatherConditionType` e `HomeWidgetSnapshot`.
  * `LauncherPreferences`: estado completo de personalização (incluindo customização da barra alfabética: tamanho da letra, intensidade da onda, bolha flutuante e vibração).

### `:core:data` (Android Library)
* **Responsabilidade:** Acesso a dados do sistema Android e persistência local.
* **Principais arquivos:**
  * `InstalledAppsDataSource`: consulta `PackageManager` em `Dispatchers.IO` carregando apenas metadados/labels na inicialização (`< 40ms` para 200+ apps, sem reter centenas de `Drawable`s pesados), ordena com `Collator` e expõe `launchApp`, `openAppInfo` e `requestUninstall`.
  * `PackageChangeMonitor`: `BroadcastReceiver` reativo (`callbackFlow`) para `ACTION_PACKAGE_ADDED`, `REMOVED`, `CHANGED` e `REPLACED`.
  * `PreferencesDataSource`: persistência reativa com **Jetpack Preferences DataStore**, incluindo `applyStylePreset()` atômico, migração automática de chaves legadas e `resetCustomizationToDefaults()`.
  * `NextAlarmDataSource`: observa o próximo alarme do sistema via `AlarmManager.nextAlarmClock` + `ACTION_NEXT_ALARM_CLOCK_CHANGED` (zero permissões extras, zero polling) e abre o app de relógio no toque.
  * `WeatherDataSource`: cliente leve Open-Meteo (sem chave de API) usando apenas `ACCESS_COARSE_LOCATION` opcional + `getLastKnownLocation` (zero ativação de GPS) com cache de 45 minutos e fallback silencioso `null`.
  * `AppRepository`: fachada única consumida pelas features.

### `:core:ui` (Android Library + Jetpack Compose)
* **Responsabilidade:** Motor visual de nível estúdio (wallpapers em alta resolução `.webp`, catálogo vetorial `Lawnicons`, fontes embarcadas e paletas adaptativas).
* **Principais arquivos:**
  * `res/drawable-nodpi/wp_*.webp`: 7 wallpapers exclusivos em `1080x2400` WebP (colocados em `drawable-nodpi` para evitar upscaling de densidade e manter baixo consumo de RAM).
  * `res/drawable/ic_lawn_*.xml`: 106 ícones vetoriais convertidos do projeto open-source **Lawnicons** (Apache 2.0) + `ic_lawn_generic_app.xml`.
  * `LawniconsCatalog`: mapeia 120+ pacotes populares com cache `ConcurrentHashMap` (`O(1)` no scroll) e fallback universal por categoria (`camera`, `clock`, `calendar`, `chat`, `bank`, `maps`, `music`, `video`, `files`, `settings`, etc.).
  * `AppIconCache`: cache global limitado em `LruCache` (`8 MB`, bitmaps `96×96`) + `ConcurrentHashMap` de acentos vibrantes, carregando e rasterizando ícones exclusivamente em `Dispatchers.IO` (zero `PackageManager` IPC ou `toBitmap()` na UI thread).
  * `res/font/*.ttf`: 5 famílias reais embarcadas (*Plus Jakarta Sans*, *Quicksand*, *Space Mono*, *Fredoka*, *Playfair Display*).
  * `SolisTheme`: `SolisStylePalette` + `LocalSolisPalette` com `ColorScheme` e `Typography` totalmente memoizados via `remember`.
  * `SolisWallpapers`: decodifica os `.webp` fora da UI thread em `RGB_565` (50% menos RAM em tela cheia) e `inSampleSize = 4` (`270×600`, ~324 KB) para miniaturas do Solis Studio, com `scrimBrush` memoizado.
  * `AppIconImage`: `StyledAppIcon` implementa os 7 estilos Niagara Anycons com desenho vetorial único em `LAWN_LINE` e consumo assíncrono do `AppIconCache`.

### `:feature:launcher` (Android Library + Compose + ViewModel)
* **Responsabilidade:** Experiência Niagara-first da tela inicial e o **Solis Studio**.
* **Principais arquivos:**
  * `LauncherUiState` & `LauncherViewModel`: pré-computa fora da UI thread (`flowOn(Dispatchers.Default)`) a lista plana tipada `homeEntries: List<HomeListEntry>` (incluindo `SolisHeader` + `SolisEntry` no fim da lista) e `buildAlphabetIndex(visibleApps, favoritesCount, showClock)` com `★` inicial e `☀` (`SOLIS_SUN`) final; invalida `AppIconCache` automaticamente em eventos de atualização de pacote.
  * `AlphabetRail`: implementada como um **único nó `Spacer` + `Modifier.drawWithCache`** acelerado por hardware na *thumb zone* assimétrica (`computeThumbZoneSpan`: teto confortável de `92.dp`, margem inferior de `28.dp`, ~62% da altura, centro em 58%, `minSlot = 17.5.dp` sem amontoamento), com `SOLIS_SUN` (`☀`) desenhado nativamente no Canvas, loop único `withFrameNanos`, intensidade de onda e tamanho da fonte configuráveis, abertura vertical das letras vizinhas, anel de foco luminoso, háptica configurável respeitando o sistema e `AlphabetPreviewBubble` opcional.
  * `LauncherScreen`:
    * **Lista única contínua (`mainListState`) com ancoragem central:** renderiza `state.homeEntries` por `key` e `contentType`; ao selecionar uma letra (ou `☀`), ancora a seção no centro vertical (`computeCenteredAnchorOffsetPx` = `-36%` da viewport) com `contentPadding` inferior dinâmico (`44%`).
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
