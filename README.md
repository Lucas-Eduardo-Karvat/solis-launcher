# Solis Launcher

Um launcher Android minimalista, rápido e com visual profissional inspirado no **Niagara Launcher** — construído em **Kotlin + Jetpack Compose** com arquitetura multimódulo preparada para crescer no futuro (como módulos integrados de **Tarefas** e **Alarme**).

---

## Funcionalidades (v0.7.0 — Ergonomia One-Hand, Onda Intensa & Widgets Integrados)

* **Tela Inicial Limpa Somente com Favoritos (Zero Botões de Busca):**
  * Ao abrir o launcher, aparecem apenas o **Relógio/Data** e seus **apps Favoritos** (sem botão de busca poluindo a tela).
  * Segurar no relógio ou na área vazia também abre o **Solis Studio** rapidamente.
* **Barra Alfabética `★` + `A–Z` na *Thumb Zone* com Onda Intensa e Ancoragem Central:**
  * Posicionada de forma compacta e ergonômica na **zona confortável do dedão** (~52% da altura, centralizada em 53% com margens seguras para gestos do sistema e espelhamento destro/canhoto).
  * **Onda gaussiana intensificada** em `Canvas` único (120 FPS, zero recomposições): arco horizontal amplo (`56.dp`), escala `1.85x`, abertura vertical dinâmica das letras vizinhas, anel de foco luminoso na letra ativa, indicador flutuante de alto contraste acompanhando a altura do dedo e **háptica tátil leve** respeitando a configuração do sistema.
  * **Ancoragem central da lista:** ao selecionar qualquer letra, a seção e seus primeiros apps ancoram próximos ao **centro vertical da tela** (com *padding* inferior dinâmico para letras finais como `V`, `Y`, `Z` também ficarem ao alcance do dedão).
* **Widgets Minimalistas Integrados (Clima & Próximo Alarme com Fallback Resiliente):**
  * Linha discreta abaixo do relógio/data exibindo o **Próximo Alarme do Android** (`AlarmManager`, sem permissões extras e 0% polling) e **Clima atual** (Open-Meteo + localização aproximada em cache de 45 min, sem acordar GPS).
  * **Fallback silencioso:** se não houver alarme agendado, permissão de localização ou internet, o bloco é omitido silenciosamente sem nunca quebrar a tela. Ativação opcional em 1 toque dentro de *Solis Studio → Layout*.
* **Pesquisa Elástica Limpa "Esticar e Soltar" (Área Centro-Esquerda):**
  * Puxe para baixo sobre o relógio e os apps favoritos (excluindo a faixa alfabética lateral) para sentir apenas a animação elástica pura (*rubber-band*) esticando os próprios apps para baixo — **sem nenhum botão ou cápsula flutuante no topo**.
  * Ao atingir o limite esticado há uma vibração tátil discreta, e a busca + teclado abrem **somente ao soltar o dedo no limite**; soltando antes ou voltando para cima, os apps retornam com mola elástica sem abrir a busca.
* **7 Wallpapers Exclusivos em Alta Resolução (`1080×2400` `.webp`) + Modo Transparente:**
  * Imagens otimizadas em `drawable-nodpi/` (~30–200 KB cada) com *scrim* calibrado para leitura perfeita em qualquer tema.
* **Motor de Ícones Niagara Anycons + Pacote Open-Source `Lawnicons` Embutido (Apache 2.0):**
  * **106 ícones vetoriais oficiais do `Lawnicons`** mapeando 120+ pacotes populares + fallbacks inteligentes por categoria.
  * **7 Estilos de Ícones:** **Linear Minimal** (traço puro sem borda), **Minimal Dots**, **Sticker Suave**, **Cápsula Pastel**, **Vidro Fosco**, **Nativos** e **Apenas Texto**.
* **Solis Studio — App de Personalização com Carrossel de Slides (`HorizontalPager`):**
  * Acesse pelo item **"Solis Launcher"** no fim da lista A–Z, na busca (*"Solis"*) ou segurando na tela inicial.
  * **8 Estilos Completos em Slides Interativos:** **Solar Horizon**, **Nordic Pine**, **Obsidian Dots**, **Alabaster Line**, **Prism Glass**, **Wanderlust**, **Atelier Noir** e **Niagara Classic**.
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
