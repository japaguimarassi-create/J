# Sistemas implementados e estado de validação

## Implementado no código

- Estatísticas persistentes de progressão com long, identidade de raça/classe/forma e NBT versionado.
- Soma e multiplicação saturadas e custo progressivo de treino sem overflow.
- Serviço de treino com verificação de TP, lista autorizada de atributos e recálculo de poder.
- Seleção de raça validada no catálogo; aplica atributos-base, atualiza reservas/regen de Ki e stamina e recalcula poder.
- Compatibilidade inicial de transformações pela família racial; Half-Saiyan está associado à família Saiyajin.
- Consumo atômico de Ki/stamina e regeneração limitada por máximo, com intervalo configurável.
- Verificação inicial de transformação por catálogo, família racial, poder e maestria; custo de manutenção.
- Execução inicial de técnica no servidor com alvo vivo próximo, alcance, requisito de poder, cooldown, recursos e dano escalonado.
- Contadores de idade biológica/tempo de vida e opção de morte natural desativada por padrão.
- Na morte natural habilitada, a próxima geração começa com idade biológica zerada, contador de geração incrementado, forma ativa removida e Ki/stamina restaurados; tempo total de vida e atributos acumulados são preservados.
- Pacote SimpleChannel para sincronização do estado do jogador ao entrar, renascer, mudar de dimensão e durante atualizações periódicas.
- Comandos de perfil, catálogo, raça, treino, transformação, técnica, ciclo de Esferas e concessão administrativa de TP.
- Ledger persistente das sete Esferas no SavedData do Overworld: ciclo, dimensão, posição, coleta única e UUID do coletor.
- Coleta de esfera validada pelo servidor por dimensão e proximidade; avanço de ciclo bloqueado até as sete coletas.
- Testes unitários de ciclo, coleta duplicada, IDs inválidos e restauração NBT executados com sucesso na CI #119.
- Parser, validador, catálogo imutável e recarga de definições datapack.
- 911 definições JSON preenchidas em 13 categorias, incluindo 15 perfis de atores; o validador Gradle verifica contagens, categorias e campos obrigatórios.

## Conteúdo somente em dados

A existência de JSON não significa que o sistema completo já seja jogável:

- Registros de planetas ainda não geram dimensões ou terrenos planetários.
- Missões e eventos ainda não possuem uma máquina completa de campanha/agendamento.
- Desejos não implementam entidades físicas de Esferas do Dragão, radar, invocação ou dragões.
- Receitas ainda não registram todos os itens de saída ou bancadas personalizadas.
- Etapas de vida ainda não alteram aparência/hitbox nem implementam nascimento/árvore familiar.
- Metadados híbridos e de linhagem ainda não aplicam herança genética ou o bônus de potencial no gameplay.

## Pendente de integração e gameplay

- Testar inicialização em cliente e servidor dedicado, login, morte/respawn e troca de dimensão.
- Testes reais de sincronização multiplayer e robustez para pacotes malformados.
- HUD, tela de criação, aparência racial, modelos, animações e efeitos.
- Projéteis, feixes, reações, carga, esquiva, bloqueio, voo e confrontos de Ki.
- Curvas completas de maestria, efeitos especiais de técnicas e balanceamento.
- Habilidades exclusivas por raça, herança híbrida, árvore familiar e adaptação biológica.
- Estágios de idade visuais, hitboxes, família e descendência.
- Geração de planetas, navegação galáctica, naves, pouso e regras ambientais.
- Entidades físicas e itens das Esferas do Dragão, geração/distribuição, radares, transporte, pistas e invocação.
- NPCs, mestres no mundo, missões, sagas, chefes e campanha.
- Registro dos itens/blocos de receita e estações de crafting.

## Política de validação

A execução GitHub Actions #119, commit 82a834b6054f2dfa8c7beb3dacc26aa4fd229b76, concluiu com sucesso depois da implementação do ledger. O log confirma BUILD SUCCESSFUL, testes automatizados aprovados, 911 definições em 13 categorias e 289 arquivos visuais validados. O JAR foi enviado como artifact dbzur-forge-1.20.1: https://github.com/japaguimarassi-create/J/actions/runs/46306597148. Isso comprova compilação e testes automatizados, mas não inicialização dentro do cliente nem servidor dedicado.

Um build Gradle bem-sucedido valida compilação e testes automatizados. O gate do catálogo valida quantidade e formato JSON. Nenhum dos dois prova funcionamento dentro do Minecraft. Cliente e servidor dedicado precisam ser iniciados e exercitados antes de marcar esses sistemas como testados no jogo.
