# Aparência e texturas de personagens

A aparência usa pixel art de baixa resolução e geometria cúbica nativa do Minecraft. O objetivo é manter a leitura visual clara em jogo, sem texturas HD, imagens suavizadas ou dependência de resource pack.

## Direções visuais

- **Classic:** uniformes de artes marciais, tecidos quentes, insígnias simples e silhuetas limpas.
- **Z:** armaduras de combate, uniformes militares, scouters, contraste escuro e acentos orgânicos.
- **GT:** tons mais escuros e saturados, detalhes bestiais/mecânicos e metais foscos.
- **Super:** azuis celestiais, dourados, armaduras refinadas e acentos divinos.

São temas cromáticos originais. Não há cels, artes oficiais, texturas DBC/DMZ ou arquivos extraídos de jogos.

## Atlas e dimensões

- 24 raças com 4 skins UV cada: **96 skins 64×64**.
- 24 raças com 4 retratos cada: **96 retratos 64×64**.
- 15 perfis de ator com 4 eras: **60 atlas 128×128**.
- **18 atlas-base 128×128** para caminhos de fallback do renderer.
- **36 decalques faciais 64×64** e um atlas de cabelo/acessórios 64×64.
- Total: **307 PNGs** originais.

O atlas de jogador mantém transparência nas regiões UV vazias. Os modelos usam geometria própria para antenas Namekianas, chifres, halos, tentáculo Majin, cauda Saiyajin, cabelo e acessórios. Os atores compartilham um rig e recebem anatomia/equipamentos pelo perfil.

## Criador de personagem

Pressione **K** dentro do mundo para abrir o criador visual (tecla rebindável em Controles). A tela exibe 24 retratos, quatro eras e opções de rosto e cabelo. A aparência é armazenada na capability e sincronizada pelo servidor.

Comandos:
- `/dbzur race <race_id>`
- `/dbzur appearance era <classic|z|gt|super>`
- `/dbzur appearance face <1-2> <1-3> <1-6>`
- `/dbzur appearance hair <1-8> <1-8>`
- `/dbzur appearance reset`

## Pipeline

`tools/generate_visual_assets.py` gera e valida 307 PNGs antes do Gradle. O fluxo verifica contagens, dimensões, RGBA, paletas de 5 a 256 cores, áreas não vazias e transparência dos atlas UV. Todos os recursos são gerados pelo próprio projeto e podem ser regenerados sem baixar ou importar arquivos de terceiros.
