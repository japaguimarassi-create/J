# Anime Dark Studio

Aplicação web mobile-first para criar vídeos dark de anime a partir de um prompt. A primeira versão usa a receita Multi-Shot Video do Runway Dev, que transforma um único briefing em cinco cenas conectadas. As durações disponíveis são 5, 10 e 15 segundos; o formato vertical 9:16 é o padrão.

## Recursos

- Prompt principal com direção visual anime dark.
- Geração multi-cena automática com áudio cinematográfico opcional.
- Formatos 9:16, 16:9 e 1:1.
- Faixa de narração opcional em português, entregue separadamente em MP3.
- Prévia e download do MP4 por uma rota de transmissão protegida.
- Histórico local de tarefas, sem guardar chaves de API.
- Interface instalável como PWA.

## Publicação

O projeto é estático com funções serverless Vercel em `api/`. Não precisa de banco de dados, dependências npm ou variáveis de ambiente. Importe a pasta `anime-dark-studio` como diretório raiz de um projeto Vercel, ou conecte o repositório e defina `anime-dark-studio` como Root Directory.

## Conexão Runway

1. Crie uma chave de API no [Runway Dev](https://dev.runwayml.com/).
2. Abra o app, escolha **Configurar conexão** e cole a chave.
3. Gere o vídeo a partir do prompt.

A chave é enviada por HTTPS e mantida em um cookie HttpOnly de sessão, limitado a `/api`. Ela não é gravada em `localStorage`, no histórico, em logs da aplicação ou em banco de dados. Use **Desconectar** para remover o cookie.

As solicitações usam `POST /v1/recipes/multi_shot_video`, com versão de receita `2026-06` e cabeçalho de API `2024-11-06`. A narração usa `POST /v1/text_to_speech` com voz multilíngue. Os estados são consultados por `GET /v1/tasks/{id}`. A rota Edge `/api/download` transmite o arquivo sem revelar a URL temporária de origem.

## Limites desta versão

- O vídeo final gerado pelo endpoint multi-shot tem no máximo 15 segundos e cinco cenas.
- A narração opcional é um MP3 separado; não é mixada automaticamente no MP4.
- O Runway pode cobrar créditos por cada geração. A disponibilidade depende do plano e dos créditos da conta do usuário.
- O histórico guarda identificadores de tarefas no navegador; os arquivos devem ser baixados após a geração.
