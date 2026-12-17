# Character Language Model — 2K × 6

Modelo de linguagem autoregressivo **por caractere Unicode**, criado do zero em PyTorch.

## Definição central

- Um ponto de código Unicode corresponde a uma posição temporal do modelo.
- Não existe BPE, WordPiece, SentencePiece, token de palavra ou token de subpalavra.
- Letras, números, pontuação, espaços, sinais combinantes, símbolos e caracteres de qualquer escrita são processados individualmente.
- O codec usa NFC para normalização canônica. Sequências visuais compostas, como alguns emojis e letras com marcas combinantes, podem continuar ocupando mais de uma posição porque contêm vários pontos de código.
- O espaço Unicode completo é representável. O identificador numérico de cada caractere é decomposto em três grupos de 7 bits; o modelo prevê esses grupos hierarquicamente para produzir exatamente um ponto de código por posição. Não há uma matriz de saída com 159 mil classes.

## Arquitetura

| Parte | Valor |
|---|---:|
| Dimensão oculta | 2.048 |
| Blocos Transformer causais | 6 |
| Cabeças de atenção | 16 |
| Dimensão por cabeça | 128 |
| FFN | 8.192 |
| Contexto máximo | 2.048 caracteres |
| Saída por caractere | 3 previsões condicionais de 7 bits |
| Estimativa de parâmetros | ~308 milhões |

O número exato é calculado pelo script scripts/count_params.py. A configuração principal está em configs/2k6.json.

## O que já está implementado

- Codec Unicode por ponto de código, sem segmentação lexical.
- Transformer causal com atenção SDPA, pré-normalização e checkpointing de gradientes.
- Cabeça de saída hierárquica para cobrir o espaço Unicode sem softmax de 159 mil classes.
- Preparação de corpus multilíngue por streaming a partir do FineWeb2.
- Mistura equilibrada por limite de documentos por idioma.
- Inclusão opcional de pares de destilação gerados por professores.
- Treinamento com AMP, acumulação de gradientes, clipping, validação, retomada e checkpoints.
- Geração autoregressiva e testes de ida e volta Unicode.
- Notebook inicial para Kaggle.

## Instalação

Requer Python 3.10+ e PyTorch 2.3+.

    cd character_lm
    pip install -r requirements.txt
    pip install -e .

## 1. Preparar dados multilíngues

Exemplo inicial, com limite por idioma para não baixar os corpora inteiros:

    python -m charlm.data --output-dir data --docs-per-language 300 --max-chars 20000

Idiomas iniciais: português, espanhol, francês, polonês, árabe, tailandês, japonês e coreano. A lista pode ser alterada com --languages. O FineWeb2 tem configurações para mais de mil idiomas; consulte a página do conjunto para os identificadores válidos.

Pode-se adicionar arquivos de texto locais:

    python -m charlm.data --local-text caminho/arquivo.txt

## 2. Gerar exemplos de professores

Configure OPENROUTER_API_KEY como variável de ambiente ou segredo da plataforma. Nunca coloque a chave no repositório.

    python -m charlm.teacher --prompts prompts.seed.jsonl --output data/teacher_pairs.jsonl --limit 50

O modelo padrão é openrouter/free, que escolhe um modelo gratuito disponível. A disponibilidade, o modelo selecionado e os limites podem mudar. Os modelos premium citados na discussão não possuem uma rota gratuita garantida; só podem ser usados quando a conta tiver acesso e credenciais válidas.

Os exemplos gerados são dados supervisionados, não pesos dos professores. Isso é destilação por respostas. Não copia parâmetros, estados internos ou distribuições de logits dos modelos fechados.

Para incorporar os exemplos:

    python -m charlm.data --output-dir data --teacher-jsonl data/teacher_pairs.jsonl

## 3. Treinar

Treino inicial com contexto curto para validar o pipeline:

    python -m charlm.train --data-dir data --seq-len 256 --batch-size 1 --grad-accum 8 --max-steps 1000 --save-dir checkpoints

Depois de validar estabilidade e memória, aumente gradualmente --seq-len para 512, 1024 e até 2048, sempre respeitando a GPU disponível. A arquitetura mantém contexto máximo de 2048 em todos esses estágios.

Para retomar, execute o mesmo comando apontando para o mesmo diretório de checkpoints. O arquivo last.pt restaura modelo, otimizador e contador de passos.

## 4. Gerar texto

    python -m charlm.generate --checkpoint checkpoints/last.pt --prompt "Olá, mundo" --max-new-tokens 300

## Kaggle gratuito

Abra notebooks/kaggle_train.ipynb no Kaggle, selecione GPU quando houver disponibilidade e execute as células. O notebook usa limites de documentos e passos para um primeiro treino verificável. O acesso gratuito à GPU é sujeito a cotas e disponibilidade; não é uma execução contínua garantida.

## Limites reais

O código e o pipeline estão preparados, mas nenhum peso treinado é incluído no GitHub. O treinamento precisa ser iniciado numa sessão com GPU. Um primeiro treino curto valida a implementação; não equivale a treinamento de larga escala nem demonstra domínio de todos os idiomas. Para um modelo útil serão necessários muitos mais caracteres, avaliações por idioma, filtragem de dados, destilação e várias sessões de treinamento.

## Licenças e atribuição

O FineWeb2 está listado com licença ODC-By 1.0. Mantenha a atribuição e as condições do conjunto ao redistribuir dados derivados. Consulte DATA_SOURCES.md antes de reutilizar ou publicar corpora.
