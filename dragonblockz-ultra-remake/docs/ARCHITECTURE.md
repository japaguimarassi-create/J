# Arquitetura do Ultra Remake

## Princípio

Um único mod Forge e um único JAR. Os domínios abaixo são módulos internos, não addons separados.

| Domínio | Responsabilidade |
|---|---|
| Core | ciclo de vida, identificadores, regras e configurações |
| Character | criação, aparência, raça, classe, linhagem e estado |
| Progression | atributos, poder, XP, TP, potencial, treino e maestria |
| Content | definições datapack validadas e snapshots |
| Ki | energia, reservas, custos, recuperação e assinaturas |
| Combat | dano, colisão, defesa, esquiva, voo e confrontos de energia |
| Techniques | técnicas aprendidas, criadas, configuradas e executadas |
| Forms | transformações, requisitos, maestria, multiplicadores e manutenção |
| Life | idade, crescimento, longevidade, família e morte natural |
| Universe | planetas, luas, órbitas, estrelas, galáxias e regiões |
| Spaceflight | naves, viagem, navegação, combustível e suporte de vida |
| World | dimensões, biomas, estruturas, geração e restauração |
| Dragon | conjuntos de esferas, radares, dragões, invocação e desejos |
| Story | sagas, eventos, mestres, missões, NPCs e chefes |
| Social | grupos, alianças, rivalidades e multiplayer |
| Client | HUD, telas, animações, modelos, renderização e efeitos |
| ServerServices | homes, warps, spawn, TPA, viagens seguras e políticas administrativas configuráveis |
| Compatibility | adaptadores opcionais sem dependências obrigatórias |

## Estado do jogador

A Capability do jogador é a fonte persistente de verdade. Estatísticas de progressão usam long. O esquema atual contém raça, classe, forma ativa e uma tabela de estatísticas long. A cópia da morte preserva o estado do jogador; a troca de dimensão não deve sobrescrever a capability de destino. Pacotes SimpleChannel sincronizam o estado ao entrar, renascer, mudar de dimensão e após alterações no servidor.

## Mecânicas orientadas a dados

As definições JSON ficam em data/dbzur/dbzur/<categoria>/<id>.json. Um listener de recarga de recursos Forge valida cada definição e publica snapshots imutáveis indexados por categoria e ResourceLocation. As 13 categorias atuais são raças, classes, formas, técnicas, planetas, missões, mestres, traços, desejos, etapas de vida, receitas, eventos e atores.

O catálogo atual contém 911 definições preenchidas: 24 raças, 24 classes, 128 formas, 256 técnicas, 64 planetas, 128 missões, 64 mestres, 64 traços, 32 desejos, 16 etapas de vida, 64 receitas, 32 eventos e 15 perfis de atores. A tarefa Gradle validateMechanicsCatalog verifica as contagens, categorias e campos obrigatórios. A validação estrutural não substitui a validação semântica de todos os intervalos e referências cruzadas. Um registro de dados é um contrato de conteúdo: ele não significa que a entidade, gerador de dimensão, interface ou agendador correspondente esteja concluído.

## Autoridade do gameplay

O servidor é autoritativo. Ações do cliente são pedidos, não resultados finais. Progressão, TP, Ki, stamina, desbloqueios de formas, cooldowns, dano e idade são alterados apenas no servidor. Pacotes são versionados e o manipulador do cliente atualiza apenas a cópia do jogador local.

## Persistência do mundo

Registro universal de planetas, ciclos de Esferas do Dragão, descobertas, restauração de mundo e eventos usa SavedData no Overworld quando precisa sobreviver à troca de dimensão. O primeiro ledger de Esferas já persiste número do ciclo, dimensão, posição, estado de coleta e UUID do coletor para cada uma das sete esferas. O ciclo só avança quando as sete entradas do ciclo atual estão coletadas. Alterações chamam setDirty. O registro atual é uma fundação de estado e comandos: ainda não cria entidades físicas, itens, radar ou geração automática.

## Espaço sem carregar uma galáxia inteira

Espaço é uma camada de navegação escalada. Metadados de estrelas, planetas, órbitas e rotas permanecem descarregados até serem necessários. Ao se aproximar de um planeta, uma transição leva a uma dimensão de superfície. Chunks de superfície são gerados apenas próximos aos jogadores ativos. Asteroides, estações e destroços surgem sob demanda.

## Consistência das Esferas

Cada conjunto terá um identificador de ciclo, origem e sete posições/entidades autoritativas. O ledger do servidor impedirá duplicações entre saves, chunks descarregados e reinicializações. Super Esferas serão entidades físicas no espaço; o radar revelará regiões progressivamente mais precisas. Transporte e invocação exigirão validação do servidor.

## Desempenho

- Evitar milhares de entidades planetárias carregadas.
- Executar sistemas globais em intervalos controlados.
- Nunca varrer dimensões inteiras para localizar esferas.
- Usar índices espaciais e consultas regionais.
- Sincronizar deltas em vez de estado completo a cada tick.
- Isolar renderização cliente do carregamento do servidor dedicado.
- Validar singleplayer e servidor dedicado separadamente.


## Modelos e atores integrados

O domínio de atores mantém uma entidade persistente orientada a perfis para mestres, NPCs, aliados e inimigos. Atores devem alimentar objetivos de missões, diálogos, facções, combate e eventos por identificadores estáveis. O perfil define identidade, facção, raça, modelo, atributos, hostilidade, diálogo e recursos anatômicos. O renderer cliente mantém geometria articulada e animações compartilhadas; novos tipos de anatomia devem ser adicionados como partes do rig e ativados por perfil, evitando duplicação de IA e entidades.

Corpos planetários visuais usam uma entidade sincronizada própria e uma malha esférica UV procedural no renderer cliente. O identificador do planeta é persistido e sincronizado, e seleciona material e escala. Esse objeto visual não deve ser confundido com dimensão jogável, geração de terreno ou simulação orbital, que precisam ser integradas ao domínio Universe/World.
