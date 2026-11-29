# Dragon Block Z — Ultra Remake

**Projeto fan-made e não oficial.** Alvo: Minecraft Java 1.20.1, Forge 47.4.29, Java 17.

O objetivo é entregar um único mod completo, com os sistemas principais integrados no mesmo JAR. Não haverá addons obrigatórios para raças, transformações, envelhecimento, combate, dimensões, planetas ou exploração espacial.

> **Estado atual:** fundação técnica inicial. Ainda não é uma versão jogável completa nem um port concluído.

## Direção

Preservar a identidade de progressão e combate que tornou o DBC reconhecível, modernizando a implementação e expandindo o universo. As referências incluem mecânicas publicamente documentadas do Dragon Block C e ideias de sistemas presentes no ecossistema DMZ e em addons das comunidades.

### Conteúdo planejado

- **Personagem:** criação, aparência, raça, classe, atributos, potencial, treinamento, TP, maestria e progressão.
- **Raças:** Human, Saiyan e híbridos, Namekian, Arcosian/Frost Demon, Majin, Bio-Android, Glind/Kai, Yardratian, Cerealian, Tuffle, Hera, Demon e Angel, com linhagens e fisiologias próprias.
- **Combate:** Ki, stamina, ataques físicos, técnicas, confrontos de energia, defesa, esquiva, voo e transformações.
- **Transformações:** formas raciais, divinas e especiais, com requisitos, custos, domínio, aparência e efeitos.
- **Vida:** infância, adolescência, fase adulta, velhice, envelhecimento específico por raça, descendência e morte natural configurável.
- **Universo:** planetas, luas, sistemas solares, galáxias, regiões desconhecidas e dimensões.
- **Espaço:** naves, rotas, órbitas, gravidade, atmosfera, oxigênio, temperatura, radiação e estações.
- **Dragões:** conjuntos de Esferas da Terra, Namekusei e outros mundos, além das sete Super Esferas espalhadas pelo espaço.
- **História e mundo:** mestres, NPCs, chefes, sagas, missões, estruturas, eventos, grupos e exploração livre.
- **Multiplayer:** servidor autoritativo, equipes, progressão sincronizada, eventos e configurações administrativas.

## Um único mod

O jogador instalará somente **um JAR**. Os módulos serão divisões internas do código, compiladas no mod principal. Mods externos poderão receber adaptadores opcionais; nenhum será dependência obrigatória para acessar o conteúdo central.

## Regra numérica: long, não int

Quantidades persistentes de progressão que podem crescer usam Java `long` e NBT `putLong/getLong`: poder, experiência, TP, Ki, energia, atributos acumulados, maestria, idade biológica, tempo de vida, gerações e contadores. A sincronização usará `writeLong/readLong`.

Não haverá substituição cega de todos os `int`: coordenadas e APIs do Minecraft/Forge continuarão usando os tipos exigidos pelo jogo. Física contínua usa `double/float`; identidades usam UUID ou ResourceLocation. Consulte [NUMERIC_POLICY.md](docs/NUMERIC_POLICY.md).

## Plataforma

| Componente | Alvo |
|---|---|
| Minecraft | 1.20.1 |
| Mod loader | Forge |
| Forge | 47.4.29 |
| Java | 17 |
| Distribuição | Um único JAR |
| Dependências de gameplay obrigatórias | Nenhuma além do Forge |

## Desenvolvimento

Esta pasta fica dentro do repositório maior. O desenvolvimento acontece na branch `dragonblockz-ultra-remake-1.20.1`; a branch antiga `dmz-dbc-addon-v0.1.0` permanece intacta.

Com JDK 17 e Gradle 8.8:

```bash
cd dragonblockz-ultra-remake
gradle clean build --no-daemon
```

O GitHub Actions executa build e testes. O JAR ficará em `build/libs/` quando o pipeline passar.

## Limite de propriedade intelectual

Este é um projeto independente. Os JARs de DBC/JRMCore fornecidos como referência incluem termos que restringem modificação, cópia de código/recursos e redistribuição sem autorização escrita. Nenhum código, textura, som, modelo ou fragmento decompilado desses JARs foi colocado aqui.

As mecânicas gerais são guiadas por documentação pública e pesquisa de funcionalidades. Uma portação literal baseada no código original só poderá ser feita com autorização escrita dos titulares. DMZ e seus addons também são referências; este projeto não incorpora código ou assets deles.

Este projeto não é afiliado, aprovado ou patrocinado por JinGames, DragonMineZ, Mojang, Microsoft ou pelos titulares de Dragon Ball. Marcas e personagens pertencem aos respectivos titulares.

## Documentos

- [Pesquisa de referências](docs/RESEARCH.md)
- [Arquitetura](docs/ARCHITECTURE.md)
- [Política numérica](docs/NUMERIC_POLICY.md)
- [Roadmap e validação](docs/ROADMAP.md)
- [Limites legais](docs/LEGAL_BOUNDARIES.md)
