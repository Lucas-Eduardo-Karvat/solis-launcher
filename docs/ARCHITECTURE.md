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
  * `StyleModels`: define `LauncherStylePreset` (8 suites completas com categoria e descrição), `WallpaperStyle` (8 fundos), `LauncherFont` (5 fontes com `shortName` e `styleHint`), `IconVisualStyle` (9 estilos), `ListDensity`, `ListAlignment`, `TextSizeScale` e `IconSizeScale`.
  * `LauncherPreferences`: estado completo de personalização (com `alphabetAlwaysVisible = false` por padrão).

### `:core:data` (Android Library)
* **Responsabilidade:** Acesso a dados do sistema Android e persistência local.
* **Principais arquivos:**
  * `InstalledAppsDataSource`: consulta `PackageManager`, ordena com `Collator`, mantém cache em memória de ícones (`ConcurrentHashMap`) e expõe `launchApp`, `openAppInfo` e `requestUninstall`.
  * `PackageChangeMonitor`: `BroadcastReceiver` reativo (`callbackFlow`) para `ACTION_PACKAGE_ADDED`, `REMOVED`, `CHANGED` e `REPLACED`.
  * `PreferencesDataSource`: persistência reativa com **Jetpack Preferences DataStore**, incluindo `applyStylePreset()` atômico, setters granulares e `resetCustomizationToDefaults()`.
  * `AppRepository`: fachada única consumida pelas features.

### `:core:ui` (Android Library + Jetpack Compose)
* **Responsabilidade:** Motor visual de nível estúdio (wallpapers vetoriais/shader, fontes embarcadas, motor de glifos monocromáticos e paletas adaptativas).
* **Principais arquivos:**
  * `res/font/*.ttf`: 5 famílias reais embarcadas (*Plus Jakarta Sans*, *Quicksand*, *Space Mono*, *Fredoka*, *Playfair Display*).
  * `res/drawable/ic_solis_sun.xml`: marca vetorial do Solis Launcher.
  * `SolisFonts`: mapeia `LauncherFont` para `FontFamily`.
  * `SolisTheme`: `SolisStylePalette` + `LocalSolisPalette`, garantindo alto contraste automático entre temas claros (*Alabaster Ink*, *Pop Brutal*) e escuros (*Solar Horizon*, *Nordic Pine*, *Obsidian Mono*, *Prism Silk*, *Atelier Noir*).
  * `SolisWallpapers`: `SolisWallpaperBackground` e `WallpaperMiniPreview` em Compose `Canvas` para os 8 estilos.
  * `AppIconImage`: `StyledAppIcon` extrai `AdaptiveIconDrawable.monochrome` no Android 13+ (cortando a margem externa de 18% para preenchimento proporcional) e aplica tint vetorial puro (`BlendMode.SrcIn`), com fallback duotone `ColorMatrix` para ícones legados.
  * `SolisClockHeader`: relógio 12h/24h e data sincronizados à virada de minuto.

### `:feature:launcher` (Android Library + Compose + ViewModel)
* **Responsabilidade:** Experiência da tela inicial estilo Niagara e o **Solis Studio**.
* **Principais arquivos:**
  * `LauncherUiState` & `LauncherViewModel`: combina apps instalados, favoritos, busca (incluindo *"Solis Launcher"*), overlays e preferências. `buildAlphabetIndex()` calcula o offset exato na `LazyColumn`.
  * `AlphabetRail`: barra compacta e centralizada na borda da tela. Mantém o alvo de toque sempre montado e anima apenas `graphicsLayer.alpha`, permitindo o modo oculto por padrão (`alphabetAlwaysVisible = false`).
  * `LauncherScreen`: lista principal com gesto `NestedScrollConnection` (puxar para baixo no topo abre a busca), `ModalBottomSheet` moderno ao toque longo e o item dedicado **"Solis Launcher"** no final da lista.
  * `SolisSettingsScreen`: **Solis Studio** com cromo escuro neutro independente do tema da Home e 4 abas inferiores (**Estilos** com `HorizontalPager` de mockups realistas de smartphone + parallax, **Aparência** com galerias visuais de wallpapers/ícones/fontes, **Layout** e **Apps**).

### `:app` (Android Application)
* **Responsabilidade:** Integração com o Android OS.
* **Principais arquivos:**
  * `AndroidManifest.xml`: `<queries>` para `CATEGORY_LAUNCHER`, `MainActivity` com `CATEGORY_HOME` + `CATEGORY_DEFAULT` e ícone adaptativo `@mipmap/ic_launcher` (com camada `<monochrome>`).
  * `themes.xml`: `windowShowWallpaper="true"` e fundo transparente.
  * `MainActivity`: aplica `SolisTheme(uiState.preferences)`, controla dinamicamente `isAppearanceLightStatusBars` / `isAppearanceLightNavigationBars` (mantendo ícones claros dentro do Solis Studio escuro e adaptativos na Home), trata `onNewIntent` (botão Home volta à tela inicial) e intercepta `BackHandler`.

---

## 2. Evolução Futura (Roadmap Modular)

* **`:core:database`** (Room): armazenamento estruturado para tarefas, lembretes e alarmes.
* **`:feature:tasks`**: lista rápida de tarefas exibida logo abaixo do `SolisClockHeader` ou em painel lateral.
* **`:feature:alarm`**: despertador com `AlarmManager.setAlarmClock()`, `USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM` e `FullScreenIntent`.
