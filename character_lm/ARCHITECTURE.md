# Arquitetura técnica

## Unidade linguística

A sequência é composta por pontos de código Unicode (ord(caractere)), não por palavras, bytes, sílabas, subpalavras ou fragmentos BPE. A normalização NFC é aplicada antes da codificação. Uma letra com marca combinante pode ser normalizada para um único ponto de código quando houver forma precomposta; sequências que não possuem forma precomposta continuam com múltiplos pontos de código.

## Codificação universal de entrada

O intervalo de pontos de código Unicode vai até U+10FFFF. Cada identificador é separado em três dígitos de 7 bits:

- parte alta: (id >> 14) & 127
- parte média: (id >> 7) & 127
- parte baixa: id & 127

Três tabelas de embeddings (128 × 2048 cada) são somadas. Isso permite que qualquer ponto de código escalar seja representado sem reservar uma linha de embedding para cada um dos 159.801 caracteres gráficos e de formatação — e também sem desconhecidos para caracteres não vistos.

Os identificadores especiais ficam logo acima do limite Unicode: EOS = 0x110000, BOS = 0x110001 e PAD = 0x110002. PAD está reservado para extensões futuras; os lotes atuais usam sequências contíguas e não precisam de padding.

## Saída universal

A cabeça prediz a parte alta, depois a média condicionada à parte alta real durante treinamento, e depois a baixa condicionada às duas partes anteriores. Na geração, os mesmos passos usam as partes já amostradas. Isso implementa uma fatoração condicional da probabilidade do caractere.

O modelo emite um único ponto de código por passo temporal. A rotina de geração restringe códigos fora do intervalo Unicode e evita a faixa de substitutos U+D800–U+DFFF.

## Transformer

- Pré-LayerNorm.
- 6 blocos causais.
- Atenção multi-head com 16 cabeças.
- PyTorch SDPA com máscara causal.
- MLP GELU com largura 4 × 2048.
- Embeddings posicionais aprendidos para 2048 posições.
- Checkpointing dos blocos durante treinamento para economizar memória.

## Estimativa de parâmetros

Com a configuração 2K × 6, a maior parte dos parâmetros está nas projeções de atenção e no FFN. A tabela de caracteres fatorizada tem custo constante e pequeno, independente do número de pontos de código Unicode.

A estimativa de aproximadamente 308 milhões varia com a inclusão de biases e detalhes do PyTorch. Use o script de contagem no próprio commit para obter o número exato.
