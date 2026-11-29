# Sistemas implementados e estado de validação

## Implementado no código

- Estatísticas persistentes de progressão com long e identidade do personagem.
- Serialização NBT versionada.
- Soma e multiplicação saturadas e custo progressivo de treino sem overflow.
- Serviço de treino com verificação de TP e lista autorizada de atributos.
- Consumo atômico de Ki/stamina e regeneração limitada por máximo.
- Verificação inicial de transformação por catálogo, família racial, poder e maestria; custo de manutenção.
- Execução inicial de técnica no servidor com alcance, poder, cooldown e custo de recursos.
- Contadores de idade biológica/tempo de vida e opção de morte natural desativada por padrão.
- Pacote SimpleChannel para sincronização do estado do jogador.
- Comandos de perfil, catálogo, raça, treino, transformação, técnica e concessão administrativa de TP.
- Parser, validador, catálogo imutável e recarga de definições datapack.
- 896 definições JSON preenchidas e validador Gradle de contagem e estrutura.

## Conteúdo somente em dados

As categorias abaixo são definições para sistemas futuros. A existência de JSON não significa que o sistema completo já seja jogável:

- Registros de planetas ainda não geram dimensões ou terrenos planetários.
- Missões e eventos não possuem ainda uma máquina completa de campanha/agendamento.
- Desejos não implementam entidades físicas de Esferas do Dragão, radar, invocação ou dragões.
- Receitas ainda não registram todos os itens de saída ou bancadas personalizadas.
- Etapas de vida ainda não alteram aparência/hitbox nem implementam nascimento e linhagem.

## Pendente de integração e gameplay

- Testar inicialização em cliente e servidor dedicado, login, morte/respawn e troca de dimensão.
- HUD, tela de criação, aparência racial, modelos, animações e efeitos.
- Projéteis, feixes, reações, carga, esquiva, bloqueio, voo e confrontos de Ki.
- Curvas completas de maestria e balanceamento de técnicas.
- Habilidades raciais, híbridos, herança e adaptação biológica.
- Estágios de idade visuais, hitboxes, família e descendência.
- Geração de planetas, navegação galáctica, naves e regras ambientais.
- Conjuntos físicos de Esferas do Dragão, radares, ledger e invocação.
- NPCs, mestres no mundo, missões, sagas, chefes e campanha.
- Testes multiplayer, pacotes malformados e compatibilidade de saves antigos.

## Política de validação

Um build Gradle bem-sucedido valida compilação e testes automatizados. O gate do catálogo valida quantidade e formato JSON. Nenhum dos dois prova funcionamento dentro do Minecraft. Cliente e servidor dedicado precisam ser iniciados e exercitados antes de marcar esses sistemas como testados no jogo.
