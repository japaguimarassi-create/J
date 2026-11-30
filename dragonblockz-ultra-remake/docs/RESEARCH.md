# Pesquisa de referências

Pesquisa consultada em 29/11/2026. Este documento separa os recursos descritos nas fontes das propostas de design do Ultra Remake.

## 1. Dragon Block C — identidade a preservar

A página oficial do DBC descreve uma experiência Forge 1.7.10 com Story Mode, raças, formas, ataques de Ki, criador de ataques, RPG, habilidades, armas, scouters, dimensões, biomas, Spacepod, Nuvem Voadora, estruturas, mestres, inimigos, dragões de desejos, efeitos de status, concentração, grupos e HUD configurável.

O guia oficial lista cinco opções iniciais: Human, Saiyan/Half-Saiyan, Namekian, Arcosian/Frieza Race e Majin. A raça altera atributos iniciais e habilidades raciais. Entre os exemplos estão Super Form para Saiyajin, Power Boost para Namekian e Transformations/Power Points para Arcosian.

O guia descreve TP como moeda para atributos e habilidades, obtida por combate e treinamento. A página de atributos documenta seis atributos e o limite original de 120. Esse limite é um baseline histórico de balanceamento, não será o teto estrutural do Ultra Remake.

O guia também documenta Kaioken com custo de vida, God Form, Mystic/Old Kai Unlock, Ultra Instinct com esquiva baseada em nível/Heat e God of Destruction com efeitos de Ki destrutivo. O combate envolve liberação e stamina.

As dimensões documentadas incluem Planet Namek, Planet Vegeta, Other World, Time Chamber e Null Realm. Namek e Vegeta podem ser alcançados por Spacepod ou Instant Transmission. Dragon Blocks aparecem no mundo e são reunidos em padrão H antes da invocação. Grupos compartilham recompensas e alteram a dificuldade dos inimigos.

**Aplicação:** manter TP, atributos, classes, habilidades raciais, formas, treino, stamina, técnicas, mestres, missões, grupos, radar, transporte e dimensões como parte da experiência. O sistema de espaço expande a viagem que no DBC é mais centrada em destinos/dimensões.

Fontes:
- DBC oficial: https://main.jingames.net/minecraft-mods/dragon-block-c/
- Guia oficial: https://main.jingames.net/how-to-play-dragon-block-c-guide/
- Stat Sheet: https://main.jingames.net/wiki/dragon-block-c/player/stat-sheet/
- Comandos e atributos: https://main.jingames.net/wiki/dragon-block-c/commands/

## 2. Addons históricos do DBC

### Dragon Block C Additions

A página do addon lista Bio-Android como raça com seis transformações e absorção, Potara Fusion, arena Universo 6 vs Universo 7, planeta de Beerus, Mundo Sagrado dos Kaioshins, mestres/NPCs adicionais, Beast Form, Orange Form, Potential Unleashed, formas adicionais de Namekian e Arcosian e suporte a formas customizadas via configuração.

**Aplicação:** Bio-Android como raça nativa; absorção com interrupção e validação; fusões com regras próprias; mundo de Beerus e mundo sagrado integrados; formas configuráveis sem addon separado.

### DBC Reforged

A descrição pública apresenta Glind como raça jogável com modelos, transformações e progressão próprios. Também descreve Ki Divino, integração do Bio-Android do DBCA e expansão configurável do Kaioken.

**Aplicação:** Glind/Kai como linhagem nativa, percepção divina separada do Battle Power comum e formas raciais configuráveis.

### StolzAddons

A descrição pública lista sistema planetário em que mundos podem ser criados/destruídos, Potara e Namekian Fusion, bônus Zenkai e escalonamento de mobs/poções.

**Aplicação:** registro de planetas, fusões separadas por biologia e regras de destruição/restauração com proteção de servidor.

### Years C e addons de idade

Years C é uma referência histórica da comunidade DBC para calendário e progressão etária.

**Aplicação:** idade biológica em long ticks, maturação específica por raça, estágios infância/adolescência/adulto/idoso, longevidade configurável, sinais de velhice e morte natural opcional. A implementação será própria.

Fontes:
- DBC Additions: https://www.curseforge.com/minecraft/mc-mods/dragon-block-c-additions
- DBC Reforged: https://www.curseforge.com/minecraft/mc-mods/dbc-reforged
- StolzAddons: https://www.curseforge.com/minecraft/mc-mods/stolzaddons
- Years C: https://www.curseforge.com/minecraft/mc-mods/years-c

## 3. DragonMine Z e addons 1.20.1

DragonMine Z é um mod Forge 1.20.1 com criação de personagem, raças, transformações, habilidades, atributos, história, dimensões, NPCs e estruturas. É referência de implementação moderna, não dependência do Ultra Remake.

### DragonMine Z Plus

A descrição pública do Plus 1.1.6 (Forge 1.20.1) documenta sete Super Esferas físicas em espaço profundo, Super Radar, transporte manual das esferas, Rei Zuno para descobrir as palavras e invocação de Super Shenlong. Também lista configurações de treino, teletransporte, Dragon Balls, morte, gravidade e espaço. A versão foi publicada em 12/08/2026 e exige DMZ 2.1.3+.

**Aplicação:** Super Esferas como entidades persistentes e transportáveis em uma camada espacial; radar por assinatura/distância; sete esferas únicas por ciclo; informação de invocação por NPC/pista; reespalhamento após desejo.

### DMZ Generations

