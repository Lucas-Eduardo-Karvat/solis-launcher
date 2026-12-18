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
  * `StyleModels`: define `LauncherStylePreset` (8 suites Niagara-inspired), `WallpaperStyle` (7 wallpapers `.webp` + sistema transparente), `LauncherFont` (5 fontes), `IconVisualStyle` (7 estilos Anycons: `LAWN_LINE`, `NIAGARA_DOTS`, `SOFT_STICKER`, `PASTEL_TONAL`, `FROSTED_GLASS`, `ORIGINAL`, `HIDDEN`), `ListDensity`, `ListAlignment`, `TextSizeScale` e `IconSizeScale`.
  * `LauncherPreferences`: estado completo de personalização (com `alphabetAlwaysVisible = false`, `showSearchIcon = false` e `homeFavoritesOnly = false` por padrão).

### `:core:data` (Android Library)
* **Responsabilidade:** Acesso a dados do sistema Android e persistência local.
* **Principais arquivos:**
  * `InstalledAppsDataSource`: consulta `PackageManager`, ordena com `Collator`, mantém cache em memória de ícones (`ConcurrentHashMap`) e expõe `launchApp`, `openAppInfo` e `requestUninstall`.
  * `PackageChangeMonitor`: `BroadcastReceiver` reativo (`callbackFlow`) para `ACTION_PACKAGE_ADDED`, `REMOVED`, `CHANGED` e `REPLACED`.
  * `PreferencesDataSource`: persistência reativa com **Jetpack Preferences DataStore**, incluindo `applyStylePreset()` atômico, migração automática de chaves legadas, `setHomeFavoritesOnly()` e `resetCustomizationToDefaults()`.
  * `AppRepository`: fachada única consumida pelas features.

### `:core:ui` (Android Library + Jetpack Compose)
* **Responsabilidade:** Motor visual de nível estúdio (wallpapers em alta resolução `.webp`, catálogo vetorial `Lawnicons`, fontes embarcadas e paletas adaptativas).
* **Principais arquivos:**
  * `res/drawable-nodpi/wp_*.webp`: 7 wallpapers exclusivos em `1080x2400` WebP (colocados em `drawable-nodpi` para evitar upscaling de densidade e manter baixo consumo de RAM).
  * `res/drawable/ic_lawn_*.xml`: 106 ícones vetoriais convertidos do projeto open-source **Lawnicons** (Apache 2.0) + `ic_lawn_generic_app.xml`.
  * `LawniconsCatalog`: mapeia 120+ pacotes populares (apps Google/Android e apps brasileiros) e aplica fallback universal por categoria (`camera`, `clock`, `calendar`, `chat`, `bank`, `maps`, `music`, `video`, `files`, etc.).
  * `res/font/*.ttf`: 5 famílias reais embarcadas (*Plus Jakarta Sans*, *Quicksand*, *Space Mono*, *Fredoka*, *Playfair Display*).
  * `SolisTheme`: `SolisStylePalette` + `LocalSolisPalette` (incluindo `iconLineTint` dedicado por estilo).
  * `SolisWallpapers`: renderiza os `.webp` com `ContentScale.Crop` e *scrim* calibrado de legibilidade.
  * `AppIconImage`: `StyledAppIcon` implementa os 7 estilos Niagara Anycons com extração de cor dominante vibrante do app (`extractVibrantAccent`) para *Minimal Dots* e *Sticker Suave*.

### `:feature:launcher` (Android Library + Compose + ViewModel)
* **Responsabilidade:** Experiência da tela inicial estilo Niagara e o **Solis Studio**.
* **Principais arquivos:**
  * `LauncherUiState` & `LauncherViewModel`: combina apps instalados, favoritos, busca (incluindo *"Solis Launcher"*), overlays e preferências.
  * `AlphabetRail`: barra compacta e centralizada na borda da tela. Mantém o alvo de toque sempre montado e anima `graphicsLayer.alpha`, permitindo o modo oculto por padrão (`alphabetAlwaysVisible = false`).
  * `LauncherScreen`: lista principal com **gesto automático de puxar para cima para buscar** (via zona inferior `BottomSwipeUpSearchZone`, gesto no cabeçalho do relógio e `NestedScrollConnection.onPostScroll` no overscroll para cima) com abertura automática do teclado (`LocalSoftwareKeyboardController`), modo opcional `homeFavoritesOnly`, `ModalBottomSheet` ao toque longo e o item dedicado **"Solis Launcher"** no fim da lista.
  * `SolisSettingsScreen`: **Solis Studio** com cromo escuro neutro e 4 abas inferiores (**Estilos** com `HorizontalPager` de mockups realistas de smartphone + parallax, **Aparência** com galerias visuais de wallpapers/ícones/fontes, **Layout** e **Apps**).

### `:app` (Android Application)
* **Responsabilidade:** Integração com o Android OS.
* **Principais arquivos:**
  * `AndroidManifest.xml`: `<queries>` para `CATEGORY_LAUNCHER`, `MainActivity` com `CATEGORY_HOME` + `CATEGORY_DEFAULT` e ícone adaptativo `@mipmap/ic_launcher` (com camada `<monochrome>`).
  * `MainActivity`: aplica `SolisTheme(uiState.preferences)`, controla dinamicamente `isAppearanceLightStatusBars` / `isAppearanceLightNavigationBars`, trata `onNewIntent` (botão Home volta à tela inicial) e intercepta `BackHandler`.

---

## 2. Evolução Futura (Roadmap Modular)

* **`:core:database`** (Room): armazenamento estruturado para tarefas, lembretes e alarmes.
* **`:feature:tasks`**: lista rápida de tarefas exibida logo abaixo do `SolisClockHeader` ou em painel lateral.
* **`:feature:alarm`**: despertador com `AlarmManager.setAlarmClock()`, `USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM` e `FullScreenIntent`.
