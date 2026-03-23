[← back to main doc](./Architecture.md)

# _Cash Flow's Architecture_ <br> **Context**

## Problem Definition & Statement

Solve an architecture challenge.
Propose an Architecture Solution with its implementation for the following scenarion:

Problem Statement (as original in PT-BR):
```
Um comerciante precisa controlar o seu fluxo de caixa diário com os lançamentos(débitos e créditos), também precisa de um relatório que disponibilize o saldo diário consolidado.
Requisitos de negócio
• Serviço que faça o controle de lançamentos
• Serviço do consolidado diário
```

Solution must also consider (as originally required in PT-BR):

```
Desenvolver uma arquitetura que integre processos e sistemas de forma eficiente, garantindo a entrega de valor para a organização. Isso inclui a definição de contextos, capacidades de negócio e domínios funcionais, escalabilidade das soluções para garantir alta disponibilidade, segurança e desempenho, a comunicação eficaz entre áreas e serviços, a seleção adequada de padrões arquiteturais, integração de tecnologias e frameworks, além de otimização de requisitos não-funcionais. Deve abranger a capacidade analítica, a visão sistêmica e a
habilidade de criar soluções flexíveis e reutilizáveis.

Requisitos obrigatórios
• Mapeamento de domínios funcionais e capacidades de negócio
• Refinamento do Levantamento de requisitos funcionais e não funcionais
• Desenho da solução completo (Arquitetura Alvo)
• Justificativa na decisão/escolha de ferramentas/tecnologias e de tipo de arquitetura
• Pode ser feito na linguagem que você domina
• Testes
• Readme com instruções claras de como a aplicação funciona, e como rodar localmente
• Hospedar em repositório publico (GitHub)
• Todas as documentações de projeto devem estar no repositório
Caso os requisitos técnicos obrigatórios não sejam minimamente atendidos, o teste será descartado.
```

> **NOTE:** EN-US was adopted as main language.
>
> Therefore the following translations were used:
>
> * `Transaction` for `Lançamentos`
> * `Consolidated Balance` or `Consolidation` for `Saldo Consolidado`


## Requirements

From _Context & Problem Statement_ the following requirements are inferred.

### Functional Requirements

**General**
* System must allow users to manage and visualize their daily cash flow through transactions and consolidated balances;
* User can register his banking transactions;
* User can see his Consolidated Balance daily;

**Banking Transactions**
* User can post single banking transactions to the system;
* A bank transaction has the following information
    - Unique identifier;
    - Type (Credit or Debit);
    - Description;
    - Value (currency by default assumed as BRL);
    - Date & time;

**Daily Consolidated Balance**
* User gets the consolidated balance for the current day;
* User gets consolidated balance for previous days;
* A concolidated balance must include
    - Unique identifier;
    - Date;
    - Final balance;
    - A list summarizing transactions with its Description, Value and Type;
* Concolidated balance's _Final balance_ is evaluated by the sum of all transactions of its date
    - Credit transactions have positive value, in terms of balance sum;
    - Debit transactions have negative value, in terms of balance sum;

### Non-Functional Requirements (NFRs)

**Data Integrity & Reliability**
* System must ensure financial data integrity (e.g. monetary values stored as cents to avoid floating-point issues);
* System must reliably persist transactions before any external communication;
* System must ensure reliable delivery of integration events, including retry mechanisms for failures;

**Consistency**
* System must support eventual consistency between distributed components;
* System must ensure consistency of consolidated balances based on transaction data;

**Performance**
* System should handle at least 5 requests per second;
* System requests should be processed within 200ms under normal conditions;
* System should optimize balance queries for fast retrieval;

**Scalability**
* System must support horizontal scalability;
* Services should be stateless to allow scaling and distribution;

**Resilience & Availability**
* System must ensure high availability and avoid single points of failure;
* Failures in one component (e.g. consolidation) must not impact critical operations (e.g. transaction recording);
* System must support retry mechanisms for transient failures;

**Maintainability**
* Codebase must be modular and easy to evolve;
* Architecture must support future feature expansion and scaling;
* System must be version-controlled;
* Automated tests should be included to validate critical flows;

**Observability**
* System must provide logging for debugging and monitoring;
* System should support request tracing (e.g. correlation IDs);

**Security**
* System must ensure secure access through authentication and authorization;
* Access control should enforce different permission levels for read and write operations;
* System data must be protected from unauthorized access;

**Time Constraint (Challenge Context)**
* The solution must balance completeness and simplicity to be delivered within the defined time window;
* Any simplifications must be explicitly documented and justified;
