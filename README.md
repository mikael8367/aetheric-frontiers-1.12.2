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

Os geradores e o Cabo de Energia usam Joules do Mekanism. Cada cabo armazena até `10.000 J` e transfere até `256 J/t`. Os geradores ambientais avaliam as condições do mundo; combustível e energia são salvos em NBT.

## Tecnologia industrial: Forge Energy (FE)

As máquinas abaixo usam Forge Energy, que permanece separada da rede Joules do Mekanism. O mod não converte FE em J automaticamente.

### Máquinas existentes

- **Núcleo de Confluência:** armazena FE e energia arcana; consome Cristais Aetheric para gerar as duas formas de energia e transfere energia para máquinas adjacentes compatíveis.
- **Triturador Industrial:** transforma minérios de ferro e ouro em dois pós por minério.
- **Altar Arcano:** consome energia arcana para transformar materiais em Lingotes Aetherium.

### Novas máquinas industriais

| Máquina | Funcionamento |
|---|---|
| Compressor | Comprime 9 lingotes de ferro, ouro ou carvão em seus respectivos blocos. |
| Fundidor de Ligas | Combina 1 Lingote de Ferro e 1 Carvão para produzir 1 Lingote de Aço. |
| Fornalha Avançada | Usa receitas vanilla de fundição, com energia FE e ciclo acelerado. |
| Extrator de Fluidos | Esvazia recipientes compatíveis para um tanque interno de `8.000 mB`, exposto pela capacidade Forge Fluid. |
| Reciclador Industrial | Recupera pepitas de ferramentas/armaduras de ferro e ouro, diamantes de equipamentos de diamante e gravetos de itens de madeira. |
| Mineradora Automática | Extrai o bloco imediatamente abaixo; respeita líquidos, blocos indestrutíveis, TileEntities e espaço de saída. |
| Banco de Energia | Armazena até `1.000.000 FE`, recebe energia e distribui até `2.000 FE` por transferência a máquinas adjacentes. |

As sete máquinas novas usam variantes de metadados de um bloco industrial e um TileEntity compartilhado. Cada variante tem modelo 3D, nome localizado, receita de fabricação, interface e comportamento próprios.

## Magia

A aba **Magia** permanece separada da tecnologia. O Altar Arcano e o Núcleo de Confluência fazem parte da fundação do sistema de energia arcana.

## Automação, salvamento e GUIs

As máquinas industriais salvam inventários, energia, progresso e fluido em NBT. As interfaces sincronizam energia, progresso e quantidade de fluido entre servidor e cliente. As máquinas expõem capacidades de itens e Forge Energy; o Extrator também expõe Forge Fluid. A Mineradora só remove blocos comuns sem TileEntity, líquidos ou dureza negativa e interrompe quando não há espaço de saída.

## Compilar e executar

Com JDK 8:

```bash
./gradlew --no-daemon clean build
./gradlew runClient
./gradlew runServer --args nogui
```

O JAR é criado em `build/libs/`. A conexão visual dinâmica por face do cabo Joules ainda não está implementada.
