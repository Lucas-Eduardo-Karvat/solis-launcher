# Solis Launcher

Um launcher Android minimalista, rápido e com visual profissional inspirado no **Niagara Launcher** — construído em **Kotlin + Jetpack Compose** com arquitetura multimódulo preparada para crescer no futuro (como módulos integrados de **Tarefas** e **Alarme**).

---

## Funcionalidades (v0.5.1)

* **Tela Inicial Limpa Somente com Favoritos (Zero Botões de Busca):**
  * Ao abrir o launcher, aparecem apenas o **Relógio/Data** e seus **apps Favoritos** (sem botão de busca poluindo a tela).
  * Segurar no relógio ou na área vazia também abre o **Solis Studio** rapidamente.
* **Barra Alfabética `★` + `A–Z` Ampla, Vertical e Oculta por Padrão:**
  * Faixa lateral generosa de **`80.dp` por toda a altura útil da tela** (direita por padrão, configurável) com resposta instantânea ao toque (zero atraso de arrasto) e cápsula visual mais larga (`46.dp`) que percorre a vertical da tela conforme necessário.
  * A bolha de prévia acompanha suavemente a altura do dedo enquanto você desliza pelas letras; soltar mantém a lista A–Z aberta na letra escolhida e deslizar até a **`★`** (ou apertar Voltar / Home) retorna aos **Favoritos**.
* **Pesquisa Elástica "Esticar e Soltar" (Área Centro-Esquerda):**
  * Puxe para baixo sobre os nomes/ícones dos apps favoritos (excluindo a faixa alfabética lateral) para sentir a resistência elástica progressiva (*rubber-band*) com cabo de tensão no topo e cápsula animada (**`"Puxe para buscar"`** → **`"Solte para buscar"`** com feedback tátil).
  * A busca + teclado só abrem quando você **solta o dedo após esticar até o final**; se soltar antes ou voltar para cima, a tela retorna com efeito de mola elástica sem abrir a busca.
* **7 Wallpapers Exclusivos em Alta Resolução (`1080×2400` `.webp`) + Modo Transparente:**
  * Imagens otimizadas em `drawable-nodpi/` (~30–200 KB cada) com *scrim* calibrado para leitura perfeita em qualquer tema.
* **Motor de Ícones Niagara Anycons + Pacote Open-Source `Lawnicons` Embutido (Apache 2.0):**
  * **106 ícones vetoriais oficiais do `Lawnicons`** mapeando 120+ pacotes populares + fallbacks inteligentes por categoria.
  * **7 Estilos de Ícones:** **Linear Minimal** (traço puro sem borda), **Minimal Dots**, **Sticker Suave**, **Cápsula Pastel**, **Vidro Fosco**, **Nativos** e **Apenas Texto**.
* **Solis Studio — App de Personalização com Carrossel de Slides (`HorizontalPager`):**
  * Acesse pelo item **"Solis Launcher"** no fim da lista A–Z, na busca (*"Solis"*) ou segurando na tela inicial.
  * **8 Estilos Completos em Slides Interativos:** **Solar Horizon**, **Nordic Pine**, **Obsidian Dots**, **Alabaster Line**, **Prism Glass**, **Wanderlust**, **Atelier Noir** e **Niagara Classic**.
* **Menu de Contexto Moderno (`ModalBottomSheet`):** segure em qualquer app para Favoritar, Ocultar, ver Informações ou Desinstalar.

---

## Passo a passo para compilar e testar

### 1. Pré-requisitos
* **JDK 17**
* **Android SDK** (`compileSdk 35`, `build-tools 35.0.0`, `platform-tools`)
* *(Opcional)* **Android Studio** ou **Android Emulator** (`SolisPixel`)

Na máquina Linux com JDK 17 e SDK em `~/Android`:
```bash
export JAVA_HOME="$HOME/Android/jdk-17"
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
```

### 2. Clonar, testar e compilar o APK
```bash
git clone https://github.com/Lucas-Eduardo-Karvat/solis-launcher.git
cd solis-launcher
./gradlew testDebugUnitTest assembleDebug
```
O APK gerado ficará em:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### 3. Testar no Emulador do PC (`SolisPixel`)
```bash
emulator -avd SolisPixel -gpu host &
adb wait-for-device
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.lucas.solis/.MainActivity
```

### 4. Instalar no celular Android
* **Via cabo USB (ADB):** ative **Depuração USB** e rode `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
* **Sem cabo:** copie `app/build/outputs/apk/debug/app-debug.apk` para o celular e instale pelo gerenciador de arquivos.

### 5. Definir como Launcher padrão
1. Deslize na borda lateral para abrir a lista, role até o final e toque em **Solis Launcher** (ou segure na tela inicial).
2. Vá até a aba **Apps** > **Definir como Launcher Padrão** > escolha **Solis Launcher**.

---

## Arquitetura & Licenças

```text
:app                 -> MainActivity (CATEGORY_HOME, onNewIntent, BackHandler, status bar adaptativa)
:feature:launcher    -> Home de Favoritos, ★ + A-Z rail, pull-down elástico, ModalBottomSheet e Solis Studio
:core:ui             -> 7 wallpapers 1080x2400 WebP, 106 vetores Lawnicons + LawniconsCatalog, 5 fontes .ttf e Anycons
:core:data           -> PackageManager, BroadcastReceiver de pacotes e Preferences DataStore
:core:model          -> Modelos de domínio puros em Kotlin (AppInfo, StyleModels, LauncherPreferences)
```

Consulte [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) para detalhes técnicos e [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) para atribuições open-source (Lawnicons Apache 2.0 e Google Fonts OFL).
