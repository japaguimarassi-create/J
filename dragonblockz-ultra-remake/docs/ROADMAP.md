# Roadmap e gates de validação

## Fase 0 — Fundação

- [x] Projeto Forge 1.20.1 / Java 17.
- [x] Branch isolada e estrutura inicial.
- [x] Política de progressão com long.
- [x] Capability de jogador e serialização NBT.
- [x] Workflow de build no GitHub Actions.

## Fase 1 — Personagem e progressão

- [x] Estatísticas long e identidade de raça, classe e forma ativa.
- [x] NBT com versão de esquema.
- [x] Aritmética saturada e custo progressivo de TP.
- [x] Serviço inicial de treino e transação de TP.
- [x] Consumo e regeneração básicos de Ki/stamina.
- [x] Definições de raça, classe, forma e técnica em datapack.
- [ ] Revisão técnica e teste em cliente/servidor dedicado.
- [ ] Persistência e sincronização após morte, relog e viagem dimensional.
- [ ] Tela completa de criação e aparência.

## Fase 2 — Combate e transformações

- [x] Verificação inicial de requisitos de transformação.
- [x] Primeira execução de técnica no servidor com custo e cooldown.
- [ ] Entidades de projéteis, feixes, reações, carga, esquiva, bloqueio e voo.
- [ ] Biblioteca completa de técnicas e passivas raciais.
- [ ] HUD, scouter e feedback de combate.
- [ ] Balanceamento PvP/PvE multiplayer.

## Fase 3 — Raças e biologia

- [x] Definições para raças clássicas e famílias adicionais.
- [ ] Regras especiais por raça além de atributos iniciais.
- [ ] Herança híbrida e árvore genealógica.
- [ ] Fusões e absorção.
- [ ] Desbloqueios e identidade visual raciais.
- [ ] Tolerância ambiental e fisiologia.

## Fase 4 — Ciclo de vida

- [x] Contadores persistentes de idade e vida.
- [x] Morte natural configurável, desativada por padrão.
- [x] Definições de etapas de vida.
- [ ] Transições de idade, crescimento e aparência.
- [ ] Hitboxes, família e descendentes.
- [ ] Câmara do Tempo e longevidade racial.

## Fase 5 — Universo e espaço

- [x] Definições de planetas e satélites.
- [ ] Registro universal persistente via SavedData.
- [ ] Dimensões, biomas, estruturas e geração.
- [ ] Naves, rotas e pouso.
- [ ] Gravidade, atmosfera, oxigênio, temperatura e radiação.
- [ ] Estações, asteroides e destroços.

## Fase 6 — Dragões

- [x] Catálogo de desejos e parâmetros de ciclos.
- [ ] Entidades físicas e ledger de sete esferas.
- [ ] Scouters e busca regional.
- [ ] Sete Super Esferas físicas no espaço.
- [ ] Transporte, pistas, invocação e dragões.
- [ ] Desejos validados pelo servidor e reinício de ciclo.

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
