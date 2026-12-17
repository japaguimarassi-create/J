# Fontes de dados e regras de uso

## FineWeb2

- Página: https://huggingface.co/datasets/HuggingFaceFW/fineweb-2
- Cobertura declarada: mais de mil idiomas.
- Licença declarada no cartão do dataset: ODC-By 1.0.
- Uso no pipeline: streaming por configuração de idioma, com limite de documentos por idioma.
- O script usa somente o campo textual text; não baixa o conjunto inteiro por padrão.
- Mantenha atribuição ao redistribuir derivados e verifique as obrigações da licença aplicável.

## MADLAD-400 (fonte opcional para futuras expansões)

- Página: https://huggingface.co/datasets/allenai/MADLAD-400
- Abrange 419 idiomas e tem licença ODC-By indicada no cartão do dataset.
- Não é o conjunto padrão do primeiro notebook; a forma de ingestão deve ser validada por configuração/idioma antes de misturar na execução principal.

## Unicode

- Estatísticas oficiais: https://www.unicode.org/versions/stats/charcountv17_0.html
- Unicode 17.0 lista 159.801 pontos de código gráficos e de formatação.
- Este projeto não cria um token de palavra para cada entrada. Todo ponto de código é representado numericamente, incluindo pontos ainda não observados no corpus.
- Valores substitutos UTF-16 não são valores escalares Unicode válidos e são convertidos para U+FFFD pelo codec.

## Dados de professores

Respostas geradas por modelos externos devem ser armazenadas com o identificador do modelo, data e prompt de origem. Não misture respostas sem revisão. Respeite os termos de uso do fornecedor e evite inserir dados pessoais, segredos, conteúdo protegido que não possa ser reutilizado ou saídas cuja licença não permita treinamento.

O modo gratuito do OpenRouter pode escolher provedores e modelos diferentes ao longo do tempo e tem limites variáveis. Uma resposta gratuita não significa que os modelos premium mencionados na conversa estejam sendo usados.
