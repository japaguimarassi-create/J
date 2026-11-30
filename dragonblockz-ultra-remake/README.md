# Dragon Block Z — Ultra Remake

Projeto fan-made e não oficial para Minecraft Java 1.20.1, Forge 47.4.29 e Java 17.

O objetivo é entregar um único mod integrado, sem addons obrigatórios para raças, combate, transformações, história, dimensões, planetas ou exploração espacial.

> Estado: 0.2.1-alpha. Esta atualização renova o pipeline visual com pixel art original em resolução-base, mantendo as texturas simples e compatíveis com a estética de Minecraft. A base inclui 911 definições datapack, progressão inicial, técnicas, formas, ciclo de vida, atores e o ledger das sete Esferas. A maior parte das mecânicas de combate, campanha, espaço e biologia continua em desenvolvimento.

## Direção

Preservar a identidade de progressão e combate do DBC, modernizando a implementação e ampliando o universo com ideias gerais observadas em DragonMineZ, addons e sistemas FTB. Os mods enviados são referências; não são dependências nem bases de código.

## Núcleo de código atual

- Dados persistentes por jogador com raça, classe, forma ativa e estatísticas de progressão em long.
- NBT versionado, matemática saturada e custos de treino protegidos contra overflow.
- Seleção de raça, serviço de treinamento, Ki/stamina, validação inicial de formas e execução inicial de técnicas no servidor.
- Ciclo de vida configurável, sincronização e ledger persistente das sete Esferas.
- Catálogo JSON recarregável e validado, com 911 definições em 13 categorias.
- Entidade de ator compartilhada para NPCs, mentores, aliados e inimigos.
- Texturas pixel art originais, geradas por script e verificadas antes do build.

## Catálogo de conteúdo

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
| Atores | 15 |
| **Total** | **911** |

Os registros de dados não provam, sozinhos, que a mecânica correspondente esteja conectada ao gameplay. Consulte `docs/IMPLEMENTED_SYSTEMS.md` e `docs/ROADMAP.md`.

## Identidade visual

A base mantém resolução simples, sem pack HD:

- 24 raças × 4 eras em skins UV de 64×64: 96 arquivos.
- 15 perfis de NPCs × 4 eras em atlas de 128×128: 60 arquivos.
- 18 texturas-base de compatibilidade para perfis legados: 128×128.
- 96 retratos de seleção, 36 decalques faciais e um atlas de cabelo/acessórios: todos 64×64.
- **307 PNGs originais** no total, com paletas limitadas e pixel art sem filtro de suavização.

As referências visuais foram estudadas em DBC e DragonMineZ, mas os PNGs são desenhados pelo gerador do projeto. Nenhuma textura do DBC, DMZ, JRMCore ou resource pack externo é importada.

## Um único mod

O jogador instala somente um JAR. Os módulos são divisões internas do código. GeckoLib, TerraBlender, FTB, DMZ e outros mods não são dependências obrigatórias.

## Regra numérica

Quantidades persistentes de progressão que podem crescer usam Java long e NBT putLong/getLong. Coordenadas e tipos exigidos pelas APIs de Minecraft/Forge mantêm seus tipos compatíveis. Física usa double/float e identidades usam UUID ou ResourceLocation. Consulte `docs/NUMERIC_POLICY.md`.

## Plataforma

| Componente | Alvo |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.4.29 |
| Java | 17 |
| Gradle | 8.8 |
| Distribuição | Um único JAR |
| Dependências obrigatórias | Forge |

## Validação

O workflow `.github/workflows/dbzur-build.yml` gera as texturas do zero, valida contagens/dimensões/transparência/paletas, executa `gradle clean build --no-daemon` e publica o JAR somente se o build passar. O build automatizado não substitui testes visuais dentro do cliente, servidor dedicado ou multiplayer.

## Propriedade intelectual

Este é um projeto independente e não oficial. Nenhum código, classe, modelo, textura, som, animação ou mixin extraído de DBC/JRMCore/DMZ/FTB foi incorporado. As referências visuais são usadas apenas para orientar a linguagem de pixel art e organização dos atlas. Consulte `docs/ASSET_CREDITS.md` e `docs/LEGAL_BOUNDARIES.md`.

## Documentos

- Pesquisa: `docs/RESEARCH.md`
- Guia visual: `docs/TEXTURE_STYLE_GUIDE.md`
- Créditos e proveniência: `docs/ASSET_CREDITS.md`
- Auditoria dos 12 JARs: `docs/REFERENCE_MODS_AUDIT.md`
- Plano integrado: `docs/FINAL_INTEGRATION_PLAN.md`
- Arquitetura: `docs/ARCHITECTURE.md`
- Sistemas implementados: `docs/IMPLEMENTED_SYSTEMS.md`
- Roadmap: `docs/ROADMAP.md`
- Limites legais: `docs/LEGAL_BOUNDARIES.md`
