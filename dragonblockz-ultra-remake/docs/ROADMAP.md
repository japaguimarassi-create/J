# Roadmap e gates de validação

## Fase 0 — Fundação

- [x] Projeto Forge 1.20.1 / Java 17.
- [x] Branch isolada e estrutura inicial.
- [x] Política de progressão com long.
- [x] Capability de jogador e serialização NBT.
- [x] Workflow de build no GitHub Actions.

## Fase 1 — Personagem e progressão

- [x] Estatísticas long e identidade de raça, classe e forma ativa.
- [x] NBT com versão de esquema e compatibilidade estrutural com dados anteriores.
- [x] Aritmética saturada e custo progressivo de TP.
- [x] Serviço inicial de treino e transação de TP.
- [x] Consumo e regeneração básicos de Ki/stamina, com intervalo configurável.
- [x] Seleção de raça por catálogo, atributos-base, reservas e recálculo de poder.
- [x] Definições de raça, classe, forma e técnica em datapack.
- [ ] Revisão técnica do ciclo completo e teste real em cliente/servidor dedicado após morte, relog e viagem dimensional.
- [x] Implementação no código de persistência e hooks de sincronização para login, respawn, troca de dimensão e atualizações periódicas.
- [ ] Tela completa de criação e aparência.

## Fase 2 — Combate e transformações

- [x] Verificação inicial de requisitos de transformação.
- [x] Compatibilidade inicial de formas por família racial, incluindo Half-Saiyan/Saiyajin.
- [x] Primeira execução de técnica no servidor com alvo, alcance, custo e cooldown.
- [ ] Entidades de projéteis, feixes, reações, carga, esquiva, bloqueio e voo.
- [ ] Biblioteca completa de efeitos de técnicas e passivas raciais.
- [ ] HUD, scouter e feedback de combate.
- [ ] Balanceamento PvP/PvE multiplayer.

## Fase 3 — Raças e biologia

- [x] Definições para raças clássicas e famílias adicionais.
- [x] Seleção inicial de raça e aplicação de atributos-base.
- [ ] Regras especiais por raça além de família e atributos iniciais.
- [ ] Herança híbrida e árvore genealógica.
- [ ] Fusões e absorção.
- [ ] Identidade visual racial e bônus de potencial por linhagem.
- [ ] Tolerância ambiental e fisiologia em jogo.

## Fase 4 — Ciclo de vida

- [x] Contadores persistentes de idade e vida.
- [x] Morte natural configurável, desativada por padrão.
- [x] Nova geração após morte natural: idade reinicia, geração aumenta, reservas são restauradas.
- [x] Definições de etapas de vida.
- [ ] Transições de idade, crescimento e aparência.
- [ ] Hitboxes, família e descendentes.
- [ ] Câmara do Tempo e longevidade racial refinada.

## Fase 5 — Universo e espaço

- [x] Definições de planetas e satélites.
- [x] Ledger persistente de ciclos das sete Esferas via SavedData no Overworld.
- [ ] Registro universal de planetas, estrelas, órbitas e descobertas via SavedData.
- [ ] Dimensões, biomas, estruturas e geração.
- [ ] Naves, rotas e pouso.
- [ ] Gravidade, atmosfera, oxigênio, temperatura e radiação.
- [ ] Estações, asteroides e destroços.

## Fase 6 — Dragões

- [x] Catálogo de desejos e parâmetros de ciclos.
- [x] Ledger autoritativo de sete posições, ciclo, coleta e UUID do coletor, persistido no mundo.
- [x] Comandos de status, registro administrativo e coleta por proximidade/dimensão.
- [ ] Entidades físicas das esferas, itens de inventário e geração distribuída.
- [ ] Scouters e busca regional.
- [ ] Sete Super Esferas físicas no espaço.
- [ ] Transporte, pistas, invocação e dragões.
- [ ] Desejos validados pelo servidor e reinício de ciclo integrado ao sistema de desejos.

## Fase 7 — História e integração

- [x] Definições de missões, mestres, traços, receitas e eventos.
- [ ] Máquina de estados de missões e NPCs.
- [ ] Mestres no mundo, diálogos e lições.
- [ ] Chefes, sagas e campanha.
- [ ] Registro de itens/blocos e bancadas de receita.
- [ ] HUD, telas, modelos, animações e sons.
- [ ] Adaptadores opcionais e validação de desempenho.

## Gates de validação

1. Compilar com JDK 17 e Forge 47.4.29.
2. Testes unitários/de integração do subsistema.
3. Testar salvamento e recarga NBT.
4. Iniciar cliente e servidor dedicado.
5. Validar multiplayer em recursos sincronizados.
6. Testar overflow e pacotes inválidos.
7. Não depender de addon externo obrigatório.
8. Documentação fiel à funcionalidade comprovada.

## Validação automatizada mais recente

- Commit: 82a834b6054f2dfa8c7beb3dacc26aa4fd229b76
- Workflow #119: https://github.com/japaguimarassi-create/J/actions/runs/46306597148
- Resultado: BUILD SUCCESSFUL
- Catálogo: 911 definições verificadas em 13 categorias, incluindo 15 perfis de atores.
- Recursos visuais: 289 arquivos verificados em cinco grupos.
- Artifact: https://github.com/japaguimarassi-create/J/actions/runs/46306597148/artifacts/15328530680
- Teste dentro do cliente Minecraft e servidor dedicado: ainda pendente.
- Ledger de Esferas e testes unitários: incluídos na execução #119 e aprovados pela CI.