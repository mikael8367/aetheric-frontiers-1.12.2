# Aetheric Frontiers — base do projeto

## Compatibilidade definida

- **Minecraft:** `1.12.2`
- **Forge:** `14.23.5.2860`
- **Java:** `8`
- **Mod ID:** `aethericfrontiers`

A dependência do Forge já está fixada em `build.gradle`. Para cadastrar uma versão no CurseForge ou em outra plataforma, use Minecraft `1.12.2` e o carregador **Forge**.

## Compilar a base

Com Java 8 instalado:

```bash
./gradlew build
```

No Windows:

```bat
gradlew.bat build
```

O JAR será gerado em `build/libs/`. Este repositório contém somente o esqueleto técnico do mod; os recursos de jogo ainda serão desenvolvidos.
