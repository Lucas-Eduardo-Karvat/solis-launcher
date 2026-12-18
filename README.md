# Solis Launcher

Um launcher Android minimalista, rápido e com visual de nível profissional, inspirado no **Niagara Launcher** — construído em **Kotlin + Jetpack Compose** com arquitetura multimódulo preparada para crescer no futuro (como módulos integrados de **Tarefas** e **Alarme**).

---

## Funcionalidades (v0.3.0)

* **Solis Studio — App de Personalização Profissional com Prévia em Slides:**
  * Acesse o item **"Solis Launcher"** no final da lista de apps (ou buscando por *"Solis"*) para abrir o **Solis Studio**, organizado em 4 abas: **Estilos**, **Aparência**, **Layout** e **Apps**.
  * **Carrossel de Slides com Mockup Realista (`HorizontalPager`):** deslize horizontalmente pelos 8 estilos para ver em tempo real um celular em miniatura mostrando o wallpaper, relógio na fonte real e seus próprios apps estilizados antes de aplicar.
* **8 Estilos Artísticos Completos (Wallpaper + Fonte `.ttf` + Glifos Adaptativos + Paleta):**
  * **Solar Horizon (Assinatura):** crepúsculo índigo com eclipse dourado no horizonte, ícones em *Vidro Fosco* e fonte *Plus Jakarta Sans*.
  * **Nordic Pine (Natureza):** vale alpino enevoado em camadas sálvia, fonte *Quicksand* e glifos monocromáticos sálvia.
  * **Obsidian Mono (Minimal Escuro):** preto puro OLED com matriz de pontos estilo hardware minimalista, fonte *Space Mono* e glifos brancos puros.
  * **Alabaster Ink (Minimal Claro / E-Ink):** papel marfim fosco com tipografia e glifos em tinta preta editorial.
  * **Prism Silk (Colorido):** ondas de seda cromática sob véu escuro e glifos *Pastel Neon*.
  * **Pop Brutal (Pop-Art & Toon):** neo-brutalismo editorial em papel manteiga com meio-tom, fonte *Fredoka* e ícones estilo *Tecla Pop 3D*.
  * **Atelier Noir (Sofisticado):** ônix acetinado com detalhes de alta relojoaria, fonte serifada *Playfair Display* e glifos *Champagne Dourado*.
  * **Solis Transparente (Sistema):** exibe o papel de parede original do seu Android com ícones nativos.
* **Motor de Ícones Monocromáticos Adaptativos (Android 13+):**
  * Extrai automaticamente o glifo vetorial `AdaptiveIconDrawable.monochrome` dos apps do sistema e de terceiros (com fallback duotone inteligente para apps legados), garantindo harmonia visual real em cada tema.
* **Customização Livre (Aba Aparência):** galerias visuais horizontais para misturar **8 wallpapers**, **9 estilos de ícones** (incluindo modo *Apenas Texto*), **5 fontes `.ttf` embarcadas** e **escalas de texto/ícones**.
* **Barra Alfabética A–Z Compacta e Oculta por Padrão:** letras agrupadas na zona do polegar, invisível quando ociosa (deslize na borda lateral para revelar) ou sempre visível nas configurações (Direita ou Esquerda).
* **Busca Rápida + Gesto Pull-Down + Bottom Sheet Moderno:** puxe a lista para baixo estando no topo para buscar, e pressione e segure qualquer app para abrir o `ModalBottomSheet` de ações (Favoritar, Ocultar, Informações e Desinstalar).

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

## Arquitetura do Projeto

```text
:app                 -> MainActivity (CATEGORY_HOME, onNewIntent, status bar adaptativa, ícone adaptativo + monochrome)
:feature:launcher    -> Home estilo Niagara, ModalBottomSheet, barra A-Z compacta e Solis Studio (HorizontalPager slides)
:core:ui             -> 8 wallpapers vetoriais/shader, 5 fontes .ttf, motor de glifos adaptativos (9 estilos) e paletas
:core:data           -> PackageManager, BroadcastReceiver de pacotes e Preferences DataStore
:core:model          -> Modelos de domínio puros em Kotlin (AppInfo, StyleModels, LauncherPreferences)
```

Para detalhes técnicos completos de cada módulo e do roadmap futuro (`:feature:tasks` e `:feature:alarm`), consulte [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
