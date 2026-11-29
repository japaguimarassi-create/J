# Dragon Block Z — Ultra Remake

Projeto fan-made e não oficial. Alvo: Minecraft Java 1.20.1, Forge 47.4.29, Java 17.

O objetivo é entregar um único mod completo, com os sistemas principais integrados no mesmo JAR. Não haverá addons obrigatórios para raças, transformações, envelhecimento, combate, dimensões, planetas ou exploração espacial.

> Estado atual: 0.2.0-alpha. O projeto agora contém uma base de progressão, serviços iniciais de treino/Ki/formas/técnicas, persistência, sincronização e um catálogo de 896 definições mecânicas carregáveis por datapack. Ainda não equivale ao conjunto completo de sistemas nem substitui testes no cliente e servidor dedicado.

## Direção

Preservar a identidade de progressão e combate do DBC, modernizando a implementação e expandindo o universo. Referências públicas incluem o Dragon Block C e ideias de sistemas do ecossistema DMZ e de addons das comunidades.

## Núcleo de código desta fase

- Dados persistentes por jogador: raça, classe, forma ativa e estatísticas de progressão com long.
- Matemática saturada para soma/multiplicação e custo progressivo de treino.
- Serviço de treino com validação de atributo, TP disponível e atualização do poder.
- Serviço de Ki/stamina com consumo atômico e regeneração limitada pelas reservas máximas.
- Serviço de transformação com compatibilidade de família racial, poder, maestria e custo de manutenção.
- Serviço inicial de técnicas executado no servidor, com verificação de alcance, custo, cooldown, escala e dano.
- Ciclo de vida com contagem de idade e opção de morte natural desativada por padrão.
- Catálogo JSON com recarga de recursos e validação de categorias.
- Comandos iniciais para perfil, catálogo, raça, treino, transformação, técnica e concessão administrativa de TP.

## Catálogo de conteúdo

896 definições JSON preenchidas, distribuídas em 12 categorias:

| Categoria | Definições |
|---|---:|
| Raças | 24 |
| Classes | 24 |
| Formas | 128 |
| Técnicas | 256 |
| Planetas | 64 |
| Missões | 128 |
| Mestres | 64 |
| Traços | 64 |
| Desejos | 32 |
| Etapas de vida | 16 |
| Receitas | 64 |
| Eventos | 32 |
| **Total** | **896** |

Cada categoria possui parâmetros próprios: atributos, requisitos, custos, multiplicadores, afinidades, condições ambientais, recompensas e condições de ativação. O validador Gradle verifica contagem e campos obrigatórios. Os dados de planetas, missões, desejos e eventos são conteúdo carregável; não significam que geração planetária, campanha, entidades de esferas ou execução completa de eventos já estejam prontos.

## Um único mod

O jogador instala somente um JAR. Os módulos são divisões internas do código, compiladas no mod principal. Mods externos poderão receber adaptadores opcionais; nenhum será dependência obrigatória.

## Regra numérica

Quantidades persistentes de progressão que podem crescer usam Java long e NBT putLong/getLong: poder, experiência, TP, Ki, energia, atributos acumulados, maestria, idade biológica, tempo de vida, gerações e contadores.

Não substituímos cegamente todos os int: coordenadas e APIs do Minecraft/Forge continuam usando os tipos exigidos. Física contínua usa double/float; identidades usam UUID ou ResourceLocation. Consulte NUMERIC_POLICY.md.

## Plataforma

| Componente | Alvo |
|---|---|
| Minecraft | 1.20.1 |
| Mod loader | Forge |
| Forge | 47.4.29 |
| Java | 17 |
| Distribuição | Um único JAR |
| Dependências obrigatórias | Nenhuma além do Forge |

## Desenvolvimento

Build e testes são executados no GitHub Actions com JDK 17 e Gradle 8.8. O pipeline executa validateMechanicsCatalog e só publica o JAR como artifact quando a compilação e os testes passam.

## Limite de propriedade intelectual

Este é um projeto independente. Os JARs de DBC/JRMCore de referência incluem termos que restringem modificação, cópia de código/recursos e redistribuição sem autorização escrita. Nenhum código, textura, som, modelo ou fragmento decompilado desses JARs foi colocado aqui.

As mecânicas gerais são guiadas por documentação pública e pesquisa de funcionalidades. Uma portação literal baseada no código original só poderá ser feita com autorização escrita dos titulares. DMZ e seus addons também são referências; este projeto não incorpora código ou assets deles.

Este projeto não é afiliado, aprovado ou patrocinado por JinGames, DragonMineZ, Mojang, Microsoft ou pelos titulares de Dragon Ball.

## Documentos

- Pesquisa de referências: docs/RESEARCH.md
- Arquitetura: docs/ARCHITECTURE.md
- Sistemas implementados e pendentes: docs/IMPLEMENTED_SYSTEMS.md
- Política numérica: docs/NUMERIC_POLICY.md
- Roadmap e validação: docs/ROADMAP.md
- Limites legais: docs/LEGAL_BOUNDARIES.md
- Design do núcleo de sistemas: docs/superpowers/specs/2026-11-29-dbzur-systems-design.md
- Plano de implementação: docs/superpowers/plans/2026-11-29-dbzur-systems-catalog.md
