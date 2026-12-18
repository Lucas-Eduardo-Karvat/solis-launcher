# Solis Launcher

Um launcher Android minimalista, rápido e com visual profissional inspirado no **Niagara Launcher** — construído em **Kotlin + Jetpack Compose** com arquitetura multimódulo preparada para crescer no futuro (como módulos integrados de **Tarefas** e **Alarme**).

---

## Funcionalidades (v0.4.0)

* **7 Wallpapers Exclusivos em Alta Resolução (`1080x2400` `.webp`) + Modo Transparente:**
  * Imagens otimizadas em `drawable-nodpi/` (~30–200 KB cada) com *scrim* calibrado para leitura perfeita em qualquer tema.
* **Motor de Ícones Niagara Anycons + Pacote Open-Source `Lawnicons` Embutido (Apache 2.0):**
  * **106 ícones vetoriais oficiais do `Lawnicons`** mapeando 120+ pacotes populares (apps do sistema Android/Google, WhatsApp, Instagram, Spotify, YouTube, Nubank, Inter, Itaú, Mercado Livre, iFood, Uber, etc.) + **fallbacks inteligentes por categoria**, garantindo 100% de cobertura vetorial uniforme.
  * **7 Estilos de Ícones:** **Linear Minimal** (traço vetorial puro sem caixa/borda), **Minimal Dots** (bolinhas luminosas estilo *Niagara Dots*), **Sticker Suave** (adesivos recortados estilo *Niagara Sticker*), **Cápsula Pastel**, **Vidro Fosco**, **Nativos** e **Apenas Texto**.
* **Solis Studio — App de Personalização com Carrossel de Slides (`HorizontalPager`):**
  * Acesse o item **"Solis Launcher"** no final da lista de apps (ou buscando por *"Solis"*) para abrir o **Solis Studio** com 4 abas (**Estilos**, **Aparência**, **Layout** e **Apps**).
  * **8 Estilos Completos em Slides Interativos:** **Solar Horizon**, **Nordic Pine**, **Obsidian Dots**, **Alabaster Line**, **Prism Glass**, **Wanderlust**, **Atelier Noir** e **Niagara Classic**.
* **Puxar para Cima Abre a Pesquisa e o Teclado Automaticamente:**
  * Deslize para cima na zona inferior (*"^ Buscar"*), no cabeçalho do relógio ou no fim da lista (ou em qualquer ponto no **Modo Home Niagara — Só Favoritos**) para abrir a barra de busca com o teclado pronto para digitar.
* **Barra Alfabética A–Z Compacta e Oculta por Padrão:** letras agrupadas na zona do polegar, invisível quando ociosa (deslize na borda lateral para revelar) ou sempre visível nas configurações (Direita ou Esquerda).
* **Menu de Contexto Moderno (`ModalBottomSheet`):** pressione e segure qualquer app para Favoritar, Ocultar, ver Informações ou Desinstalar.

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
1. Role até o final da lista de apps e toque em **Solis Launcher**.
2. Vá até a aba **Apps** > **Definir como Launcher Padrão** > escolha **Solis Launcher**.

---

## Arquitetura & Licenças

```text
:app                 -> MainActivity (CATEGORY_HOME, onNewIntent, status bar adaptativa, ícone adaptativo + monochrome)
:feature:launcher    -> Home estilo Niagara, swipe-up-to-search, ModalBottomSheet, barra A-Z e Solis Studio (slides)
:core:ui             -> 7 wallpapers 1080x2400 WebP, 106 vetores Lawnicons + LawniconsCatalog, 5 fontes .ttf e Anycons
:core:data           -> PackageManager, BroadcastReceiver de pacotes e Preferences DataStore
:core:model          -> Modelos de domínio puros em Kotlin (AppInfo, StyleModels, LauncherPreferences)
```

Consulte [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) para detalhes técnicos e [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) para atribuições open-source (Lawnicons Apache 2.0 e Google Fonts OFL).
