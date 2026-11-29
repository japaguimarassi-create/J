# Arquitetura do Ultra Remake

## Princípio

Um único mod Forge e um único JAR. Os módulos abaixo são divisões internas do código, não addons separados.

| Domínio | Responsabilidade |
|---|---|
| Core | ciclo de vida, identificadores, dados e regras globais |
| Character | criação, aparência, raça, classe, linhagem e estado |
| Progression | atributos, poder, XP, TP, potencial, treino e maestria |
| Ki | energia, reserva, gasto, recarga, controle e assinaturas |
| Combat | golpes, colisões, defesa, esquiva, voo e confrontos de Ki |
| Techniques | técnicas aprendidas, criadas, configuradas e executadas |
| Forms | transformações, requisitos, domínio, multiplicadores e manutenção |
| Life | idade, crescimento, longevidade, família e morte natural |
| Universe | planetas, luas, órbitas, estrelas, galáxias e regiões |
| Spaceflight | naves, viagem, navegação, combustível e suporte de vida |
| World | dimensões, biomas, estruturas, geração e destruição/restauração |
| Dragon | conjuntos de esferas, radar, dragões, invocação e desejos |
| Story | sagas, eventos, mestres, missões, NPCs e chefes |
| Social | grupos, alianças, rivalidades e regras multiplayer |
| Client | HUD, telas, animações, modelos, renderização e efeitos |
| Compatibility | adaptadores opcionais, sem dependência obrigatória |

## Autoridade e segurança multiplayer

O servidor é a autoridade de gameplay. O cliente envia intenções, não resultados: não pode decidir seu poder, TP, Ki, idade, dano, transformação ou localização válida de esfera.

Pacotes de rede devem validar remetente, limites, estado atual e distância antes de modificar o mundo. Pacotes devem executar alterações na thread principal pelo mecanismo de enfileiramento do Forge.

## Persistência

### Dados por jogador

A fundação usa uma Capability de jogador para progressão. Valores são serializados em NBT como longs. A Capability deve sobreviver a morte/respawn por cópia explícita e ser sincronizada ao cliente por pacotes versionados.

### Dados globais

Registro de planetas, ciclos de Esferas do Dragão, estado de destruição/restauração, descobertas globais e eventos persistentes ficam em SavedData anexado ao Overworld quando precisam sobreviver à troca de dimensões.

### Entidades e estruturas

Naves, estações, altares, radares e entidades especiais têm dados próprios. Identidades persistentes usam UUID/ResourceLocation, não índices inteiros frágeis.

## Espaço sem carregar uma galáxia inteira

O espaço será uma camada de navegação escalada. O sistema mantém metadados de estrelas, planetas, órbitas e rotas sem gerar chunks de todo o universo. Aproximar-se de um planeta inicia transição para sua dimensão de superfície.

Cada planeta tem identificador estável, estrela hospedeira, raio lógico, gravidade, atmosfera, temperatura, radiação, biomas, estruturas, recursos e regras de sobrevivência.

A viagem deve ser determinística e salvável. A geração é sob demanda e limitada à região próxima. Destroços, asteroides e estações só são materializados quando necessário.

## Esferas do Dragão

Cada conjunto tem identificador de ciclo, origem e exatamente sete posições/entidades válidas. O servidor mantém o ledger autoritativo para evitar duplicações após salvar, descarregar chunks ou reiniciar o servidor.

As Super Esferas são entidades físicas encontráveis na camada espacial. O radar aponta regiões e assinaturas progressivamente mais precisas, sem revelar instantaneamente a coordenada exata. Transporte e invocação são validados pelo servidor.

## Balanceamento e matemática

Multiplicadores de raça e forma são definidos por dados/configuração. Valores internos podem ser longs, mas fórmulas de combate precisam de aritmética com overflow controlado e curvas de crescimento. Não multiplicar longs diretamente sem checagem.

Os valores originais documentados do DBC são baseline, não limites imutáveis. O Ultra Remake permite progressão maior com soft caps, custos crescentes e resistência/dano calibrados.

## Desempenho

- Não manter milhares de entidades planetárias carregadas.
- Atualizar sistemas globais em intervalos controlados.
- Evitar varrer dimensões inteiras para localizar esferas.
- Usar índices espaciais e consultas por região.
- Sincronizar deltas, não todo o estado a cada tick.
- Manter renderização espacial com níveis de detalhe.
- Separar código cliente do código servidor.
- Testar mundos dedicados e singleplayer desde cedo.
