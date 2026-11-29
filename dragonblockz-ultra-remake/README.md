# Dragon Block Z — Ultra Remake

Projeto fan-made e não oficial. Alvo: Minecraft Java 1.20.1, Forge 47.4.29, Java 17.

O objetivo é entregar um único mod completo, com os sistemas principais integrados no mesmo JAR. Não haverá addons obrigatórios para raças, transformações, envelhecimento, combate, dimensões, planetas ou exploração espacial.

> Estado atual: 0.2.0-alpha. A base de progressão, seleção inicial de raça, serviços de treino/Ki/formas/técnicas, ciclo de vida configurável, sincronização e catálogo de 896 definições datapack estão implementados no código. O ledger inicial das Esferas e seus testes foram adicionados depois da última execução CI e aguardam nova validação. Ainda não equivalem ao conjunto completo de sistemas nem substituem testes em cliente e servidor dedicado.

## Direção

Preservar a identidade de progressão e combate do DBC, modernizando a implementação e expandindo o universo. Referências públicas incluem o Dragon Block C e ideias de sistemas do ecossistema DMZ e de addons das comunidades.

## Núcleo de código desta fase

- Dados persistentes por jogador: raça, classe, forma ativa e estatísticas de progressão com long.
- NBT versionado, matemática saturada e custo progressivo de treinamento sem overflow.
- Seleção de raça validada pelo catálogo, com aplicação de atributos-base, recálculo do poder e configuração inicial de Ki/stamina.
- Compatibilidade inicial de formas por família racial; Half-Saiyan usa a família Saiyajin no catálogo.
- Serviço de treino com validação de atributo, TP disponível e atualização do poder.
- Serviço de Ki/stamina com consumo atômico, regeneração limitada pelas reservas máximas e intervalo configurável.
- Serviço de transformação com compatibilidade de família racial, poder, maestria e custo de manutenção.
- Serviço inicial de técnicas executado no servidor, com verificação de alvo/alcance, custo, cooldown e dano escalonado.
- Ciclo de vida com contagem de idade e opção de morte natural desativada por padrão. Quando habilitada, a expiração inicia uma nova geração: a idade biológica zera, o contador de geração aumenta, a forma ativa é removida e as reservas de Ki/stamina são restauradas; o tempo total de vida e os atributos acumulados permanecem.
- Catálogo JSON com recarga de recursos e validação de categorias.
- Ledger persistente das sete Esferas no Overworld, com ciclo, dimensão, posição, coleta única e registro do coletor. Registro administrativo e coleta por proximidade já possuem comandos; entidades físicas, radar e desejos ainda não.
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

Cada categoria possui parâmetros próprios: atributos, requisitos, custos, multiplicadores, afinidades, condições ambientais, recompensas e condições de ativação. O validador Gradle verifica contagem e campos obrigatórios. Os dados de planetas, missões, desejos e eventos são conteúdo carregável; não significam que geração planetária, campanha, entidades físicas das Esferas do Dragão ou execução completa de eventos já estejam prontos. Os metadados híbridos também não implementam ainda herança genética ou árvore familiar.

## Um único mod

O jogador instala somente um JAR. Os módulos são divisões internas do código, compiladas no mod principal. Mods externos poderão receber adaptadores opcionais; nenhum será dependência obrigatória.

## Regra numérica

Quantidades persistentes de progressão que podem crescer usam Java long e NBT putLong/getLong: poder, experiência, TP, Ki, energia, atributos acumulados, maestria, idade biológica, tempo de vida, gerações e contadores.

Não substituímos cegamente todos os int: coordenadas e APIs do Minecraft/Forge continuam usando os tipos exigidos. Física contínua usa double/float; identidades usam UUID ou ResourceLocation. Consulte docs/NUMERIC_POLICY.md.

## Plataforma

| Componente | Alvo |
|---|---|
| Minecraft | 1.20.1 |
| Mod loader | Forge |
| Forge | 47.4.29 |
| Java | 17 |
| Distribuição | Um único JAR |
| Dependências obrigatórias | Nenhuma além do Forge |

## Validação

O GitHub Actions executou gradle clean build --no-daemon com JDK 17 e Gradle 8.8. O build incluiu testes unitários, a tarefa validateMechanicsCatalog e a geração do JAR.

Última validação CI confirmada: [workflow #12 — commit 84e1d93](https://github.com/japaguimarassi-create/J/actions/runs/46274807900). O log confirmou BUILD SUCCESSFUL e Validated 896 mechanics definitions across 12 categories. O ledger das Esferas e os novos testes foram adicionados depois desse workflow e ainda não têm build confirmado. Artifact: [dbzur-forge-1.20.1](https://github.com/japaguimarassi-create/J/actions/runs/46274807900/artifacts/15315667845).

Isso comprova compilação, testes automatizados e validação de dados. Não comprova inicialização no cliente, servidor dedicado, sincronização multiplayer ou funcionamento visual. Esses testes continuam pendentes.

## Limite de propriedade intelectual

Este é um projeto independente. Nenhum código, modelo, som ou recurso extraído dos JARs oficiais DBC/JRMCore foi colocado aqui. Os termos publicados pela JinGames para seu Texture Pack Addon proíbem redistribuição e uso como base; esses arquivos oficiais não são utilizados.

As texturas de atores selecionadas vêm exclusivamente dos resource packs comunitários **Diogo92's - Dragon Block C 2.0** e **Dragon Block C Reimagined V4**, ambos listados como BSD-2-Clause no Modrinth. Seus autores e créditos estão registrados em `src/main/resources/META-INF/third-party-texture-notices.md`. Os arquivos são adaptados para UV clássico 64×32, com conversão de membros espelhados e preservação das regiões extras do rig 128×128. O addon separado de Majin da Diogo92, listado como All Rights Reserved, está excluído.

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


## Modelos 3D e atores

O projeto agora inclui uma entidade visual de corpo planetário com malha esférica UV gerada proceduralmente, textura selecionada pelo perfil do planeta e suporte visual inicial a gigantes gasosos. Ela é registrada no mesmo mod/JAR. NPCs e inimigos usam perfis de ator persistentes, com atributos, facção, hostilidade, diálogo, textura e rig articulado compartilhado; as partes anatômicas e equipamentos são ativados pelo perfil. A entidade planetária é atualmente visual: geração de superfície, órbitas, gravidade planetária e viagem continuam como etapas próprias de gameplay.


## Aparência, texturas e criação de personagem

O sistema visual adiciona 60 atlas por era para os 15 perfis de NPCs/inimigos/aliados/mentores, overlays para as 24 raças selecionáveis, retratos de raça por era e 36 combinações faciais (2 narizes × 3 bocas × 6 olhos). A camada do jogador aplica o tom racial, enquanto oito estilos de cabelo são construídos com peças cúbicas 3D e oito cores.

Abra o criador visual dentro do mundo pressionando **K**. A tela mostra os 24 retratos raciais da era selecionada e aplica a escolha imediatamente.

Comandos:
- `/dbzur race <race_id>`
- `/dbzur appearance era <classic|z|gt|super>`
- `/dbzur appearance face <nose 1-2> <mouth 1-3> <eyes 1-6>`
- `/dbzur appearance hair <style 1-8> <color 1-8>`
- `/dbzur appearance reset`

Detalhes em `docs/CHARACTER_APPEARANCE.md`.
