# Malu Bifrost

**Samsung firmware downloader** — interface no estilo Samsung One UI, escrita do zero em Kotlin Multiplatform / Compose Multiplatform.

![Malu Bifrost — verificação automática de PDA](marketing/screenshot-linux.png)

- **Mantenedor:** Sane Hyuke
- **Versão:** 2.1.0
- **Licença:** MIT (Copyright (c) 2026 Sane Hyuke)
- **Plataformas:** Windows, Linux, macOS, Android e iOS

> Projeto original criado em 2026. A identidade visual usa monograma **M** com duas
> estrelas sobre gradiente azul–violeta; o código-fonte é independente e não
> redistribui componentes de outros aplicativos.

## Funcionalidades da interface

- Aba **Baixar**: modelo, região/CSC e PDA atual opcional, com CSCs de exemplo; **verificação automática do PDA mais recente** assim que modelo e CSC são preenchidos (serviço público FOTA da Samsung), exibindo PDA/CSC/Bootloader, Android, comparativo e caminhos recentes. O botão **Baixar firmware** consulta o servidor FUS da Samsung, baixa o pacote `.enc4`, descriptografa automaticamente (AES-128-ECB) e salva o `.zip` em `Downloads` (ou `Documents` no iOS), com barra de progresso.
- Aba **Criptografia**: entrada para arquivos `.enc4` / `.enc5` e chave de descriptografia.
- Aba **Histórico**: lista local de consultas com limpeza.
- Aba **Ajustes**: modo escuro, preferências de download e dados do servidor.
- Aba **Sobre**: créditos do mantenedor, versão e licença.
- Tema claro/escuro com paleta Samsung (azul `#0B63E5`, violeta `#7C5CF6`, teal `#00A896`) e cantos arredondados.

## Estrutura

```
MaluBifrost/
├── common/            # Kotlin Multiplatform: UI Compose compartilhada + Android (androidMain)
├── desktop/           # Compose Desktop (JVM) — Main.kt e empacotamento
├── tools/malu_icons/  # Gerador de todos os ícones (Pillow + numpy)
├── marketing/         # Logo 1024px para lojas/social
└── .github/workflows/  # Build Android e Desktop em releases
```

## Requisitos de build

- JDK **21**
- Android SDK Platform **36** + Build-Tools **36.0.0** (somente para o APK)
- Gradle wrapper incluso (não é necessário instalar Gradle)

## Build local

### Desktop — Linux (x64)

```bash
# JAR executável
./gradlew :desktop:packageUberJarForCurrentOS
# artefato: desktop/build/compose/jars/malu-bifrost-linux-x64-2.1.0.jar
java -jar desktop/build/compose/jars/*.jar

# Instaladores DEB (sem dependências) / RPM (requer fakeroot e rpm)
sudo apt-get install -y fakeroot rpm
./gradlew :desktop:packageDebNoDeps :desktop:packageRpm
# artefatos: desktop/build/compose/binaries/main/deb/*.deb
#            desktop/build/compose/binaries/main/rpm/*.rpm
# instalar:  sudo dpkg -i desktop/build/compose/binaries/main/deb/*.deb
```

### Desktop — Windows (x64)

Execute no Windows com JDK 21 (o WiX Toolset 3.x já vem nas imagens do GitHub Actions;
localmente instale o [WiX Toolset 3.11](https://wixtoolset.org/releases/)):

```powershell
.\gradlew.bat :desktop:packageExe :desktop:packageUberJarForCurrentOS
# artefatos: desktop/build/compose/binaries/main/exe/*.exe
#            desktop/build/compose/jars/malu-bifrost-windows-x64-2.1.0.jar
```

### iOS (macOS + Xcode)

O projeto inclui os targets `iosArm64`, `iosSimulatorArm64` e `iosX64`, o `MainViewController`
em `common/src/iosMain` e o app SwiftUI em `iosApp/`. O projeto Xcode é gerado com
[XcodeGen](https://github.com/yonaskolb/XcodeGen):

```bash
brew install xcodegen
./gradlew :common:linkIosArm64 :common:linkIosSimulatorArm64 :common:linkIosX64
cp -R common/build/bin/iosSimulatorArm64/releaseFramework/MaluBifrost.framework iosApp/Frameworks/
lipo -create \
  common/build/bin/iosSimulatorArm64/releaseFramework/MaluBifrost.framework/MaluBifrost \
  common/build/bin/iosX64/releaseFramework/MaluBifrost.framework/MaluBifrost \
  -output iosApp/Frameworks/MaluBifrost.framework/MaluBifrost
xcodegen generate --spec iosApp/project.yml
open iosApp/MaluBifrost.xcodeproj
```

No Xcode, selecione sua equipe/assinatura (*Signing & Capabilities*) para instalar em um
iPhone físico. O workflow `.github/workflows/ios.yml` gera automaticamente um app sem
assinatura para **iOS Simulator** (`MaluBifrost-iOS-Simulator.zip`) e os frameworks
Kotlin/Native (`MaluBifrost-iOS-Frameworks.zip`) — para instalar em dispositivo real é
necessário assinar com uma conta Apple Developer.

### Android (APK release)

```bash
./gradlew :common:assembleRelease
# artefato: common/build/outputs/apk/release/common-release-unsigned.apk
```

## GitHub Actions e Releases

- `.github/workflows/android.yml`: executa em `release: published` e em `workflow_dispatch`; gera e anexa `common-release-unsigned.apk` (artifact **Malu-Bifrost-Android**).
- `.github/workflows/desktop.yml`: gera **DEB + RPM + JAR (Linux)** em `ubuntu-latest` e **EXE instalador + JAR (Windows)** em `windows-latest`, anexando todos os arquivos na release (artifacts **Malu-Bifrost-Linux** e **Malu-Bifrost-Windows**). Também pode ser disparado manualmente em *Actions → Desktop Build (Malu Bifrost) → Run workflow* para baixar os pacotes sem publicar uma release.

- `.github/workflows/ios.yml`: gera em `macos-latest` o app para **iOS Simulator** e os frameworks **Kotlin/Native (device + simulator)**, anexando na release (artifact **Malu-Bifrost-iOS**).

Para publicar: crie uma tag `v2.1.0` e publique uma release no GitHub; os workflows
disparam automaticamente e colocam os artefatos na página da release.

## Gerar ícones

```bash
python3 tools/malu_icons/make_icons.py
```

Regenera os ícones do Android (todas as densidades), `desktop/icon.png/.ico/.icns`,
o `logo.png` dos recursos compartilhados e a imagem de marketing 1024px.

## Licença

MIT, ver [`LICENSE`](LICENSE).
