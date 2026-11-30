# Créditos e proveniência dos recursos visuais

## Origem dos PNGs

Todos os 307 PNGs visuais gerados para o Ultra Remake são produzidos por `tools/generate_visual_assets.py`, com paletas, desenho e organização de UV próprios do projeto.

Nenhum pixel, atlas, sprite, textura ou imagem é importado de DBC, JRMCore, DragonMineZ, DMZ Super, FTB, GeckoLib, TerraBlender ou resource packs externos. Os arquivos enviados pelo usuário foram inspecionados como referência técnica e visual; não foram copiados, extraídos para o mod ou incorporados.

## Inventário

| Recurso | Quantidade | Dimensão | Uso |
|---|---:|---:|---|
| Texturas-base de atores legados | 18 | 128×128 | Fallback do renderer de atores |
| Atlas de NPCs, inimigos, aliados e mestres | 60 | 128×128 | 15 perfis × 4 eras |
| Skins UV das raças | 96 | 64×64 | 24 raças × 4 eras |
| Retratos de seleção | 96 | 64×64 | 24 raças × 4 eras |
| Decalques faciais | 36 | 64×64 | 2 narizes × 3 bocas × 6 olhos |
| Atlas de cabelo/acessórios | 1 | 64×64 | Cabelo e partes adicionais |
| **Total** | **307** | — | — |

## Referências visuais estudadas

- **DBC / DBC Reimagined:** referência da linguagem pixel art 16×, leitura de cores, roupa, itens e silhuetas do ecossistema clássico. O pack é documentado como 16× no Modrinth; seus arquivos não são usados no projeto: https://modrinth.com/resourcepack/dbc-reimagined
- **DragonMineZ 2.0.2 enviado:** inspeção local de dimensões e estrutura de PNGs revelou uso recorrente de 64×64 e 128×128 para recursos de entidades, além de 16×16 e 32×32 para ícones e itens. Isso orientou as dimensões-base, não a reutilização de imagens.
- **DMZ HD Texturepack:** listado como 512× ou superior; não foi usado porque o objetivo é a resolução normal do mod, não texturas HD: https://www.curseforge.com/minecraft/texture-packs/dmz-hd-texturepack

## Princípios de desenho

- Paletas curtas, com sombras por face e contraste suficiente para leitura em escala de jogo.
- Pixel art sem interpolação bilinear, upscale ou filtro de suavização.
- UV de Minecraft 64×64 para personagens e atlas 128×128 para o rig personalizado de atores.
- Marcas visuais específicas para Namekianos, Arcosianos, Saiyajins, Majins, Bio-Androids, entidades divinas e demais linhagens.
- Quatro direções de arte cromática (Classic, Z, GT e Super), sem copiar uniformes, personagens ou sprites oficiais.
- Transparência mantida nas regiões UV não utilizadas das skins do jogador.

## Reprodutibilidade e validação

O gerador é determinístico. Cada execução recria os diretórios de imagens geradas e valida número de arquivos, dimensões, modo RGBA, pixels não transparentes, paletas limitadas e transparência obrigatória das regiões UV não utilizadas. O workflow executa o gerador antes do Gradle e publica as imagens geradas na branch de trabalho após o build passar.

A resolução-base é deliberada. Nenhuma textura HD é exigida ou incluída.
