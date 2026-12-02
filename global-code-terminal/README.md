# Global Executor

Terminal web focado em receber código por texto ou arquivo, executar em um serviço de compilação isolado e exibir a saída.

## Stack
- Next.js App Router
- Vercel para a interface e rotas HTTP
- Judge0 CE para compilação e execução em sandbox
- Catálogo de linguagens carregado dinamicamente do executor

## Autocorreção em duas verificações
1. O mecanismo só propõe reparos sintáticos determinísticos que reconhece.
2. Um segundo validador independente confere que a alteração ficou dentro do limite e preservou a estrutura.
3. Uma única reexecução confirma ou rejeita o reparo.
4. Se a reexecução falhar, o código original permanece no editor. Não há ciclo infinito.

A autocorreção não tenta alterar lógica de negócio, dependências, permissões, rede ou erros de execução. Problemas sem um reparo inequívoco são exibidos sem modificar o código.

## Limites de execução
- Código: 60 KB
- STDIN: 10 KB
- CPU: 2 s
- Tempo de parede: 5 s
- Memória: 128 MB
- Arquivo gerado: 1 MB
- Rede desativada na submissão
- No máximo uma tentativa de reparo e uma reexecução

## Configuração
Por padrão, o backend usa o serviço público Judge0 CE. Para usar uma instância própria:
- JUDGE0_API_URL
- JUDGE0_AUTH_TOKEN (opcional, conforme a configuração da instância)

Configure essas variáveis no painel da Vercel, nunca no navegador.

## Desenvolvimento
Execute npm install e npm run dev.

## Observação operacional
A disponibilidade de linguagens e execução depende da instância Judge0 configurada. Para produção com tráfego público, recomenda-se uma instância própria ou um plano com limites e autenticação definidos. O limitador local é uma proteção adicional e não substitui cotas globais.
