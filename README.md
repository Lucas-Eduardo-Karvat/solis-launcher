# Solis Launcher

Um launcher Android minimalista, rápido e altamente personalizável, inspirado no **Niagara Launcher** — construído em **Kotlin + Jetpack Compose** com arquitetura multimódulo preparada para crescer no futuro (como módulos integrados de **Tarefas** e **Alarme**).

---

## Funcionalidades (v0.2.0)

* **6 Estilos Completos (Wallpaper + Fonte + Ícones + Paleta próprios):**
  * **Solis Forest (Natureza):** montanhas e sol dourado em vetor, fonte *Quicksand* e ícones em cápsula orgânica.
  * **Obsidian Ink (Minimalista P&B):** preto puro AMOLED, fonte *Space Mono* e ícones monocromáticos em alto contraste.
  * **Solis Pop (Colorido):** degradê aurora vibrante, fonte *Plus Jakarta Sans* e ícones coloridos estilo pop.
  * **Toon HQ (Cartunesco):** céu ilustrado com nuvens, sol e colinas em estilo HQ, fonte *Fredoka* e ícones estilo *sticker* com borda preta e sombra dura.
  * **Editorial Luxe (Sofisticado):** fundo noir acetinado com arcos dourados, tipografia *Playfair Display* (serif) e ícones monocromáticos champagne.
  * **Clássico Transparente:** exibe o papel de parede original do seu Android com ícones nativos.
* **Customização Livre (Misture como quiser):**
  * Acesse o item **"Solis Launcher"** no final da lista de apps (ou buscando por *"Solis"*) para abrir a tela completa de configurações.
  * Escolha separadamente **wallpaper**, **estilo de ícones** (incluindo modo *Sem ícones*), **5 fontes embarcadas (`.ttf`)**, **tamanho de texto e ícones**, **alinhamento** (esquerda ou centralizado), **espaçamento**, **relógio (12h/24h)** e **apps favoritos/ocultos**.
* **Barra Alfabética A–Z Compacta e Oculta por Padrão:**
  * Letras agrupadas e centralizadas na zona do polegar (sem esticar pela tela toda).
  * **Oculta por padrão:** deslize o dedo na borda lateral para revelar a barra + bolha flutuante com feedback tátil, ou ative *"Alfabeto sempre visível"* nas configurações (Direita ou Esquerda).
* **Busca Rápida + Gesto de Puxar para Baixo:**
  * Toque na lupa no topo (opcional nas configurações) ou **puxe a lista para baixo** estando no topo para abrir a busca instantânea. Ao restar 1 resultado, pressionar *Ir/Enter* abre direto.
* **Menu de Contexto (Toque Longo):** favoritar/desfavoritar, ocultar/exibir, informações do app e desinstalar.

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
* **Via cabo USB (ADB):**
  1. Ative **Opções do desenvolvedor** > **Depuração USB** no celular.
  2. Rode `adb install -r app/build/outputs/apk/debug/app-debug.apk`.
* **Sem cabo:** copie `app/build/outputs/apk/debug/app-debug.apk` para o celular e instale pelo gerenciador de arquivos.

### 5. Definir como Launcher padrão
1. Role até o final da lista de apps e toque em **Solis Launcher** (ícone do Sol).
2. Role até a seção **Sistema** e toque em **Definir como Launcher padrão** > escolha **Solis Launcher**.

---

## Arquitetura do Projeto

```text
:app                 -> Ponto de entrada (MainActivity como CATEGORY_HOME, ícone adaptativo, status bar dinâmica)
:feature:launcher    -> Home estilo Niagara, barra A-Z compacta, busca com gesto pull-down e SolisSettingsScreen
:core:ui             -> 6 wallpapers vetoriais, 5 fontes .ttf, 7 estilos de ícones, paletas dinâmicas e relógio
:core:data           -> PackageManager, BroadcastReceiver de pacotes e Preferences DataStore
:core:model          -> Modelos de domínio puros em Kotlin (AppInfo, StyleModels, LauncherPreferences)
```

Para detalhes técnicos completos de cada módulo e do roadmap futuro (`:feature:tasks` e `:feature:alarm`), consulte [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
