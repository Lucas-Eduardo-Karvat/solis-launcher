# Solis Launcher

Um launcher Android minimalista, rápido e com visual profissional inspirado no **Niagara Launcher** — construído em **Kotlin + Jetpack Compose** com arquitetura multimódulo preparada para crescer no futuro (como módulos integrados de **Tarefas** e **Alarme**).

---

## Funcionalidades (v0.8.0 — Barra Alfabética `★ A–Z ☀`, Solis Studio Limpo & Gerenciador de Favoritos)

* **Tela Inicial Limpa Somente com Favoritos (Zero Botões de Busca):**
  * Ao abrir o launcher, aparecem apenas o **Relógio/Data**, widgets discretos e seus **apps Favoritos**.
  * Segurar no relógio ou na área vazia também abre o **Solis Studio** rapidamente.
* **Barra Alfabética `★` + `A–Z` + `☀` Customizável na *Thumb Zone*:**
  * Mantém o teto superior confortável (`92.dp`) e se estende um pouco mais para baixo (`~62%` da altura, centro em `58%`) com tipografia menor (`10.sp` padrão) e espaçamento arejado (`minSlot = 17.5.dp`) — zero letras amontoadas.
  * **Símbolo do Sol (`☀`) no final da lista:** atalho direto na ponta inferior do alfabeto para a seção **`☀ SOLIS`**, onde ficam os apps do ecossistema Solis (*Solis Launcher* e futuros apps Solis).
  * **Personalização completa do alfabeto:** lado (Esquerda/Direita), tamanho da letra (`Pequena / Média / Grande`), intensidade da onda (`Sem onda / Suave / Normal / Intensa`), sempre visível, bolha flutuante e vibração tátil.
  * **Onda gaussiana em `Canvas` único (120 FPS, zero recomposições)** + **ancoragem central da lista** para que os primeiros apps de qualquer letra caiam ao alcance do dedão.
* **Widgets Minimalistas Integrados (Clima & Próximo Alarme com Fallback Resiliente):**
  * Relógio sincronizado via `ACTION_TIME_TICK` (zero *drift* após Doze, zero polling), formatação de data e alarme sensíveis ao idioma/24h, e **Clima atual** (Open-Meteo + cache 45 min atualizado no `ON_RESUME`, sem acordar GPS) com fallback silencioso.
* **Pesquisa Elástica Limpa "Esticar e Soltar" (Área Centro-Esquerda):**
  * Puxe para baixo sobre o relógio e os apps favoritos para sentir apenas a animação elástica pura (*rubber-band*) — a busca + teclado abrem somente ao soltar no limite.
* **7 Wallpapers Exclusivos em Alta Resolução (`1080×2400` `.webp`) + Modo Transparente:**
  * Imagens otimizadas em `drawable-nodpi/` (~30–200 KB cada) com *scrim* calibrado para leitura perfeita em qualquer tema.
* **Motor de Ícones Niagara Anycons + Pacote Open-Source `Lawnicons` Embutido (Apache 2.0):**
  * **106 ícones vetoriais oficiais do `Lawnicons`** mapeando 120+ pacotes populares + fallbacks inteligentes por categoria.
  * **7 Estilos de Ícones:** **Linear Minimal**, **Minimal Dots**, **Sticker Suave**, **Cápsula Pastel**, **Vidro Fosco**, **Nativos** e **Apenas Texto**.
* **Solis Studio Repaginado (4 Abas Limpas e Intuitivas):**
  * Acesse deslizando até o **`☀`** no fim do alfabeto, na busca (*"Solis"*) ou segurando na tela inicial.
  * **Estilos:** carrossel limpo em slides (`HorizontalPager`) com prévia real de telefone para os **8 Estilos** (*Solar Horizon*, *Nordic Pine*, *Obsidian Dots*, *Alabaster Line*, *Prism Glass*, *Wanderlust*, *Atelier Noir* e *Niagara Classic*).
  * **Favoritos:** gerenciador instantâneo em **1 toque** — busca rápida, fixar/remover favoritos, reordenar ordem (`↑`/`↓`) e gerenciar apps ocultos.
  * **Visual:** wallpaper, estilo de ícones, fonte e tamanhos sem poluição visual.
  * **Ajustes:** toda a personalização da Barra Alfabética, Tela Inicial/Widgets e ações do sistema agrupadas de forma direta.
