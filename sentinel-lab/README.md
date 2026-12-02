# Sentinel Lab

Laboratório didático de cibersegurança com infraestrutura inteiramente simulada no navegador.

## Executar

Abra `index.html` em um navegador moderno. Não há dependências, instalação, backend ou credenciais.

## O que existe

- Seis nós virtuais com endereços fictícios.
- Monitor Sentinel ativo durante a sessão da página.
- Detecção por regras de comportamento para cópia, execução e persistência simuladas.
- Quarentena lógica automática dos nós atingidos.
- Verificação de integridade, registro de eventos e restauração do laboratório.
- Console DSL limitado para escrever cenários declarativos.

## DSL aceita

```text
SCAN ALL
COPY node-01 node-02
EXEC node-02
PERSIST node-02
```

O console apenas converte essas linhas em eventos de simulação. Ele não executa código fornecido pelo usuário, comandos do sistema ou arquivos.

## Isolamento e limitações

Este projeto não abre sockets, não faz requisições de rede, não lê nem grava arquivos locais, não usa `eval`, não inicia processos e não interage com servidores reais. Todos os nós e eventos existem somente na memória da página.

O monitor não é um antivírus de sistema e não protege o dispositivo, o GitHub ou infraestrutura real. A execução contínua depende de a página permanecer aberta; navegadores móveis podem suspender abas em segundo plano.

## Estrutura

- `index.html`: aplicação completa, interface, simulador e motor de regras.

## Licença

Uso educacional e testes defensivos em ambiente simulado.
