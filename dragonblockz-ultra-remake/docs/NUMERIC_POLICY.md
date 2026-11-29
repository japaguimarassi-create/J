# Política numérica — long como padrão de progressão

## Regra principal

Toda quantidade persistente de gameplay que pode crescer muito deve usar Java `long` (64 bits), não `int` (32 bits).

O modelo de personagem usa longs para:
- Battle Power / poder de combate.
- Experiência de progressão.
- Training Points.
- Ki atual e máximo.
- Energia divina e energia especial.
- Força, destreza, constituição, vontade, mente e concentração acumuladas.
- Maestria e experiência de transformação.
- Idade biológica em ticks de vida.
- Tempo total vivido.
- Contadores de Zenkai.
- Número de geração.
- Contadores de treinamento, eventos e ciclos persistentes.

## Persistência e rede

| Camada | Tipo |
|---|---|
| Java | `long` |
| Minecraft NBT | `CompoundTag.putLong/getLong` |
| FriendlyByteBuf | `writeLong/readLong` |
| JSON | inteiro decimal sem perda; parser deve preservar 64 bits |
| UI | formatação decimal de long, sem cast para int |

Não converter um long para int apenas para exibir, calcular custos ou enviar um pacote.

## Overflow

A soma de progressão usa saturação em vez de wrap-around. Overflow positivo chega a `Long.MAX_VALUE`; operação negativa é limitada ao mínimo válido do atributo. Nunca permitir que overflow transforme poder, idade, energia ou TP positivos em valores negativos.

Multiplicações para formas, dano e fórmulas de poder devem usar multiplicação saturada ou estratégia de escala/curva que prove que não haverá overflow.

Long não é licença para progressão sem balanceamento: usar soft caps, custos crescentes e limites configuráveis.

## Tipos que não devem ser convertidos cegamente

- Coordenadas e argumentos de APIs do Minecraft permanecem nos tipos exigidos pelas APIs, normalmente int ou BlockPos.
- Quantidades de slots, IDs de registries e parâmetros vanilla limitados continuam compatíveis com Forge.
- Posições e física contínua usam double/float.
- Tempo de vida, idade, recursos, pontuação e contadores de progressão usam long.
- Identificadores persistentes usam UUID ou ResourceLocation.

## Idade

O estado usa long para tempo biológico acumulado e tempo total vivido. A apresentação converte esse total em anos, meses e estágios.

Cada raça tem maturação, ritmo de envelhecimento adulto e longevidade próprios. A Câmara do Tempo pode alterar tempo biológico por multiplicador configurável. Morte por velhice é configurável, não um reset forçado.

## Compatibilidade de dados

A fundação cria esquema próprio versionado. Uma futura importação de personagens antigos será conversor separado, com testes e backup. Não presumir que campo numérico de outro mod pode ser copiado diretamente.
