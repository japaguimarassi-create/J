# Roadmap e gates de validação

## Fase 0 — Fundação

- [x] Definir Forge 1.20.1 / Java 17.
- [x] Criar branch isolada e estrutura inicial.
- [x] Definir política long para progressão.
- [x] Criar Capability inicial de progressão do jogador.
- [x] Adicionar testes unitários de saturação long.
- [ ] Obter primeiro build verde no GitHub Actions.
- [ ] Testar inicialização no client e servidor dedicado.

## Fase 1 — Núcleo de personagem

- [ ] Dados de raça, classe, linhagem e aparência.
- [ ] Seis atributos-base com armazenamento long.
- [ ] TP, experiência, níveis, potencial e custo progressivo.
- [ ] Sincronização por SimpleChannel.
- [ ] Persistência e cópia por morte/respawn testadas.
- [ ] Comandos administrativos de teste.

## Fase 2 — Fidelidade de gameplay DBC

- [ ] Ki, stamina, release e recuperação.
- [ ] Combate físico, voo, dash e defesa.
- [ ] Técnicas e ataques de Ki.
- [ ] Mestres e aprendizado de habilidades.
- [ ] Formas raciais e não raciais.
- [ ] Maestria e custos de manutenção.
- [ ] Scouter, grupos, missões e HUD.

## Fase 3 — Raças e biologia

- [ ] Human, Saiyan/Half-Saiyan, Namekian, Arcosian e Majin.
- [ ] Bio-Android, Glind/Kai, Yardratian, Cerealian e Tuffle.
- [ ] Hera, Demon e Angel como expansões configuráveis.
- [ ] Linhagens e herança de características.
- [ ] Fisiologia, longevidade e necessidades específicas.
- [ ] Testes de balanceamento por raça.

## Fase 4 — Ciclo de vida

- [ ] Infância, adolescência, adulto e idoso.
- [ ] Crescimento visual e hitbox apropriados.
- [ ] Ritmo de envelhecimento por raça.
- [ ] Gravidade e Câmara do Tempo influenciando idade/treino.
- [ ] Envelhecimento avançado, alertas e morte natural opcional.
- [ ] Descendência e geração configuráveis.

## Fase 5 — Universo e espaço

- [ ] Registro escalável de estrelas, sistemas e planetas.
- [ ] Navegação galáctica e rotas.
- [ ] Naves e controles de viagem.
- [ ] Gravidade, atmosfera, oxigênio, temperatura e radiação.
- [ ] Superfícies planetárias e geração sob demanda.
- [ ] Terra, Vegeta, Namekusei, Yardrat, Vampa, Cereal e Sadala.
- [ ] Estações, asteroides e destroços.

## Fase 6 — Dragões e eventos universais

- [ ] Esferas da Terra e Namekusei com ciclos persistentes.
- [ ] Super Radar com busca progressiva.
- [ ] Sete Super Esferas físicas no espaço.
- [ ] Transporte e armazenamento seguros.
- [ ] NPCs/pistas para palavras de invocação.
- [ ] Shenlong, Porunga e Super Shenlong.
- [ ] Desejos configuráveis e reinício de ciclo.
- [ ] Destruição/restauração planetária protegida.

## Fase 7 — Conteúdo final

- [ ] Sagas, eventos, chefes, NPCs e estruturas.
- [ ] Outro Mundo, Câmara do Tempo, mundos Kai e Reino Demoníaco.
- [ ] Editor interno de raças e formas.
- [ ] HUD, animações, modelos e efeitos.
- [ ] Compatibilidade opcional.
- [ ] Otimização e testes multiplayer.

## Critério para concluir uma fase

1. Compilação sem erros.
2. Testes unitários e de integração relevantes.
3. Salvamento/recarregamento validado.
4. Client e servidor dedicado validados.
5. Testes multiplayer quando houver sincronização.
6. Testes de overflow para longs envolvidos.
7. Nenhum conteúdo obrigatório dependente de addon externo.
