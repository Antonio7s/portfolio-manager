# 📁 Portfolio Manager

Sistema de **gerenciamento de ciclo de vida de projetos** e **alocação de membros**, desenvolvido como desafio técnico utilizando Java 21 e Spring Boot 3. A aplicação expõe uma API REST completa para criação, acompanhamento e controle de portfólio de projetos, com validações robustas de negócio, controle de status e geração de relatórios gerenciais.

---

## 🛠️ Stack Tecnológica

| Tecnologia | Versão | Finalidade |
|---|---|---|
| **Java** | 21 | Linguagem principal |
| **Spring Boot** | 3.3.0 | Framework principal |
| **Spring Data JPA / Hibernate** | — | Persistência e ORM |
| **PostgreSQL** | 15+ | Banco de dados relacional |
| **Spring Security** | — | Autenticação e controle de acesso |
| **OpenFeign** | — | Integração com API externa de membros |
| **MapStruct** | 1.5.5 | Mapeamento de DTOs |
| **Lombok** | — | Redução de boilerplate |
| **SpringDoc / Swagger** | 2.5.0 | Documentação interativa da API |
| **JUnit 5 + Mockito** | — | Testes unitários |

---

## ⚙️ Pré-requisitos

Antes de executar, certifique-se de ter instalado:

- **JDK 21** (Eclipse Temurin recomendado)
- **Apache Maven 3.9+**
- **PostgreSQL** rodando localmente

Crie o banco de dados antes de subir a aplicação:
```sql
CREATE DATABASE portfolio_db;
```

---

## 🚀 Como Executar Localmente

> **Importante para usuários Windows:** Caso o diretório do projeto contenha caracteres especiais (como acentos), utilize `mvn clean package` seguido de `java -jar` diretamente para evitar erros de encoding no classpath do Maven.

### Passo 1 — Compilar e empacotar
```bash
mvn clean package -DskipTests
```

### Passo 2 — Subir a aplicação
```bash
java -jar target/portfolio-manager-0.0.1-SNAPSHOT.jar
```

A API estará disponível em: **`http://localhost:8080`**

---

## 🔐 Acesso e Documentação Interativa

A aplicação utiliza **Spring Security** com autenticação básica (HTTP Basic). Use as seguintes credenciais para acessar os endpoints protegidos e o Swagger:

| Campo | Valor |
|---|---|
| **Usuário** | `admin` |
| **Senha** | `123456` |

### Swagger UI
Acesse a documentação interativa e teste todos os endpoints diretamente pelo navegador:

👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

---

## 📐 Arquitetura e Organização de Pacotes

O projeto segue o padrão de camadas **MVC com separação por domínio**:

```
br.com.portfolio/
├── client/          # Integração com API externa (OpenFeign)
├── config/          # Configurações (Security, OpenAPI, Feign)
├── controller/      # Camada de apresentação (endpoints REST)
├── domain/          # Entidades JPA e Enums de negócio
├── dto/             # Records de entrada e saída (Request/Response)
├── exception/       # Exceções de negócio e handler global
├── mapper/          # Interfaces MapStruct
├── repository/      # Interfaces Spring Data JPA
└── service/         # Regras de negócio (Interface + Implementação)
```

---

## 📋 Endpoints Principais

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/projetos` | Criar novo projeto |
| `GET` | `/api/projetos` | Listar projetos (paginação + filtros) |
| `GET` | `/api/projetos/{id}` | Buscar projeto por ID |
| `PATCH` | `/api/projetos/{id}/status` | Alterar status do projeto |
| `POST` | `/api/projetos/{id}/membros/{idMembro}` | Associar membro ao projeto |
| `DELETE` | `/api/projetos/{id}` | Excluir projeto |
| `GET` | `/api/projetos/relatorio` | Gerar relatório resumido do portfólio |
| `GET` | `/api/membros` | Listar membros (mock local) |

---

## 📏 Regras de Negócio Implementadas

### Classificação de Risco (calculada dinamicamente, `@Transient`)
| Risco | Critério |
|---|---|
| **BAIXO** | Orçamento ≤ R$ 100.000 **e** prazo ≤ 3 meses |
| **ALTO** | Orçamento > R$ 500.000 **ou** prazo > 6 meses |
| **MÉDIO** | Todos os demais casos |

### Fluxo de Status (transição sequencial obrigatória)
```
EM_ANALISE → ANALISE_REALIZADA → ANALISE_APROVADA → INICIADO → PLANEJADO → EM_ANDAMENTO → ENCERRADO
                                                                                          ↘ CANCELADO (qualquer etapa)
```

### Alocação de Membros
- Apenas membros com atribuição **"funcionário"** podem ser associados.
- Cada projeto suporta no **máximo 10 membros**.
- Um membro não pode estar alocado em mais de **3 projetos ativos** simultaneamente (status diferente de `ENCERRADO` ou `CANCELADO`).

### Exclusão de Projetos
Projetos com status `INICIADO`, `EM_ANDAMENTO` ou `ENCERRADO` **não podem ser excluídos**.

---

## 🏗️ Decisões de Arquitetura e Trade-offs

### Membros e Ciclo de Vida do Projeto
Por decisão de design de negócio, os projetos são criados com status `EM_ANALISE` e com a lista de membros **vazia**. Isso reflete a realidade de um portfólio corporativo, onde a alocação de equipe ocorre apenas após a aprovação do projeto (`ANALISE_APROVADA`).

A regra de limite de membros (mínimo de 1 membro associado para projetos em execução e máximo de 10) é validada no **endpoint de associação** (`POST /{id}/membros/{idMembro}`), respeitando o princípio de responsabilidade única e garantindo que a validação ocorra no momento correto do ciclo de vida.

### Integração com API Externa (Mock Local)
A integração com a API de membros é feita via **OpenFeign**. Para o ambiente de desenvolvimento local, um `MockMembrosController` intercepta as chamadas, dispensando a necessidade de uma API externa real durante os testes. Os membros de ID 1 a 5 estão pré-configurados como funcionários no mock.

### Filtros e Paginação via JPA Specifications
A listagem de projetos utiliza **`JpaSpecificationExecutor`** com predicados dinâmicos construídos em tempo de execução. Isso elimina a necessidade de múltiplos métodos no repositório para cada combinação de filtro, mantendo o código limpo e extensível.

---

## 🧪 Testes Unitários

A suíte de testes cobre as principais regras de negócio da camada `Service`, utilizando **JUnit 5** e **Mockito** com injeção de dependências via `@InjectMocks` e `@Mock`.

Para executar os testes:
```bash
mvn clean test -Dtest=ProjetoServiceTest
```

---

## 👨‍💻 Autor

Desenvolvido por **Antonio** como parte de um processo seletivo para vaga de Desenvolvedor Java Sênior.
