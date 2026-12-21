# Aetheric Frontiers

Mod de tecnologia e magia para Minecraft Java 1.12.2.

## Compatibilidade

- Minecraft: 1.12.2
- Forge: 14.23.5.2860
- Java: 8
- Mekanism: 9.8.3.390 (dependência obrigatória)
- Mod ID: `aethericfrontiers`

## Geradores implementados

Os cinco geradores compartilham um bloco com variantes próprias e armazenam até 100.000 J.

| Gerador | Produção | Funcionamento |
|---|---:|---|
| Turbina eólica | 2–8 J/t | Exige céu aberto e altitude mínima de Y=64; a produção aumenta com a altura. |
| Painel solar | 5 J/t | Produz durante o dia, com céu aberto e sem chuva. |
| Gerador de carvão | 20 J/t | Consome carvão ou carvão vegetal. |
| Gerador a combustão | 30 J/t | Aceita combustíveis reconhecidos pelo forno vanilla e tenta preservar o recipiente retornável. |
| Gerador hidrelétrico | 6 J/t | Exige água adjacente. |

Os geradores expõem as capacidades de armazenamento, entrada e saída do Mekanism para que os cabos universais possam detectar e retirar Joules. O armazenamento e o combustível são salvos no NBT.

### Como usar

- Coloque o gerador.
- Nos geradores de carvão e combustão, segure um combustível aceito e toque no bloco para inserir uma unidade.
- Conecte um cabo universal do Mekanism a qualquer lado.
- O painel solar, a turbina eólica e o hidrelétrico começam a produzir quando as condições ambientais são atendidas.

## Estado desta implementação

Esta é a primeira camada funcional: blocos, variantes, modelos, texturas 16x16, receitas, combustível, armazenamento e integração pelas capacidades Joules do Mekanism. Interfaces gráficas, configuração por lado, geradores adicionais e testes dentro do cliente/servidor ainda precisam ser desenvolvidos.

## Compilação

Com Java 8:

```bash
./gradlew --no-daemon clean build
```

O JAR será gerado em `build/libs/`. O workflow do GitHub Actions também tenta compilar o projeto e publicar o JAR como artefato quando é acionado.


## Cabo de energia e abas criativas

- O Cabo de Energia usa as interfaces/capacidades Joules do Mekanism 9.8.x (não RF nem Forge Energy).
- Cada segmento armazena até 10.000 J e transfere até 256 J por tick.
- O cabo recolhe energia de saídas Mekanism adjacentes, distribui para máquinas que aceitam Joules e compartilha energia com segmentos vizinhos.
- O bloco expõe as capacidades de entrada, saída e armazenamento Joules, permitindo que cabos universais e máquinas Mekanism interajam com ele.
- A aba **Tecnologia** contém geradores e cabos. A aba **Magia** foi criada e está pronta para receber os itens mágicos.

Observação: a aparência atual do cabo usa uma textura vanilla provisória. O modelo tem braços nos seis lados; conexão visual dinâmica por face e testes dentro do jogo ainda precisam ser verificados.
