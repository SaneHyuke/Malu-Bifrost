# Malu Bifrost

**Samsung firmware downloader** — interface no estilo Samsung One UI, escrita do zero em Kotlin Multiplatform / Compose Multiplatform.

- **Mantenedor:** Sane Hyuke
- **Versão:** 2.1.0
- **Licença:** MIT (Copyright (c) 2026 Sane Hyuke)
- **Plataformas:** Android, Desktop (JVM/Windows, macOS, Linux); iOS planejado

> Projeto original criado em 2026. A identidade visual usa monograma **M** com duas
> estrelas sobre gradiente azul–violeta; o código-fonte é independente e não
> redistribui componentes de outros aplicativos.

## Funcionalidades da interface

- Aba **Baixar**: modelo, região/CSC e versão (PDA) do firmware, com CSCs de exemplo.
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

### Desktop (JAR executável Linux x64)

```bash
./gradlew :desktop:packageUberJarForCurrentOS
# artefato: desktop/build/compose/jars/malu-bifrost-2.1.0.jar
java -jar desktop/build/compose/jars/*.jar
```

### Android (APK release)

```bash
./gradlew :common:assembleRelease
# artefato: common/build/outputs/apk/release/common-release-unsigned.apk
```

## GitHub Actions e Releases

- `.github/workflows/android.yml`: executa em `release: published` e em `workflow_dispatch`; gera e anexa `common-release-unsigned.apk` (artifact **Malu-Bifrost-Android**).
- `.github/workflows/desktop.yml`: gera o JAR uber para Linux e anexa na release (artifact **Malu-Bifrost-Desktop-Jar**).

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
