# Guia de estilo visual — DBZ Ultra Remake

## Objetivo

Criar uma identidade visual reconhecível como um mod de Minecraft inspirado na linguagem de DBC/DMZ, mantendo resolução-base, textura pixelada e boa leitura em aparelhos modestos. O alvo é uma arte limpa de jogo, não uma apresentação HD.

## Referência técnica observada

- DBC Reimagined é apresentado como pack 16× para o ecossistema clássico do Dragon Block C.
- Nos JARs enviados do DragonMineZ, texturas de entidades aparecem com frequência em 64×64 e 128×128; ícones e recursos pequenos também usam 16×16/32×32.
- A variante DMZ HD de 512× ou superior está fora do escopo deste projeto.
- Os atlas do Ultra Remake usam UVs compatíveis com os modelos próprios, e não copiam mapas de textura dos mods de referência.

## Resoluções oficiais do projeto

| Tipo | Dimensão |
|---|---:|
| Skin do jogador | 64×64 |
| Retrato de raça | 64×64 |
| Decalque facial | 64×64 |
| Atlas de cabelo/acessórios | 64×64 |
| Atlas de NPC/ator | 128×128 |
| Textura-base de fallback | 128×128 |

Não aumentar essas dimensões sem uma necessidade comprovada no modelo ou no UV.

## Linguagem de pixel art

- Contorno formado por sombra de borda, não por linhas pretas contínuas em todo o sprite.
- Luz no topo e frente; sombra coerente em faces laterais e inferiores.
- Paleta de cada raça mantém tom de pele, cabelo, cor principal, cor de destaque e cor escura.
- Roupa tem blocos de material, costuras, cintos, placas, luvas e botas legíveis sem ruído de pixels.
- Identidade racial vem de cor, silhueta e marcas: antenas, chifres, espinhos, tentáculos, caudas, halos e padrões.
- Transformações devem alterar elementos selecionados e efeitos, não substituir indiscriminadamente a textura completa por imagens de alta resolução.
- O visual de era modifica acentos e roupa sem apagar a identidade da raça.

## Critérios de aceitação

1. Resolução e layout UV corretos para o modelo que consome a textura.
2. Paleta limitada e sem ruído aleatório não reprodutível.
3. Transparência correta em UVs sem superfície.
4. Silhueta e diferenças raciais distinguíveis no retrato de 64×64.
5. Nenhuma dependência de pack externo ou download durante o build.
6. Verificação em cliente Minecraft antes de declarar o visual validado em jogo.