* **Arquitetura Ultra-Leve & Build Release R8 (`~2,5 MB`):**
  * `AlphabetRail` redesenhada em um **único `Canvas` acelerado por hardware** (`drawWithCache` + loop único `withFrameNanos`, zero recomposições durante o arrasto da onda).
  * Carregamento instantâneo de apps (sem carregar 200 ícones na abertura), cache `LruCache` assíncrono em `Dispatchers.IO` para ícones (`96×96`) e wallpapers (`RGB_565` + miniaturas 1/4 de resolução `324 KB` no Solis Studio).
  * Lista pré-computada em `Dispatchers.Default` com reciclagem por `contentType`, salto coalescido a 1 vez por frame e puxada elástica 100% na GPU (`graphicsLayer`).
  * Estabilidade Compose (`compose_stability.conf`) e APK **Release otimizado com R8 (`app-release.apk`, ~2,5 MB)** pronto para instalar em qualquer Android 8.0+.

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

### 2. Clonar, testar e compilar o APK otimizado (Release R8)
```bash
git clone https://github.com/Lucas-Eduardo-Karvat/solis-launcher.git
cd solis-launcher
./gradlew testDebugUnitTest assembleRelease
```
O APK **Release** otimizado com R8 (~2,5 MB, recomendado para celular real) ficará em:
```text
app/build/outputs/apk/release/app-release.apk
```

### 3. Testar no Emulador do PC (`SolisPixel`)
```bash
emulator -avd SolisPixel -gpu host &
adb wait-for-device
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell am start -n com.lucas.solis/.MainActivity
```

### 4. Instalar e receber atualizações automáticas no celular (estilo Play Store)

#### Opção recomendada: **Obtainium** + GitHub Releases (1 toque para atualizar)
Toda vez que uma nova tag `v*` é publicada neste repositório, o **GitHub Actions** compila automaticamente o APK **Release R8 assinado** (`~2,5 MB`) e publica na aba **Releases**.

1. Instale o app gratuito **Obtainium** no seu Android (disponível em [github.com/ImranR98/Obtainium/releases](https://github.com/ImranR98/Obtainium/releases)).
2. Abra o **Obtainium** → toque em **Adicionar App**.
3. Cole a URL deste repositório:
   ```text
   https://github.com/Lucas-Eduardo-Karvat/solis-launcher
   ```
4. Toque em **Adicionar** → **Instalar**.
5. Pronto! Sempre que sair uma nova versão, o Obtainium avisa no celular e você atualiza com 1 toque (mantendo seus favoritos e configurações).

*(Nota: se você instalou anteriormente uma versão assinada com a chave `debug` local, desinstale-a apenas **esta primeira vez** antes de instalar pela Release oficial assinada do GitHub; a partir daí todas as atualizações futuras entram por cima automaticamente.)*

#### Instalação manual
* **Via cabo USB (ADB):** ative **Depuração USB** e rode `adb install -r app/build/outputs/apk/release/app-release.apk`.
* **Download direto:** baixe o arquivo `SolisLauncher-v*.apk` mais recente na aba **Releases** deste repositório pelo navegador do celular.

### 5. Definir como Launcher padrão
1. Deslize na borda lateral até o ícone **`☀`** (no fim do alfabeto) e toque em **Solis Launcher** (ou segure na tela inicial).
2. Vá até a aba **Ajustes** > **Definir como Launcher Padrão** > escolha **Solis Launcher**.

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
