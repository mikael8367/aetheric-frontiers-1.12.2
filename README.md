# Aetheric Frontiers

Mod de tecnologia industrial e magia arcana para Minecraft Java 1.12.2.

## Compatibilidade

- Minecraft Java: `1.12.2`
- Forge: `14.23.5.2860`
- Java: `8`
- Mekanism: `9.8.3.390` (dependência obrigatória para a integração Joules)
- Mod ID: `aethericfrontiers`

## Tecnologia: geradores e cabo Joules

Cinco variantes compartilham o bloco de gerador e armazenam até `100.000 J`:

| Gerador | Produção | Condição/combustível |
|---|---:|---|
| Turbina eólica | 2–8 J/t | Céu aberto e altitude mínima Y=64; produção aumenta com a altura. |
| Painel solar | 5 J/t | Dia, céu aberto e sem chuva. |
| Gerador de carvão | 20 J/t | Consome carvão ou carvão vegetal. |
| Gerador a combustão | 30 J/t | Usa combustíveis reconhecidos pela fornalha vanilla e tenta preservar recipientes retornáveis. |
| Gerador hidrelétrico | 6 J/t | Requer água adjacente. |

Os geradores expõem as capacidades de armazenamento, entrada e saída de Joules do Mekanism. O Cabo de Energia também usa Joules: cada segmento armazena até `10.000 J`, transfere até `256 J/t` e distribui energia entre fontes, consumidores e cabos adjacentes. Geradores, combustível e carga são persistidos em NBT. Os geradores abrem uma GUI com combustível, progresso e energia armazenada.

Para usar: coloque um gerador; nos modelos a carvão e a combustão, segure o combustível e interaja com o bloco para inserir uma unidade; conecte um cabo universal Mekanism ou uma máquina compatível. Geradores ambientais começam a produzir quando suas condições são atendidas.

## Etapa 1: Fundação de Tecnologia e Magia

### Núcleo de Confluência

Armazena até `12.000 FE` e `8.000` unidades de energia arcana. Com espaço para uma carga completa, consome um Cristal Aetheric por segundo e gera `2.000 FE` e `1.000` de energia arcana. Transfere energia automaticamente para TileEntities adjacentes que aceitam Forge Energy ou Aetheric Energy.

### Triturador Industrial

Recebe Forge Energy e processa minérios no slot de entrada. Cada operação dura 80 ticks e consome 4 FE por tick:

- Minério de ferro → 2 Pós de Ferro
- Minério de ouro → 2 Pós de Ouro
- Cada pó pode ser fundido em uma fornalha para obter o lingote correspondente.

O inventário persiste em NBT e aceita inserção e extração por automação Forge.

### Altar Arcano

Recebe energia arcana de um Núcleo adjacente. Com um Lingote de Ferro e um Cristal Aetheric nos slots de entrada, realiza um ritual de 100 ticks, consome 8 unidades arcanas por tick e produz um Lingote Aetherium.

### Receitas, GUIs e materiais

As receitas de fabricação criam Cristais Aetheric, Núcleos, Trituradores e Altares. As GUIs das três máquinas incluem inventário, progresso e reservas; containers sincronizam slots e campos entre servidor e cliente. Inventários, energia e progresso são gravados em NBT.

Os itens incluem Cristal Aetheric, Pó de Ferro, Pó de Ouro e Lingote Aetherium. As máquinas ficam na aba **Máquinas**; os materiais, na aba **Materiais**; a aba **Magia** foi criada e permanece vazia nesta etapa. Os nomes estão disponíveis em inglês e português do Brasil.

## Compilar e executar

Com JDK 8:

```bash
./gradlew --no-daemon clean build
./gradlew runClient
./gradlew runServer --args nogui
```

O JAR é criado em `build/libs/`. A textura atual do cabo é uma textura vanilla provisória; o modelo tem braços nos seis lados e a conexão visual dinâmica por face ainda não foi implementada.
