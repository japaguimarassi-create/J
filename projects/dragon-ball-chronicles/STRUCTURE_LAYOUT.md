# Estruturas — escala, espaçamento e construção

## Escala base

Todas as medidas são em blocos Minecraft. O planejamento usa uma grade de 4 blocos: paredes principais, eixos e módulos começam alinhados nela. Medidas são largura × altura × profundidade. O tamanho da estrutura inclui paredes e beirais; a área reservada inclui circulação, terreno e acesso.

| Estrutura | Caixa principal / área reservada | Altura | Linguagem arquitetônica |
|---|---:|---:|---|
| Casa do Mestre Kame + ilha | 32×12×32 | 12 | casa compacta, telhado marcante, doca, jardim e palmeiras |
| Corporação Cápsula / distrito | 160×48×128 | 48 | edifícios arredondados, módulos brancos/azuis, pátios e vias largas |
| Plataforma do Kami | 56×28×56 | 28 | plataforma suspensa, palácio central e anexos |
| Torre do Karin | 20×240×20 | 240 | base pequena, eixo vertical estreito e templo no topo |
| Base avançada Red Ribbon | 88×28×72 | 28 | perímetro defensivo, hangar, comando, alojamento e torres |
| Vila Namekuseijin | 112×20×96 | 20 | casas orgânicas separadas, clareiras, caminhos e poço/piscina |
| Templo do Bills | 64×24×64 | 24 | plataforma limpa, templo central e anexos baixos |

## Distâncias regionais

As distâncias abaixo são medidas de borda a borda, exceto quando indicado:

- Casa do Kame até a costa mais próxima: 24 blocos de água livre.
- Casa do Kame até assentamento populado: pelo menos 320 blocos.
- Distrito da Corporação Cápsula até base Red Ribbon: pelo menos 640 blocos.
- West City até a base da Torre do Karin: pelo menos 1.800 blocos.
- Torre do Karin e projeção vertical do Kami: alinhamento vertical, diferença de altura planejada de 192 blocos.
- Vila Namekuseijin até outra vila: pelo menos 480 blocos.
- Centros de grandes assentamentos no mesmo planeta: referência de 1.200 blocos.
- Marco regional até marco secundário: pelo menos 256 blocos.

Isso cria zonas de exploração com leitura visual distinta, evita que construções grandes se encostem e dá espaço para estradas, terreno, rios e áreas naturais.

## Regras de ruas e circulação

- Caminho local: 5 blocos de largura.
- Estrada regional: 9 blocos.
- Avenida principal urbana: 15 blocos.
- Margem de pedestres: 2 blocos por lado.
- Intervalo mínimo entre casas de vila: 12–16 blocos.
- Intervalo mínimo entre edifícios urbanos: 8–12 blocos.
- Folga entre marcos grandes: 32 blocos, além das estradas.
- Espaço vertical livre entre volumes independentes: 12 blocos.

## Famílias de blocos

O objetivo é reutilizar materiais sem deixar as estruturas repetitivas. Cada família usa uma textura-base e ganha variação por acabamento, orientação, moldura, canto, pilar, tijolo e desgaste.

| Família | Blocos previstos | Aplicação |
|---|---|---|
| Coral Kame | plaster, brick, smooth | paredes, fundações e acabamento |
| Telhado Kame | red terrace tile, shingle | telhados, beirais e cumeeiras |
| Cápsula | composite, blue panel, white panel, blue trim | fachadas tecnológicas, janelas opacas e detalhes |
| Namekuseijin | carved stone, polished stone, stone brick, green clay | casas, pisos, muros baixos e elementos orgânicos |
| Red Ribbon | alloy, panel, warning | bases, hangares, torres e sinalização |
| Divina | sandstone, sandstone brick, pillar | templos, plataformas e colunas |

Os blocos-base já existentes permanecem como materiais centrais. A expansão acrescenta variantes funcionais; não cria dezenas de materiais quase iguais sem função arquitetônica.

## Construção modular

Toda estrutura será composta por peças separadas: fundação, piso, parede, canto, janela, porta, escada, coluna, beiral, telhado, decoração e terreno. Cada módulo deve ter dimensões explícitas, rotação e espelhamento. A construção deve ser oca onde houver interior jogável, com portas e janelas reais, e nunca apenas um cubo sólido.

A colocação precisa ser determinística, respeitar blocos não substituíveis e permitir rotação. Antes de gerar, o sistema reserva a caixa total e verifica estradas, água, relevo e outras estruturas.

## Ordem de produção

1. Família de blocos e paletas.
2. Protótipo em escala real da Casa do Kame.
3. Torre do Karin para validar estruturas altas.
4. Vila Namekuseijin para validar conjuntos de edifícios.
5. Base Red Ribbon para validar volumes industriais e perímetro.
6. Corporação Cápsula para validar um distrito urbano.
7. Kami e Templo do Bills como estruturas especiais.

## Escopo desta etapa

Esta etapa trata exclusivamente de arquitetura, dimensões, distâncias, materiais, módulos e posicionamento. Cabelo, Ki, transformações, combate e efeitos ficam fora desta implementação, conforme a ordem definida.
