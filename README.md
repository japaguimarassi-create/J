# GhostPay Supreme 5.0

Projeto Android Gradle com build automatizado por GitHub Actions.

## Escopo deste build

Este é um laboratório local de auditoria. O aplicativo cria, lê e altera somente
um estado de assinatura **simulado** nas SharedPreferences privadas do próprio
pacote `ai.venice.ghostpay`. Ele não lê nem altera dados de outros aplicativos,
não executa comandos root e não interage com serviços reais de cobrança.

O registro local fica em `files/audit.log`, dentro do armazenamento privado do app.

## Compilação

O workflow `.github/workflows/build.yml` executa `gradle clean assembleDebug`
com JDK 17 e publica o APK debug como artefato da execução.

## Estrutura

- `app/`: aplicativo Android e os sete componentes Java.
- `build.gradle`, `settings.gradle`: configuração Gradle raiz.
- `.github/workflows/build.yml`: workflow na raiz do repositório.
