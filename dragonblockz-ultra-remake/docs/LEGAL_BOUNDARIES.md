# Limites de propriedade intelectual

Este repositório público contém uma implementação independente.

## DBC e JRMCore

Os JARs DBC 1.4.85 e JRMCore 1.3.51 fornecidos como referência contêm LICENSE.TXT. O texto limita modificação e redistribuição de código/binários sem permissão escrita e proíbe o uso de código, texturas, sons e outros recursos como base de mods. O uso privado de referência não equivale a autorização de publicação.

A página atual de termos da JinGames também informa que seus mods/recursos não podem ser usados como base de outros mods e restringe redistribuição. Portanto, este repositório não inclui:
- código extraído ou decompilado de DBC/JRMCore;
- classes copiadas ou adaptadas dos JARs;
- texturas, modelos, sons, animações ou outros assets do DBC;
- arquivos binários originais ou modificados;
- recursos JBRA ou de addons sem licença/autorização compatível.

Uma portação literal baseada no código original exige autorização escrita dos titulares. Sem essa autorização, o projeto segue uma implementação independente baseada em funcionalidades gerais descritas em documentação pública.

## DMZ e addons

DMZ, DMZ Plus, Generations, DBC Additions, DBC Reforged e outros projetos são referências de funcionalidades. Nenhum código, modelo, textura, som ou arquivo de seus repositórios/JARs será incorporado sem verificar a licença específica e respeitar seus termos.

## Identidade

Este é um projeto fan-made e não oficial. Não existe afiliação, aprovação ou patrocínio dos titulares de Dragon Ball, JinGames, DragonMineZ, Mojang ou Microsoft.

## Fontes legais

- Termos atuais JinGames: https://main.jingames.net/license/
- Página oficial do DBC: https://main.jingames.net/minecraft-mods/dragon-block-c/
- Página DBC no CurseForge (All Rights Reserved): https://www.curseforge.com/minecraft/mc-mods/jingames-dragon-block-c/license


## Uploaded reference mods and libraries

The uploaded DragonMineZ, DMZ Super, ExtraQuests, ExtraLib, FTB, GeckoLib and TerraBlender JARs were inspected as reference materials only. Their code, classes, binaries, models, textures, sounds, animations, mixins and other resources are not copied or adapted into this project.

The inspected metadata identifies different terms across these projects: DragonMineZ and DMZ Super use GPL-family licensing; FTB Quests, Teams, Chunks, Essentials and Library identify All Rights Reserved terms; ExtraQuests and ExtraLib identify MIT; GeckoLib identifies MIT; TerraBlender identifies LGPL-3.0-only. Exact version and dependency details are recorded in `docs/REFERENCE_MODS_AUDIT.md`.

The Ultra Remake continues to target one JAR with no required gameplay mods beyond Forge. A future optional compatibility adapter may call a supported external API when that mod is installed, but the core gameplay must continue to work without it. Optional integration does not authorize copying the other project's source or assets.
