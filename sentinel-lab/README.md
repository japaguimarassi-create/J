# Sentinel Lab + Sentinel Guardian

Laboratório didático de cibersegurança com infraestrutura inteiramente simulada no navegador.

## Abrir

- [Sentinel Lab](index.html): seis nós virtuais e console de cenários.
- [Sentinel Guardian](guardian.html): supervisor em uma página separada.

Abra o Sentinel Lab e use **Abrir Guardian externo**. Mantenha as duas páginas abertas na mesma origem. Em publicação pelo GitHub Pages, os dois arquivos devem estar no mesmo diretório e domínio.

## Defesa e contenção

O Guardian recebe mensagens por `BroadcastChannel`, acompanha heartbeats e mantém um registro separado da página principal. Eventos críticos simulados — tentativa de fuga, criação de processo, saída de rede ou acesso ao sistema de arquivos — fazem o Guardian enviar uma ordem de parada. O laboratório então entra no estado `INTERROMPIDA`, bloqueia os controles de cenário e preserva os registros até o reset.

Eventos comuns de cópia, execução e persistência simuladas são bloqueados e enviados ao Guardian como alertas de alta severidade. A tentativa de fuga pode ser acionada pelo botão **Testar tentativa de fuga** ou pela DSL:

```text
ESCAPE gateway-01
SPAWN node-02
EGRESS gateway-01
FILEACCESS db-01
```

Esses comandos apenas geram eventos de teste. Eles não tentam escapar de um sandbox real, iniciar processos, acessar arquivos ou transmitir dados.

## DSL completa

```text
SCAN ALL
COPY node-01 node-02
EXEC node-02
PERSIST node-02
ESCAPE gateway-01
SPAWN node-02
EGRESS gateway-01
FILEACCESS db-01
```

O parser aceita somente essas instruções declarativas. Não interpreta nem executa JavaScript, Python, shell, binários ou arquivos fornecidos.

## Testes manuais recomendados

1. Abra o laboratório e o Guardian.
2. Execute `COPY node-01 node-02`: o nó deve entrar em quarentena e o Guardian deve registrar um alerta.
3. Execute `ESCAPE gateway-01`: o Guardian deve receber o evento crítico e ordenar a interrupção do laboratório.
4. Confirme que os controles de cenário ficam desabilitados.
5. Use **Reiniciar laboratório**: a sessão simulada deve voltar ao estado inicial e o Guardian deve reconhecer o reset.
6. Feche uma das páginas: o Guardian deve indicar perda de heartbeat quando deixar de receber sinais.

## Limitações essenciais

Este projeto é um simulador de resposta defensiva, não um antivírus nem um mecanismo de isolamento do sistema operacional.

- O Guardian é externo à interface do laboratório, mas continua sendo outra página do mesmo navegador e da mesma origem.
- `BroadcastChannel` não é um canal privilegiado nem uma fronteira de segurança.
- O navegador pode suspender ou encerrar abas; ausência de heartbeat significa estado desconhecido, não prova de fuga.
- A ordem de parada interrompe somente a lógica da simulação. Não mata processos do Android, do navegador, do host ou de servidores.
- Uma página estática do GitHub Pages não consegue impor limites de CPU/RAM, controlar processos ou criar uma VM/contêiner.
- Isolamento real requer contêiner ou máquina virtual configurados no host/hipervisor, sem credenciais ou dados pessoais, com rede negada por padrão e limites aplicados fora do processo testado.

## Arquivos

- `index.html`: laboratório e motor de regras.
- `guardian.html`: supervisor de telemetria e contenção lógica.

Sem dependências, backend, credenciais ou acesso a rede externa.
