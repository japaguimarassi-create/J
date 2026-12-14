# PyRunner Lab — GitHub Edition

O PyRunner Lab é publicado pelo GitHub Pages e usa GitHub Actions para executar scripts Python remotamente.

## Publicação

Na primeira publicação, habilite o GitHub Pages em **Settings → Pages → Build and deployment → Source → GitHub Actions**. A conexão automatizada do repositório não tem permissão administrativa para ativar esse recurso sozinha. Depois disso, o workflow

O workflow `.github/workflows/pyrunner-pages.yml` publica automaticamente o conteúdo de `pyrunner-github/` no GitHub Pages quando essa pasta muda na branch `main`.

## Execução remota

1. Abra o site publicado.
2. Edite o código e copie o ID da execução.
3. Abra **Actions → PyRunner Lab - Python Job → Run workflow**.
4. Informe `request_id`, cole o código em `code`, informe os pacotes em `requirements` e selecione a versão Python.
5. Inicie o workflow e acompanhe a execução em Actions.
6. Baixe o artefato `pyrunner-output-<run_id>` para obter `output.txt` e `exit-code.txt`.

## Limites

- Python 3.10–3.13.
- Até 30 entradas de pacotes.
- Job remoto com limite de 30 minutos.
- Artefato de saída retido por 3 dias.
- O runner é temporário; arquivos locais do job não persistem após o encerramento.
- O código enviado é código arbitrário. Não configure segredos do repositório para serem disponibilizados ao processo de execução.

## Arquitetura

Não há backend web, Vercel, VPS, token pessoal no navegador ou serviço externo de execução. O site é estático; o disparo remoto e o acompanhamento acontecem na interface oficial do GitHub Actions.
