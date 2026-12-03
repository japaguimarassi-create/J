# Lore & Timeline Toolkit

Ferramenta Python sem dependências externas para organizar continuidades e validar grafos de linhas temporais.

No Termux:
~~~bash
python tools/validate_lore.py --lore data/lore/entries.json --timelines data/timelines/branches.json
python -m unittest discover -s tests -v
~~~

O validador verifica IDs, fontes HTTPS, continuidade/canon, referências a linhas-mãe, pré-requisitos herdados, IDs duplicados e ciclos. Os dados incluídos são exemplos; entradas needs_review não são fatos aprovados.
