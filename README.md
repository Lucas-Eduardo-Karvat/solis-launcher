# Solis Launcher

Um launcher Android minimalista, rápido e focado no uso com uma mão, inspirado no **Niagara Launcher** — construído em **Kotlin + Jetpack Compose** com arquitetura multimódulo preparada para crescer no futuro (como módulos integrados de **Tarefas** e **Alarme**).

---

## Funcionalidades do MVP (v0.1.0)

* **Tela inicial limpa sobre o seu wallpaper:** fundo transparente com relógio e data no topo.
* **Favoritos:** fixe seus principais apps no topo da tela inicial (ordem preservada).
* **Lista alfabética completa:** todos os apps instalados organizados de `#` e `A` a `Z`, com atualização automática ao instalar ou remover apps.
* **Barra lateral A–Z interativa:** toque ou deslize o dedo na lateral (direita ou esquerda, configurável) com feedback tátil e bolha de preview da letra.
* **Busca instantânea:** filtre apps em tempo real (incluindo apps ocultos) e pressione *Ir/Enter* quando restar 1 resultado para abrir direto.
* **Menu de contexto (toque longo):** favoritar/desfavoritar, ocultar/exibir, abrir informações do app e desinstalar.
* **Configurações rápidas:** trocar o lado da barra A–Z, mostrar/ocultar ícones dos apps, gerenciar apps ocultos e atalho para definir como Launcher padrão.

---

## Passo a passo para compilar e testar no seu celular

### 1. Pré-requisitos
* **JDK 17**
* **Android SDK** (`compileSdk 35`, `build-tools 35.0.0`, `platform-tools`)
* *(Opcional)* **Android Studio** (Ladybug ou mais recente)

Se você estiver na máquina Linux já configurada com JDK 17 e SDK em `~/Android`:
```bash
export JAVA_HOME="$HOME/Android/jdk-17"
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
```

### 2. Clonar e compilar o APK
```bash
git clone https://github.com/Lucas-Eduardo-Karvat/solis-launcher.git
cd solis-launcher
./gradlew testDebugUnitTest assembleDebug
```
O APK gerado ficará em:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### 3. Instalar no celular Android
Você tem duas formas simples:

* **Via cabo USB (ADB):**
  1. No celular, ative **Opções do desenvolvedor** > **Depuração USB**.
  2. Conecte o cabo e aceite a autorização na tela do celular.
  3. Rode no terminal:
     ```bash
     adb devices
     adb install -r app/build/outputs/apk/debug/app-debug.apk
     ```
* **Sem cabo (copiando o arquivo):**
  1. Copie `app/build/outputs/apk/debug/app-debug.apk` para o celular.
  2. Abra o arquivo no gerenciador de arquivos e permita instalar apps desconhecidos.

### 4. Definir como Launcher padrão
1. Abra o **Solis Launcher** normalmente pelo ícone para testar antes de torná-lo padrão.
2. Quando estiver confortável, toque no ícone de **Configurações (engrenagem)** no canto superior direito > **Definir como Launcher padrão** > escolha **Solis Launcher**.
3. *(Ou pelo sistema: Configurações > Apps > Apps padrão > App de início > Solis Launcher).*

---

## Arquitetura do Projeto

O projeto é dividido em módulos Gradle independentes para manter o código limpo e facilitar a adição de novos recursos no futuro:

```text
:app                 -> Ponto de entrada (MainActivity como CATEGORY_HOME, SolisAppContainer)
:feature:launcher    -> Tela inicial, barra A-Z, busca, menu de contexto e LauncherViewModel
:core:ui             -> Tema Material 3 transparente, relógio, renderização de ícones
:core:data           -> PackageManager, BroadcastReceiver de pacotes e Preferences DataStore
:core:model          -> Modelos de domínio puros em Kotlin (AppInfo, LauncherPreferences, AlphabetSide)
```

Para detalhes técnicos completos de cada módulo e do plano de expansão (`:feature:tasks` e `:feature:alarm`), consulte [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
