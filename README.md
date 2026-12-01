# ERDelivery - Controle de Entregas

[![Kotlin](https://img.shields.io/badge/kotlin-2.2%2B-blue.svg?logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-blue?logo=jetpack-compose)](https://developer.android.com/jetpack/compose)
[![Room](https://img.shields.io/badge/Room-2.7%2B%20(KSP)-red?logo=android-studio)](https://developer.android.com/training/data-storage/room)

Um aplicativo Android para gerenciamento e controle de entregas, desenvolvido com foco em simplicidade, organização modular e eficiência.

---

## Sumário

- [Visão Geral](#visão-geral)
- [Funcionalidades Principais](#funcionalidades-principais)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Como Compilar e Executar](#como-compilar-e-executar)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Owner do Projeto](#owner-do-projeto)

---

## Visão Geral

O ERDelivery é um sistema completo para motoboys e pequenas empresas que precisam de um controle detalhado sobre suas entregas. O aplicativo permite o cadastro de clientes e bairros, o lançamento de novas entregas, o controle de custos/caixa e um acompanhamento financeiro preciso através de abas de status, relatórios em PDF e backup em JSON.

## Funcionalidades Principais

- **Dashboard "Em Aberto"**: Visualize rapidamente as entregas pendentes e o valor total a receber.
- **Cadastro Inteligente**: Cadastre clientes e bairros. O menu de bairros é filtrado automaticamente com base na cidade selecionada.
- **Controle de Status**: Marque entregas como **realizadas** ou **pagas** com um simples clique. A lógica de negócio move as entregas entre as abas automaticamente.
- **Filtro Global por Data**: Filtre as entregas nas abas "Em Aberto", "Realizadas" e "Pagas" diretamente pela barra inferior.
- **Abas de Status**:
  - **Realizadas**: Histórico de entregas concluídas, separadas por cliente e com subseções de "Pagas" e "Não Pagas".
  - **Não Pagas**: Visão consolidada de todas as pendências financeiras, com valor total e subtotal por cliente.
  - **Pagas**: Arquivo de todas as entregas já quitadas, com acesso rápido ao lançamento de custos e ao **Caixa**.
- **Controle de Caixa e Custos**: Registre custos operacionais para acompanhar entradas, saídas e saldo líquido.
- **Relatórios em PDF e Backup JSON**:
  - **Relatório de Cobrança**: Na aba "Não Pagas", gere um PDF detalhado para um cliente específico.
  - **Resumo Financeiro**: Na aba "Realizadas", baixe um resumo em PDF com o balanço de entregas pagas e não pagas do cliente.
  - **Backup e Restauração**: Na tela principal, exporte um backup completo em PDF + JSON (incluindo clientes, bairros, entregas e custos) e restaure backups JSON com segurança em transação (com retrocompatibilidade para backups antigos).

---

## Tecnologias Utilizadas

- **Linguagem**: [Kotlin](https://kotlinlang.org/)
- **Interface de Usuário**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3) para uma UI declarativa e moderna.
- **Arquitetura**: MVVM por feature com fluxos de dados reativos usando `StateFlow` e `SharedFlow`, além de injeção manual de dependências via `AppContainer`.
- **Banco de Dados**: [Room Persistence Library](https://developer.android.com/training/data-storage/room) com **KSP** para armazenamento local robusto e migrations versionadas.
- **Navegação**: [Navigation Compose](https://developer.android.com/jetpack/compose/navigation) com rotas *type-safe* (`@Serializable`).
- **Serialização**: `kotlinx.serialization` para exportação e restauração de backups JSON.

---

## Como Compilar e Executar

### Pré-requisitos

- [Android Studio](https://developer.android.com/studio) (com suporte ao AGP 9 / Kotlin 2.2+)
- Um emulador Android ou dispositivo físico com depuração USB ativada.

### Passos

1. **Clone o repositório**:
   ```sh
   git clone <URL_DO_SEU_REPOSITORIO>
   ```
2. **Abra no Android Studio**:
   - Selecione **Open** e escolha a pasta raiz do projeto.
3. **Sincronize o Gradle**:
   - Aguarde o Android Studio sincronizar as dependências definidas em `gradle/libs.versions.toml`.
4. **Execute o Aplicativo ou Testes**:
   - Clique em **Run** (`▶️`) para instalar no dispositivo/emulador, ou execute `./gradlew :app:testDebugUnitTest` para rodar os testes unitários.

---

## Estrutura do Projeto

O código-fonte está em `app/src/main/kotlin/br/com/erdelivery/app/`, organizado por camadas compartilhadas (`core`) e funcionalidades (`feature`):

```text
br/com/erdelivery/app/
├── app/                         # Application, MainActivity e navegação (AppNavHost, Routes)
├── core/
│   ├── database/                # AppDatabase, migrations, DAOs e Entities do Room
│   ├── data/                    # Repositories por domínio, mappers, BackupData e filtro
│   ├── di/                      # AppContainer e AppViewModelProvider
│   ├── export/                  # JsonExporter e PdfExporter (I/O em Dispatchers.IO)
│   └── ui/                      # Tema Material 3, modelos de exibição e componentes reutilizáveis
└── feature/
    ├── entregas/                # EmAberto, Realizadas, NaoPagas e Pagas (Screens + ViewModels)
    ├── cadastro/                # Criação de entrega, cliente e bairro (Screens + ViewModels)
    └── caixa/                   # Fluxo de caixa e custos (CaixaScreen + CaixaViewModel)
```

---

## Owner do Projeto

- [Everton Ribeiro](https://github.com/EvertonDR)