O projeto público documenta nascimento jovem, envelhecimento por dias de Minecraft, estágios de vida, modificadores de atributos/aparência e renascimento geracional. A configuração divulgada usa um ano por sete dias de Minecraft e aceleração de idade na Câmara do Tempo.

**Aplicação:** ir além do renascimento automático: preservar linhagem/descendência quando ativado, permitir morte natural real e fazer a biologia de cada raça determinar o ritmo de envelhecimento.

### Outros addons DMZ

- **Do Anything:** editor administrativo de raças e formas com aparência, estatísticas, custos de Ki, domínio, requisitos e TP.
- **Form Forge:** criação de transformações personalizadas com identidade visual e alocação de atributos.
- **Overhaul:** correções e rebalanceamento de habilidades raciais, fusões, passivas, custos e sincronização.
- **Unofficial DMZ Addon:** referência para raça Alien, adaptação fisiológica, classes e formas customizadas.
- **Unearthed Genes:** ideias para Tuffles, Bio-Androids e modificações raciais.

**Aplicação:** editor nativo de raças/formas, configuração por dados, histórico de alterações e testes para impedir bônus incompatíveis.

Fontes:
- DragonMine Z: https://github.com/DragonMineZ/dragonminez
- DragonMine Z Plus: https://www.curseforge.com/minecraft/mc-mods/dragon-mine-z-plus
- DMZ Plus 1.1.6: https://www.curseforge.com/minecraft/mc-mods/dragon-mine-z-plus/files/8628787
- DMZ Generations: https://github.com/yuseix300/DMZGenerations
- DMZ Do Anything: https://www.curseforge.com/minecraft/mc-mods/dragonminez-doanything
- DMZ Form Forge: https://www.curseforge.com/minecraft/mc-mods/dmz-form-forge
- DMZ Overhaul: https://www.curseforge.com/minecraft/mc-mods/dragon-mine-z-overhaul
- Unofficial DMZ Addon: https://www.curseforge.com/minecraft/mc-mods/unofficial-dmz-addon
- Unearthed Genes: https://www.curseforge.com/minecraft/mc-mods/dmz-unearthed-genes

## 4. Base técnica Forge 1.20.1

A documentação oficial de Forge 1.20.1 recomenda JDK 17. Capabilities são adequadas para estado associado a entidades/jogadores; SavedData é apropriado para estado persistente por nível/mundo; SimpleChannel oferece pacotes entre servidor e cliente. A documentação exige cuidados com a thread principal e validação de dados recebidos do cliente.

A página de downloads Forge 1.20.1 consultada em 29/11/2026 exibe 47.4.29 como versão mais recente.

Fontes:
- Forge getting started: https://docs.minecraftforge.net/en/1.20.1/gettingstarted/
- Capabilities: https://docs.minecraftforge.net/en/1.20.1/datastorage/capabilities/
- SavedData: https://docs.minecraftforge.net/en/1.20.1/datastorage/saveddata/
- SimpleImpl: https://docs.minecraftforge.net/en/1.20.1/networking/simpleimpl/
- Downloads 1.20.1: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

## 5. Decisões

1. Um único mod/JAR; módulos separados só no código.
2. Forge 1.20.1 e Java 17.
3. Não depender de DBC, JRMCore, JBRA, DMZ ou addons.
4. Não copiar código, modelos, texturas, sons ou assets de terceiros.
5. Manter mecânicas de progressão do DBC como identidade, sem importar limites de dados como limites obrigatórios.
6. Usar long em quantidades persistentes que crescem.
7. Tornar espaço e planetas parte do gameplay principal.
8. Projetar multiplayer e servidor dedicado desde a primeira versão.


## 6. Pesquisa visual — texturas-base DBC e DragonMineZ

Esta seção separa a pesquisa externa da inspeção dos JARs fornecidos.

### DBC

O projeto DBC Reimagined é apresentado no Modrinth como um resource pack **16×** para a experiência clássica do Dragon Block C. A página mostra uma linguagem visual de Minecraft com volumes simples, paletas contidas, silhuetas fortes e texturas de roupas, NPCs, itens e equipamentos. Foi usado como referência de resolução e leitura em jogo, não como fonte de arquivos: https://modrinth.com/resourcepack/dbc-reimagined. <Cite refs={["turn102768search4","turn102768image0"]}/>

### DragonMineZ

A inspeção local do JAR DragonMineZ 2.0.2 enviado encontrou forte presença de mapas de entidade em 64×64 e 128×128, além de imagens menores em 16×16 e 32×32 para recursos compactos. Isso sustenta uma base 64×64 para skins e 128×128 para o rig de atores, sem necessidade de ampliar tudo para alta resolução. Os tamanhos foram observados nos arquivos enviados, não inferidos de screenshots.

A variante comunitária chamada DMZ HD Texturepack é anunciada como 512× ou superior. Ela não representa o alvo deste projeto: https://www.curseforge.com/minecraft/texture-packs/dmz-hd-texturepack. <Cite refs={["turn102768search2"]}/>

### Decisão visual DBZUR

- Skins UV do jogador: 64×64.
- Retratos, decalques faciais e atlas de cabelo: 64×64.
- NPCs/atores e fallbacks do renderer: 128×128.
- Pixel art com paletas limitadas, sombras por face, detalhes em clusters pequenos e sem filtros de suavização.
- Nenhuma textura do DBC, DMZ ou resource pack externo é importada ou adaptada.

A escolha favorece compatibilidade com os UVs, leitura em tela pequena e baixo custo de memória. O teste final de qualidade precisa ocorrer dentro do cliente Forge, porque um atlas validado em PNG ainda pode revelar erros de UV, escala ou sobreposição no renderer.
