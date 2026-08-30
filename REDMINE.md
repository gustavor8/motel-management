# 📘 Documentação Completa do Projeto - Sistema de Gestão de Motéis (API RESTful)

> **Destinado para Publicação no Redmine Wiki / Documentação do Projeto**  
> *Esta documentação foi elaborada para desenvolvedores, integradores, analistas de negócios e consumidores da API.*

---

## 📋 Sumário Executivo

- [1. Visão Geral e Arquitetura do Sistema](#1-visão-geral-e-arquitetura-do-sistema)
- [2. Autenticação, Autorização e Segurança](#2-autenticação-autorização-e-segurança)
- [3. Mapeamento de Casos de Uso do Sistema (UC)](#3-mapeamento-de-casos-de-uso-do-sistema-uc)
- [4. Regras de Negócio Detalhadas por Módulo](#4-regras-de-negócio-detalhadas-por-módulo)
- [5. Dicionário e Descrição Completa de Classes](#5-dicionário-e-descrição-completa-de-classes)
  - [5.1 Entidades de Banco de Dados (`entity`)](#51-entidades-de-banco-de-dados-entity)
  - [5.2 DTOs de Requisição / Validação (`dto/request`)](#52-dtos-de-requisição--validação-dtorequest)
  - [5.3 DTOs de Resposta / Saída (`dto/response`)](#53-dtos-de-resposta--saída-dtoresponse)
  - [5.4 Camada de Serviços e Validadores (`service`)](#54-camada-de-serviços-e-validadores-service)
  - [5.5 Tratamento de Exceções e Respostas de Erro (`exception`)](#55-tratamento-de-exceções-e-respostas-de-erro-exception)
- [6. Catálogo Completo de Endpoints da API REST](#6-catálogo-completo-de-endpoints-da-api-rest)

---

## 1. Visão Geral e Arquitetura do Sistema

### 1.1 Objetivo do Sistema
A API do **Sistema de Gestão de Motéis** é uma solução RESTful corporativa desenvolvida para automatizar e auditar integralmente as operações diárias de um motel. O sistema controla a abertura e fechamento de turnos com conferência física de caixa, check-in e check-out de suítes, precificação flexível (por hora ou pernoite) com cálculo automatizado de tolerância e horas extras, controle de consumo de frigobar com baixa automática de estoque, além de auditoria histórica de dados.

### 1.2 Stack Tecnológica
- **Linguagem:** Java 26
- **Framework Principal:** Spring Boot 4.1.1
- **Segurança:** Spring Security com JWT (Dual Token) e Cookies HttpOnly
- **Persistência de Dados:** JPA / Hibernate com PostgreSQL 17
- **Migração de Banco:** Flyway (Versionamento de Schema)
- **Auditoria Histórica:** Hibernate Envers (Tabelas `_aud` e rastreabilidade por usuário em `revinfo`)
- **Documentação de API:** Springdoc OpenAPI 3.0 / Swagger UI
- **Infraestrutura:** Docker & Docker Compose com volume persistente (`postgres_data`)

### 1.3 Padrões Arquiteturais Fundamentais

1. **Entidade Base Unificada (`BaseEntity`):**  
   Todas as entidades operacionais herdam de `BaseEntity`, que centraliza:
   - `active` (Booleano indicando se o registro está ativo)
   - `deletedAt` (Data/Hora da exclusão lógica - Soft Delete)
   - `createdAt` (Data/Hora de criação auditada via JPA Auditing)
   - `updatedAt` (Data/Hora de última atualização auditada via JPA Auditing)

2. **Soft Delete Lógico Global:**  
   Nenhum registro operacional é removido fisicamente da base de dados. Utiliza-se a anotação Hibernate `@SQLRestriction("deleted_at IS NULL")`, garantindo que todas as consultas omitam registros excluídos sem perder o histórico financeiro/operacional.

3. **Arquitetura em Camadas com Validadores Isolados:**  
   - **Controller:** Recebe requisições HTTP, valida DTOs de entrada (`@Valid`) e delega chamadas.
   - **Service:** Processa regras de negócio transacionais (`@Transactional`).
   - **ValidateService:** Classes especializadas (`ValidateShiftService`, `ValidateRentalService`, etc.) responsáveis exclusivamente por validar regras de negócio, lançar exceções de domínio e isolar verificações de estado.
   - **Repository & Specification:** Interfaces Spring Data JPA e especificações dinâmicas via JPA Criteria API.

4. **Tabelas de Domínio (Lookups) vs. Enums Fixos:**  
   Tipos e status do sistema (como tipos de suíte, status de turno, status de locação e tipos de movimentação de estoque) são mantidos em tabelas de domínio no banco de dados (`suite_types`, `suite_statuses`, `shift_statuses`, `rental_statuses`, `movement_types`), eliminando enums rígidos para garantir extensibilidade.

5. **Snapshots Financeiros (Imutabilidade de Histórico):**  
   - **Locação (`Rental`):** Congela o valor da tarifa no momento do check-in (`baseRateAtStart`), impedindo que reajustes futuros na tabela de suítes alterem locações em andamento.
   - **Consumo (`ConsumptionItem`):** Congela o valor unitário do produto no momento do lançamento (`unitPrice`), garantindo que alterações no cadastro de produtos não modifiquem a conta de clientes anteriores.

---

## 2. Autenticação, Autorização e Segurança

### 2.1 Mecanismo Dual-Token JWT

O sistema utiliza um padrão avançado e seguro de tokens de autenticação:

1. **Access Token JWT:**
   - **Validade:** Short-lived (3 minutos).
   - **Envio:** Retornado no corpo do JSON da requisição de login e enviado pelo cliente no Header HTTP `Authorization: Bearer <access_token>`.
   - **Conteúdo:** ID do funcionário, username e lista de papéis (roles).

2. **Refresh Token Cookie:**
   - **Validade:** Long-lived (1 hora).
   - **Envio:** Armazenado exclusivamente via Cookie HTTP Browser com as flags `HttpOnly; Secure; SameSite=Strict`. Não acessível por código JavaScript no frontend (proteção contra ataques XSS).
   - **Endpoint de Renovação:** `POST /api/auth/refresh` consome o cookie e gera um novo Access Token sem exigir credenciais do usuário.

### 2.2 Perfis de Acesso (Roles)

- **`ROLE_ADMIN`:** Acesso irrestrito a todas as funcionalidades do sistema, incluindo cadastro de funcionários, gerenciamento de papéis e auditoria.
- **`ROLE_MANAGER`:** Gerenciamento operacional e financeiro avançado. Pode aprovar cancelamentos de locações, estorno de consumo de frigobar e ajustes manuais de estoque.
- **`ROLE_RECEPTIONIST`:** Operação do dia a dia (abertura/fechamento de turno, check-in, check-out, lançamento de consumo).

### 2.3 Matriz de Permissões por Endpoint

| Recursos / Endpoints | Método HTTP | Roles Permitidas |
| :--- | :--- | :--- |
| `/api/auth/**` | POST | Público (Sem Autenticação) |
| `/v3/api-docs/**`, `/swagger-ui/**` | GET | Público |
| `/api/roles/**` | Todos | `ADMIN` |
| `/api/employees/**` | Todos | `ADMIN` |
| `/api/stock-movements/**` | Todos | `ADMIN`, `MANAGER` |
| `/api/suites/**` | GET | Autenticado (`ADMIN`, `MANAGER`, `RECEPTIONIST`) |
| `/api/suites/**` | POST, PUT, DELETE | `ADMIN`, `MANAGER` |
| `/api/products/**` | GET | Autenticado (`ADMIN`, `MANAGER`, `RECEPTIONIST`) |
| `/api/products/**` | POST, PUT, DELETE | `ADMIN`, `MANAGER` |
| `/api/rentals/{id}/cancel` | PUT | `ADMIN`, `MANAGER` |
| `/api/rentals/{id}/consumption/items/{itemId}` | DELETE | `ADMIN`, `MANAGER` |
| `/api/audit/**` | GET | `ADMIN`, `MANAGER` |
| Demais endpoints operacionais (`/api/shifts/**`, `/api/rentals/**`, `/api/dashboard/**`, `/api/lookup/**`) | GET, POST, PUT | Qualquer Usuário Autenticado |

---

## 3. Mapeamento de Casos de Uso do Sistema (UC)

### UC01 - Abertura e Fechamento de Turno com Reconciliação
- **Ator:** Operador de Recepção / Gerente
- **Pré-condição:** Funcionário autenticado. Para abertura, não pode haver nenhum outro turno com status `OPEN`.
- **Fluxo Principal Abertura:**
  1. O usuário solicita a abertura do turno (`POST /api/shifts/open`).
  2. O sistema valida que não há turno aberto.
  3. O sistema cria o turno com data/hora atual, vincula ao funcionário autenticado e define status `OPEN`.
- **Fluxo Principal Fechamento:**
  1. O usuário envia o valor físico contado na gaveta/caixa (`PUT /api/shifts/{id}/close`).
  2. O sistema calcula o faturamento esperado (`expectedBalance`) somando todas as locações encerradas durante a vigência do turno.
  3. O sistema calcula a diferença (`declaredBalance - expectedBalance`), grava no turno e altera o status para `CLOSED`.

### UC02 - Check-in / Início de Locação
- **Ator:** Operador de Recepção
- **Pré-condição:** Deve haver 1 turno atualmente `OPEN`. A suíte deve estar com status `AVAILABLE`.
- **Fluxo Principal:**
  1. O operador envia o ID da suíte e o tipo de locação (`HOURLY` ou `OVERNIGHT`).
  2. O sistema verifica a disponibilidade da suíte.
  3. O sistema altera o status da suíte para `OCCUPIED`.
  4. O sistema cria a locação registrando `startTime`, `baseRateAtStart` (snapshot da tarifa da suíte) e cria o registro associado de `Consumption`.

### UC03 - Lançamento e Estorno de Consumo de Frigobar
- **Ator:** Recepção (Lançamento) / Gerente ou Admin (Estorno)
- **Pré-condição:** Turno aberto e locação com status `IN_PROGRESS`.
- **Fluxo Principal Lançamento:**
  1. O operador seleciona a locação e informa o produto e quantidade (`POST /api/rentals/{id}/consumption`).
  2. O sistema valida se o produto possui saldo suficiente em estoque (`stockQuantity >= quantity`).
  3. O sistema decrementa a quantidade do produto no estoque e gera uma movimentação do tipo `EXIT`.
  4. O produto é adicionado à lista de consumo com snapshot do seu preço unitário atual (`unitPrice`).
  5. O valor total do consumo é recalculado.
- **Fluxo Principal Estorno:**
  1. O gerente solicita a remoção de um item de consumo (`DELETE /api/rentals/{id}/consumption/items/{itemId}`).
  2. O sistema restaura a quantidade do produto ao estoque, gera movimentação do tipo `ENTRY` e remove o item do consumo, recalculando o total.

### UC04 - Check-out / Encerramento de Locação e Cálculo Financeiro
- **Ator:** Operador de Recepção
- **Pré-condição:** Turno aberto e locação com status `IN_PROGRESS`.
- **Fluxo Principal:**
  1. O operador solicita o encerramento da locação, informando opcionalmente valor de desconto (`PUT /api/rentals/{id}/close`).
  2. O sistema calcula o tempo total de permanência (`Duration` entre `startTime` e `endTime`).
  3. O sistema aplica a regra de tolerância de 10 minutos (`GRACE_PERIOD_MINUTES`).
  4. O sistema calcula o valor de diária/horas adicionais conforme o tipo (`HOURLY` ou `OVERNIGHT`).
  5. O sistema soma o custo da suíte com o total consumido e subtrai o desconto.
  6. O status da locação é alterado para `FINISHED`, a suíte é movida para o status `CLEANING` (limpeza), e a locação é associada ao `closingShift` (turno de encerramento).

### UC05 - Cancelamento de Locação
- **Ator:** Gerente ou Administrador
- **Pré-condição:** Locação com status `IN_PROGRESS`.
- **Fluxo Principal:**
  1. O gerente solicita o cancelamento (`PUT /api/rentals/{id}/cancel`).
  2. O sistema percorre todos os itens consumidos na locação, devolve as quantidades para o estoque dos produtos e gera movimentações de `ENTRY`.
  3. O consumo é zerado, o valor total da locação é zerado.
  4. O status da locação muda para `CANCELLED` e o status da suíte retorna para `AVAILABLE`.

### UC06 - Impressão / Geração de Comprovante em PDF
- **Ator:** Recepção / Cliente
- **Fluxo Principal:**
  1. Requisição `GET /api/rentals/{id}/pdf`.
  2. O sistema gera um documento PDF estruturado contendo dados da suíte, horários de entrada/saída, discriminativo de diárias/horas extras, consumo detalhado de frigobar, descontos e total pago.

---

## 4. Regras de Negócio Detalhadas por Módulo

### 4.1 Módulo de Turnos (`Shift`)
1. **Regra do Turno Único Ativo:** É estritamente proibido abrir um novo turno se já houver um turno com status `OPEN` no banco de dados. Tentar abrir lança `BusinessException`.
2. **Exigência de Turno Aberto:** Operações de check-in de locação, lançamento de consumo e check-out exigem obrigatoriamente a existência de um turno `OPEN`.
3. **Reconciliação no Fechamento:** No encerramento do turno, a API calcula o total faturado das locações que tiveram seu `closingShift` apontando para o turno ativo. A fórmula da diferença de caixa é:
   $$\text{balanceDifference} = \text{declaredBalance} - \text{expectedBalance}$$

### 4.2 Módulo de Locações (`Rental`)
1. **Tolerância de Permanência:** O sistema possui constante global de **10 minutos** de tolerância (`GRACE_PERIOD_MINUTES = 10`).
2. **Cálculo da Locação por Hora (`HOURLY`):**
   - Permanência $\le 60 \text{ min} + 10 \text{ min} = 70 \text{ min} \implies$ Cobra 1 hora base (`baseRateAtStart`).
   - Permanência $> 70 \text{ min} \implies$ Calcula minutos excedentes: $\text{extraMinutes} = \text{totalMinutes} - 70$.  
     As horas extras são arredondadas para cima (qualquer fração de hora conta como hora cheia):
     $$\text{extraHours} = \left\lceil \frac{\text{extraMinutes}}{60} \right\rceil$$
     $$\text{totalCharged} = \text{baseRateAtStart} \times (1 + \text{extraHours})$$
3. **Cálculo da Locação por Pernoite (`OVERNIGHT`):**
   - O pernoite básico compreende até 12 horas (720 minutos).
   - Permanência $\le 720 \text{ min} + 10 \text{ min} = 730 \text{ min} \implies$ Cobra tarifa fixa de pernoite.
   - Permanência $> 730 \text{ min} \implies$ Cada hora extra excedente é cobrada à taxa de 25% da tarifa do pernoite:
     $$\text{hourlyExtraRate} = \frac{\text{baseRateAtStart}}{4}$$
     $$\text{totalCharged} = \text{baseRateAtStart} + (\text{hourlyExtraRate} \times \text{extraHours})$$
4. **Ciclo de Vida de Status da Suíte:**
   - Check-in: `AVAILABLE` $\rightarrow$ `OCCUPIED`
   - Check-out: `OCCUPIED` $\rightarrow$ `CLEANING`
   - Cancelamento: `OCCUPIED` $\rightarrow$ `AVAILABLE`

### 4.3 Módulo de Consumo e Frigobar (`Product` & `StockMovement`)
1. **Snapshot de Preço Unitário:** A entidade `ConsumptionItem` salva a propriedade `unitPrice` no momento em que o item é inserido. Reajustes posteriores no preço do produto não retroagem.
2. **Controle Automático de Estoque:**  
   - Ao lançar item: `product.stockQuantity = product.stockQuantity - quantity` (Gera `StockMovement` do tipo `EXIT`).
   - Ao remover item ou cancelar locação: `product.stockQuantity = product.stockQuantity + quantity` (Gera `StockMovement` do tipo `ENTRY`).
3. **Alerta de Estoque Mínimo:** Produtos cujo `stockQuantity <= minimumStock` são contabilizados automaticamente na resposta do dashboard (`/api/dashboard`) como alertas de reposição.

---

## 5. Dicionário e Descrição Completa de Classes

### 5.1 Entidades de Banco de Dados (`entity`)

#### 1. `BaseEntity` (Classe Abstrata Mapeada)
- **Tabela:** N/A (`@MappedSuperclass`)
- **Descrição:** Classe base que estende a auditoria e soft delete para todas as entidades.
- **Atributos:**
  - `active` (`Boolean`): Status de ativação do registro. Padrão `true`.
  - `deletedAt` (`LocalDateTime`): Timestamp de exclusão lógica (soft delete).
  - `createdAt` (`LocalDateTime`): Timestamp de criação gerado automaticamente.
  - `updatedAt` (`LocalDateTime`): Timestamp da última alteração.

#### 2. `Employee`
- **Tabela:** `employees`
- **Descrição:** Representa um funcionário/operador do sistema.
- **Atributos:**
  - `id` (`Long`, PK, Auto-incremento)
  - `name` (`String`, `nullable=false`, tam: 150): Nome completo.
  - `username` (`String`, `nullable=false`, `unique=true`, tam: 100): Usuário de login.
  - `password` (`String`, `nullable=false`): Hash BCrypt da senha.
  - `roles` (`Set<Role>`): Conjunto de papéis/permissões atribuídos ao funcionário.

#### 3. `Role`
- **Tabela:** `roles`
- **Descrição:** Tabela de cadastro de papéis de autorização.
- **Atributos:**
  - `id` (`Long`, PK)
  - `name` (`String`, `nullable=false`, `unique=true`): Código do papel (ex: `ROLE_ADMIN`, `ROLE_MANAGER`, `ROLE_RECEPTIONIST`).
  - `description` (`String`): Descrição legível do papel.

#### 4. `Suite`
- **Tabela:** `suites`
- **Descrição:** Cadastro de quartos/suítes do motel.
- **Atributos:**
  - `id` (`Long`, PK)
  - `number` (`Integer`, `nullable=false`, `unique=true`): Número da porta da suíte.
  - `type` (`SuiteType`, FK `type_id`): Categoria da suíte (Ex: Standard, Luxo, Presidencial).
  - `hourlyRate` (`BigDecimal`, `precision=10, scale=2`): Tarifa base cobrada por hora.
  - `overnightRate` (`BigDecimal`, `precision=10, scale=2`): Tarifa cobrada por pernoite.
  - `status` (`SuiteStatus`, FK `status_id`): Status atual (AVAILABLE, OCCUPIED, CLEANING, MAINTENANCE).
  - `description` (`String`, tam: 500): Descrição dos itens e atrativos da suíte.

#### 5. `Product`
- **Tabela:** `products`
- **Descrição:** Itens de frigobar e serviços vendidos aos clientes.
- **Atributos:**
  - `id` (`Long`, PK)
  - `name` (`String`, `nullable=false`, tam: 150): Nome comercial do produto.
  - `description` (`String`, tam: 500): Descrição detalhada.
  - `price` (`BigDecimal`, `precision=10, scale=2`): Preço de venda atual.
  - `stockQuantity` (`Integer`, `default=0`): Saldo atual físico em estoque.
  - `minimumStock` (`Integer`, `default=5`): Nível mínimo para disparo de alerta de reposição.

#### 6. `Shift`
- **Tabela:** `shifts`
- **Descrição:** Registro dos turnos operacionais de trabalho na recepção.
- **Atributos:**
  - `id` (`Long`, PK)
  - `startDateTime` (`LocalDateTime`, `nullable=false`): Data/hora de abertura do turno.
  - `endDateTime` (`LocalDateTime`): Data/hora de encerramento do turno.
  - `employee` (`Employee`, FK `employee_id`): Funcionário responsável pela abertura.
  - `status` (`ShiftStatus`, FK `status_id`): Status do turno (`OPEN` ou `CLOSED`).
  - `notes` (`String`, tam: 500): Observações de abertura/fechamento.
  - `expectedBalance` (`BigDecimal`): Valor total esperado em caixa no fechamento.
  - `declaredBalance` (`BigDecimal`): Valor físico declarado pelo operador no fechamento.
  - `balanceDifference` (`BigDecimal`): Sobra ou falta de caixa (`declaredBalance - expectedBalance`).

#### 7. `Rental`
- **Tabela:** `rentals`
- **Descrição:** Registro de ocupação e locação de uma suíte.
- **Atributos:**
  - `id` (`Long`, PK)
  - `suite` (`Suite`, FK `suite_id`): Suíte locada.
  - `startTime` (`LocalDateTime`, `nullable=false`): Data/hora de check-in.
  - `endTime` (`LocalDateTime`): Data/hora de check-out.
  - `rentedBy` (`Employee`, FK `rented_by_id`): Funcionário que realizou o check-in.
  - `closedBy` (`Employee`, FK `closed_by_id`): Funcionário que realizou o check-out.
  - `shift` (`Shift`, FK `shift_id`): Turno em que a locação foi aberta.
  - `closingShift` (`Shift`, FK `closing_shift_id`): Turno em que a locação foi encerrada e faturada.
  - `baseRateAtStart` (`BigDecimal`): Congelamento do preço base da suíte no momento do check-in.
  - `consumption` (`Consumption`): Relação 1:1 com a comanda de consumo da locação.
  - `discountAmount` (`BigDecimal`): Valor de desconto concedido no check-out.
  - `totalValue` (`BigDecimal`): Valor total final pago pela locação.
  - `status` (`RentalStatus`, FK `status_id`): Status da locação (`IN_PROGRESS`, `FINISHED`, `CANCELLED`).
  - `rentalType` (`RentalTypeEnum`): Modalidade da estadia (`HOURLY` ou `OVERNIGHT`).

#### 8. `Consumption` & `ConsumptionItem`
- **Tabelas:** `consumptions` e `consumption_items`
- **Descrição:** Comanda e itens consumidos pelo cliente durante a hospedagem.
- **Atributos de `ConsumptionItem`:**
  - `id` (`Long`, PK)
  - `product` (`Product`, FK `product_id`): Produto consumido.
  - `quantity` (`Integer`, `nullable=false`): Quantidade consumida.
  - `unitPrice` (`BigDecimal`): Snapshot do preço unitário no momento do lançamento.

#### 9. `StockMovement`
- **Tabela:** `stock_movements`
- **Descrição:** Histórico de auditoria de entradas e saídas de estoque.
- **Atributos:**
  - `id` (`Long`, PK)
  - `product` (`Product`, FK `product_id`): Produto movimentado.
  - `type` (`MovementType`, FK `type_id`): Tipo de movimentação (`ENTRY` para entrada, `EXIT` para saída).
  - `quantity` (`Integer`, `nullable=false`): Quantidade movimentada.
  - `reason` (`String`, tam: 500): Motivo da movimentação (ex: consumo de locação, reposição de fornecedor, ajuste manual).
  - `employee` (`Employee`, FK `employee_id`): Funcionário que registrou a movimentação.
  - `dateTime` (`LocalDateTime`): Timestamp do evento.

---

### 5.2 DTOs de Requisição / Validação (`dto/request`)

| Classe DTO | Campo | Restrições & Validation Annotations | Descrição & Exemplo |
| :--- | :--- | :--- | :--- |
| **`LoginRequest`** | `username` | `@NotBlank` | Nome de usuário (Ex: `"admin"`) |
| | `password` | `@NotBlank` | Senha em texto puro (Ex: `"admin123"`) |
| **`EmployeeRequest`** | `name` | `@NotBlank`, `@Size(max=150)` | Nome completo do funcionário |
| | `username` | `@NotBlank`, `@Size(max=100)` | Username único para acesso |
| | `password` | `@NotBlank`, `@Size(min=6)` | Senha (mínimo de 6 caracteres) |
| | `roleIds` | `@NotEmpty` | Conjunto de IDs dos papéis (Ex: `[1, 2]`) |
| **`SuiteRequest`** | `number` | `@NotNull`, `@Positive` | Número da porta (Ex: `101`) |
| | `typeId` | `@NotNull` | ID do tipo da suíte (Ex: `2`) |
| | `hourlyRate` | `@NotNull`, `@Positive` | Tarifa por hora em BRL (Ex: `120.00`) |
| | `overnightRate` | `@NotNull`, `@Positive` | Tarifa de pernoite em BRL (Ex: `350.00`) |
| | `description` | `@Size(max=500)` | Descrição dos acessórios |
| **`ProductRequest`** | `name` | `@NotBlank`, `@Size(max=150)` | Nome do produto (Ex: `"Heineken 330ml"`) |
| | `description` | `@Size(max=500)` | Descrição |
| | `price` | `@NotNull`, `@Positive` | Preço de venda (Ex: `15.50`) |
| | `stockQuantity`| `@NotNull`, `@PositiveOrZero` | Estoque inicial |
| | `minimumStock` | `@NotNull`, `@PositiveOrZero` | Ponto de pedido/alerta |
| **`ShiftRequest`** | `employeeId` | Opcional | ID do funcionário (padrão: usuário logado) |
| | `notes` | Opcional | Observações de abertura |
| **`ShiftCloseRequest`**| `declaredBalance`| `@NotNull`, `@PositiveOrZero` | Saldo físico contado na gaveta (Ex: `1250.00`) |
| | `notes` | `@Size(max=500)` | Justificativa em caso de divergência |
| **`RentalRequest`** | `suiteId` | `@NotNull` | ID da suíte a ser ocupada |
| | `rentalType` | Opcional (padrão: `HOURLY`)| Modalidade (`HOURLY` ou `OVERNIGHT`) |
| **`RentalCloseRequest`**| `discountAmount`| Opcional, `@PositiveOrZero` | Desconto concedido no fechamento |
| **`ConsumptionItemRequest`**| `productId` | `@NotNull` | ID do produto consumido |
| | `quantity` | `@NotNull`, `@Positive` | Quantidade consumida |
| **`StockMovementRequest`**| `productId` | `@NotNull` | ID do produto |
| | `quantity` | `@NotNull`, `@Positive` | Quantidade movimentada |
| | `reason` | `@NotBlank`, `@Size(max=500)` | Motivo da movimentação |

---

### 5.3 DTOs de Resposta / Saída (`dto/response`)

- **`LoginResponse`:** Retorna o `accessToken` JWT, tipo de token (`Bearer`), tempo de expiração em segundos (`180s`) e dados resumidos do funcionário logado (`EmployeeResponse`).
- **`ShiftResponse`:** Dados detalhados do turno, incluindo horários de abertura/fechamento, operador, status, e os valores de reconciliação de caixa (`expectedBalance`, `declaredBalance`, `balanceDifference`).
- **`RentalResponse`:** Payload completo da locação: ID, suíte, horários, funcionário de abertura, funcionário de fechamento, modalidade (`HOURLY`/`OVERNIGHT`), tarifa congelada na entrada (`baseRateAtStart`), lista de produtos consumidos em `consumption`, desconto aplicado e valor total consolidado.
- **`DashboardResponse`:** Visão consolidada contendo métricas de ocupação em tempo real (`OccupancyMetricsResponse`), balanço financeiro acumulado do turno ativo (`ActiveShiftFinancialResponse`) e quantidade de produtos em alerta de estoque crítico.
- **`AuditRevisionResponse<T>`:** Retorna o histórico de revisões auditadas pelo Hibernate Envers, contendo número da revisão, data/hora da alteração, usuário responsável, tipo de alteração (`ADD`, `MOD`, `DEL`) e o snapshot da entidade naquela revisão.

---

### 5.4 Camada de Serviços e Validadores (`service`)

#### Módulo Auth & Segurança
- `AuthService`: Realiza a autenticação de credenciais via `AuthenticationManager`, gera tokens JWT e gerencia o cookie HttpOnly do Refresh Token.
- `CustomUserDetailsService`: Carrega os dados do funcionário e converte suas `Role`s para `GrantedAuthority` do Spring Security.

#### Módulo de Validação Isolada
- `ValidateShiftService`: Garante que apenas 1 turno esteja aberto por vez (`validateNoOpenShiftExists()`) e recupera o turno ativo (`getOpenShiftEntity()`).
- `ValidateRentalService`: Valida o estado da locação, permissões de gerência para cancelamento/estorno e obtém entidades por código de lookup.
- `ValidateProductService`: Verifica se o produto está ativo e se há quantidade suficiente em estoque antes de permitir vendas.
- `ValidateSuiteService`: Garante que a suíte esteja no status `AVAILABLE` antes de permitir novo check-in.
- `ValidateEmployeeService`: Garante unicidade de username e checa status ativo.

#### Módulo Operacional Principal
- `ShiftService`: Gerencia a abertura e encerramento com cálculo de reconciliação financeira de caixa.
- `RentalService`: Processa check-in, adição e remoção de consumo, cálculo de permanência/tolerância/horas extras no check-out e cancelamento com estorno.
- `RentalPdfService`: Utiliza biblioteca de geração de PDF para construir e transmitir via stream o comprovante fiscal/operacional da estadia.
- `ProductService` & `StockMovementService`: Gestão de catálogo de produtos e lançamentos manuais/automáticos de estoque.

---

### 5.5 Tratamento de Exceções e Respostas de Erro (`exception`)

O sistema conta com um manipulador global de exceções (`GlobalExceptionHandler`) que intercepta erros e retorna o DTO padronizado **`ApiErrorResponse`**:

```json
{
  "timestamp": "29/08/2026 16:45:10",
  "status": 400,
  "error": "Business Rule Violation",
  "message": "Cannot open a new shift while another shift is still OPEN. Only one shift can be open at a time.",
  "path": "/api/shifts/open",
  "fieldErrors": null
}
```

#### Mapeamento de Exceções para Status HTTP:
- **`ResourceNotFoundException` $\rightarrow$ `404 NOT FOUND`:** Registro ou recurso não encontrado por ID/código.
- **`BusinessException` $\rightarrow$ `400 BAD REQUEST`:** Violação de regra de negócio (ex: estoque insuficiente, suíte ocupada, tentativa de abrir 2º turno).
- **`UnauthorizedException` $\rightarrow$ `401 UNAUTHORIZED`:** Credenciais inválidas ou token expirado.
- **`ForbiddenException` $\rightarrow$ `403 FORBIDDEN`:** Usuário sem permissão necessária (ex: recepcionista tentando cancelar locação).
- **`MethodArgumentNotValidException` $\rightarrow$ `400 BAD REQUEST`:** Erros de validação nos campos do DTO (`@Valid`), retornando detalhamento em `fieldErrors`.

---

## 6. Catálogo Completo de Endpoints da API REST

### 6.1 Autenticação (`/api/auth`)

| Método | Endpoint | Descrição | Permissão | Body / Parâmetros | Status Sucesso |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Realiza login do funcionário. Retorna Access Token (3 min) e define Cookie HttpOnly Refresh Token (1h). | Público | `LoginRequest` | `200 OK` |
| `POST` | `/api/auth/refresh` | Utiliza o Cookie `refreshToken` para gerar novo Access Token sem re-pedir senha. | Público | Cookie `refreshToken` | `200 OK` |
| `POST` | `/api/auth/logout` | Invalida e limpa o Cookie HttpOnly de Refresh Token. | Público | Nenhum | `200 OK` |

---

### 6.2 Turnos (`/api/shifts`)

| Método | Endpoint | Descrição | Permissão | Body / Parâmetros | Status Sucesso |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/shifts` | Consulta paginada de turnos com suporte a filtros via Specification. | Autenticado | `ShiftFilterRequest` (Query) | `200 OK` |
| `GET` | `/api/shifts/open` | Retorna os dados do único turno atualmente **ABERTO**. | Autenticado | Nenhum | `200 OK` |
| `POST` | `/api/shifts/open` | Abre um novo turno vinculado ao operador logado. Falha se houver turno aberto. | Autenticado | `ShiftRequest` (opcional) | `210 CREATED` |
| `PUT` | `/api/shifts/{id}/close` | Encerra o turno, recebe o saldo físico em caixa e executa a reconciliação financeira. | Autenticado | `ShiftCloseRequest` | `200 OK` |

---

### 6.3 Locações (`/api/rentals`)

| Método | Endpoint | Descrição | Permissão | Body / Parâmetros | Status Sucesso |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/rentals` | Pesquisa de locações paginada por status, data, suíte e funcionário. | Autenticado | `RentalFilterRequest` (Query) | `200 OK` |
| `GET` | `/api/rentals/{id}` | Busca os detalhes completos de uma locação por ID. | Autenticado | `id` (Path) | `200 OK` |
| `GET` | `/api/rentals/{id}/pdf` | Gera e faz o download/stream do comprovante em PDF da locação. | Autenticado | `id` (Path) | `200 OK` (`application/pdf`) |
| `POST` | `/api/rentals` | Realiza check-in na suíte, alterando status para `OCCUPIED` e congelando a tarifa. | Autenticado | `RentalRequest` | `201 CREATED` |
| `POST` | `/api/rentals/{id}/consumption` | Adiciona item consumido à locação e decreta o saldo do produto no estoque. | Autenticado | `ConsumptionItemRequest` | `200 OK` |
| `DELETE`| `/api/rentals/{id}/consumption/items/{itemId}` | Restaura o estoque e remove o item consumido da locação. | `ADMIN`, `MANAGER` | `id`, `itemId` (Path) | `200 OK` |
| `PUT` | `/api/rentals/{id}/close` | Encerra a locação (check-out), calcula estadias/tolerâncias e move suíte para `CLEANING`. | Autenticado | `RentalCloseRequest` (opcional) | `200 OK` |
| `PUT` | `/api/rentals/{id}/cancel` | Cancela a locação em andamento, devolve todo o consumo ao estoque e libera a suíte. | `ADMIN`, `MANAGER` | `id` (Path) | `200 OK` |

---

### 6.4 Produtos (`/api/products`)

| Método | Endpoint | Descrição | Permissão | Body / Parâmetros | Status Sucesso |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/products` | Consulta paginada de produtos com filtros de nome e estoque mínimo. | Autenticado | `ProductFilterRequest` | `200 OK` |
| `GET` | `/api/products/{id}` | Detalhes do produto por ID. | Autenticado | `id` (Path) | `200 OK` |
| `POST` | `/api/products` | Cadastra novo produto no catálogo. | `ADMIN`, `MANAGER` | `ProductRequest` | `201 CREATED` |
| `PUT` | `/api/products/{id}` | Atualiza dados e preços do produto. | `ADMIN`, `MANAGER` | `ProductRequest` | `200 OK` |
| `DELETE`| `/api/products/{id}` | Realiza soft delete do produto. | `ADMIN`, `MANAGER` | `id` (Path) | `204 NO CONTENT` |

---

### 6.5 Suítes (`/api/suites`)

| Método | Endpoint | Descrição | Permissão | Body / Parâmetros | Status Sucesso |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/suites` | Consulta paginada de suítes por status e tipo. | Autenticado | `SuiteFilterRequest` | `200 OK` |
| `GET` | `/api/suites/{id}` | Detalhes de uma suíte por ID. | Autenticado | `id` (Path) | `200 OK` |
| `POST` | `/api/suites` | Cadastra nova suíte e suas tarifas. | `ADMIN`, `MANAGER` | `SuiteRequest` | `201 CREATED` |
| `PUT` | `/api/suites/{id}` | Atualiza número, tarifas ou tipo da suíte. | `ADMIN`, `MANAGER` | `SuiteRequest` | `200 OK` |
| `DELETE`| `/api/suites/{id}` | Realiza soft delete da suíte. | `ADMIN`, `MANAGER` | `id` (Path) | `204 NO CONTENT` |

---

### 6.6 Movimentações de Estoque (`/api/stock-movements`)

| Método | Endpoint | Descrição | Permissão | Body / Parâmetros | Status Sucesso |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/stock-movements` | Lista histórico de entradas e saídas de estoque. | `ADMIN`, `MANAGER` | `StockMovementFilterRequest` | `200 OK` |
| `POST` | `/api/stock-movements/entry` | Registra entrada manual de mercadorias no estoque. | `ADMIN`, `MANAGER` | `StockMovementRequest` | `201 CREATED` |
| `POST` | `/api/stock-movements/exit` | Registra saída/baixa manual de estoque (ex: avaria, perda). | `ADMIN`, `MANAGER` | `StockMovementRequest` | `201 CREATED` |

---

### 6.7 Funcionários e Roles (`/api/employees` & `/api/roles`)

| Método | Endpoint | Descrição | Permissão | Body / Parâmetros | Status Sucesso |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/employees` | Lista funcionários cadastrados. | `ADMIN` | `EmployeeFilterRequest` | `200 OK` |
| `POST` | `/api/employees` | Cadastra novo funcionário e atribui roles. | `ADMIN` | `EmployeeRequest` | `201 CREATED` |
| `PUT` | `/api/employees/{id}` | Atualiza cadastro do funcionário. | `ADMIN` | `EmployeeRequest` | `200 OK` |
| `DELETE`| `/api/employees/{id}` | Desativa (soft delete) um funcionário. | `ADMIN` | `id` (Path) | `204 NO CONTENT` |
| `GET` | `/api/roles` | Lista todos os papéis de acesso do sistema. | `ADMIN` | Nenhum | `200 OK` |

---

### 6.8 Dashboard & Indicadores (`/api/dashboard`)

| Método | Endpoint | Descrição | Permissão | Body / Parâmetros | Status Sucesso |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/dashboard` | Retorna a visão completa em tempo real (ocupação, faturamento do turno ativo, alertas de estoque) e indicadores financeiros por período. Suporta filtros por data inicial e final. | Autenticado | `DashboardFilterRequest` (Query: `startDate`, `endDate`, `initialDate`, `finalDate`) | `200 OK` |
| `GET` | `/api/dashboard/occupancy` | Retorna percentual e contagem de suítes por status (`OCCUPIED`, `AVAILABLE`, `CLEANING`, `MAINTENANCE`). | Autenticado | Nenhum | `200 OK` |
| `GET` | `/api/dashboard/financials` | Retorna o faturamento acumulado no turno ativo separando receitas de estadias vs consumo. | Autenticado | Nenhum | `200 OK` |
| `GET` | `/api/dashboard/period-financials` | Retorna indicadores financeiros consolidados (faturamento total, estadias, consumo, ticket médio, distribuição por modalidade `HOURLY`/`OVERNIGHT` e evolução diária) filtrados por intervalo de datas. | Autenticado | `DashboardFilterRequest` (Query: `startDate`/`initialDate`, `endDate`/`finalDate`) | `200 OK` |

---

### 6.9 Lookups e Auditoria (`/api/lookup` & `/api/audit`)

| Método | Endpoint | Descrição | Permissão | Body / Parâmetros | Status Sucesso |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/lookup/suite-types` | Tabela de domínio: Tipos de suíte. | Autenticado | Nenhum | `200 OK` |
| `GET` | `/api/lookup/suite-statuses` | Tabela de domínio: Status de suíte. | Autenticado | Nenhum | `200 OK` |
| `GET` | `/api/lookup/shift-statuses` | Tabela de domínio: Status de turno. | Autenticado | Nenhum | `200 OK` |
| `GET` | `/api/lookup/rental-statuses` | Tabela de domínio: Status de locação. | Autenticado | Nenhum | `200 OK` |
| `GET` | `/api/lookup/movement-types` | Tabela de domínio: Tipos de movimentação de estoque. | Autenticado | Nenhum | `200 OK` |
| `GET` | `/api/audit/revisions/{entity}/{id}` | Retorna todo o histórico de alterações (snapshots, timestamps, usuário) registrado pelo Hibernate Envers. | `ADMIN`, `MANAGER` | `entity` (ex: `"products"`), `id` | `200 OK` |

---
