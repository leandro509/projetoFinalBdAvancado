# 🐾 Sistema Pet Shop — API REST

API REST desenvolvida em **Java com Spring Boot** para gerenciamento de um sistema de Pet Shop.

O projeto aplica conceitos de desenvolvimento backend, incluindo **arquitetura em camadas, persistência de dados, autenticação e autorização com JWT, validação de dados, relacionamentos entre documentos no MongoDB e documentação de APIs**.

---

## 🚀 Funcionalidades

### 👤 Usuários

- Cadastro de usuários
- Autenticação através de login
- Geração de token JWT
- Autorização baseada em roles
- Controle de acesso para usuários e administradores

### 🐶 Pets

- Cadastro de pets
- Consulta de pets
- Atualização de pets
- Remoção de pets
- Associação de pets aos respectivos usuários

### 📅 Agendamentos

- Criação de agendamentos
- Consulta de agendamentos
- Atualização de agendamentos
- Remoção de agendamentos
- Associação de agendamentos aos pets
- Associação de múltiplos serviços a um agendamento

### 🛠️ Serviços

- Cadastro de serviços oferecidos pelo Pet Shop
- Consulta de serviços
- Atualização de serviços
- Remoção de serviços
- Associação de serviços aos agendamentos

---

## 🔐 Autenticação e autorização

A API utiliza **Spring Security** juntamente com **JSON Web Token (JWT)** para autenticação.

Após realizar o login, o usuário recebe um token que deve ser enviado no header das requisições protegidas:

```http
Authorization: Bearer <token>
```

O sistema possui controle de acesso baseado em roles:

```text
ROLE_USER
ROLE_ADMIN
```

Dessa forma, determinados recursos podem ser acessados somente por usuários que possuem a permissão necessária.

Por padrão todos os usuários recebem ROLE_USER, para se tornar admin deve ser alterado manualmente no banco de dados. Exemplo no `mongosh`:

```javascript
db.roles.insertOne({ _id: 2, nome: "ROLE_ADMIN" })   // só na primeira vez
db.database_sequences.updateOne({ _id: "roles" }, { $max: { seq: 2 } }, { upsert: true })
db.usuarios.updateOne({ email: "admin@email.com" }, { $addToSet: { roles: 2 } })
```

---

## 🏗️ Arquitetura

O projeto utiliza uma arquitetura baseada na separação de responsabilidades:

```text
┌─────────────────────┐
│      Controller     │
│   Entrada da API    │
└──────────┬──────────┘
           ↓
┌─────────────────────┐
│       Service       │
│   Regras de negócio │
└──────────┬──────────┘
           ↓
┌─────────────────────┐
│     Repository      │
│  Acesso aos dados   │
└──────────┬──────────┘
           ↓
┌─────────────────────┐
│       MongoDB       │
│      Database       │
└─────────────────────┘
```

O projeto também utiliza DTOs, componentes de segurança, configurações, tratamento de exceções e documentos mapeados com Spring Data MongoDB.

---

## 🧩 Modelo de domínio

O sistema possui como principais entidades:

```text
Usuario
   │
   ├──────────< Pet
   │              │
   │              └──────────< Agendamento >──────────< Servico
   │
   └──────────< Role
```

### Principais relacionamentos

- Um **Usuário** pode possuir vários Pets.
- Um **Usuário** pode possuir diferentes Roles.
- Um **Pet** pode possuir vários Agendamentos.
- Um **Agendamento** pode possuir vários Serviços.
- Um **Serviço** pode estar associado a vários Agendamentos.

Esses relacionamentos são implementados com **Spring Data MongoDB** usando `@DocumentReference`:
cada documento guarda apenas o id do documento relacionado (ex.: `{ pet: 1 }`, `{ servicos: [1, 2] }`),
e os lados inversos (pets de um usuário, agendamentos de um pet ou de um serviço) são buscados sob demanda.

Os ids continuam numéricos (`1, 2, 3...`): uma coleção `database_sequences` guarda um contador por coleção,
substituindo o auto incremento do PostgreSQL. A remoção em cascata (usuário → pets → agendamentos) é feita por um listener,
já que o MongoDB não possui chaves estrangeiras.

---

## 🛠️ Tecnologias utilizadas

| Tecnologia | Utilização |
|---|---|
| ☕ Java 25 | Linguagem principal |
| 🌱 Spring Boot 4.0.6 | Framework principal |
| 🔐 Spring Security | Autenticação e autorização |
| 🎟️ JWT | Autenticação baseada em tokens |
| 🗄️ Spring Data MongoDB | Persistência de dados |
| 🍃 MongoDB | Banco de dados (NoSQL, orientado a documentos) |
| 📋 Bean Validation | Validação dos dados |
| 📖 Springdoc OpenAPI | Documentação da API |
| 🛠️ Maven | Gerenciamento de dependências |
| ♻️ Lombok | Redução de código boilerplate |

---

## 📂 Estrutura do projeto

Uma visão simplificada da organização:

```text
src/
├── main/
│   ├── java/
│   │   └── com/leandro/projeto_petshop_web/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── database/
│   │       ├── dto/
│   │       ├── security/
│   │       ├── config/
│   │       └── exception/
│   │
│   └── resources/
│       └── application.yaml
│
└── test/
    └── java/
```

---

## ⚙️ Como executar o projeto

### Pré-requisitos

Antes de executar a aplicação, tenha instalado:

- Java 25
- Maven
- MongoDB (local, Docker ou MongoDB Atlas)
- Git

### 1. Clone o repositório

```bash
git clone https://github.com/leandro509/projetoFinal-ProgramacaoWeb.git
```

### 2. Entre no diretório

```bash
cd projetoFinal-ProgramacaoWeb
```

### 3. Configure o MongoDB

Suba uma instância do MongoDB. Com Docker, por exemplo:

```bash
docker run -d --name mongo-petshop -p 27017:27017 mongo:8
```

Não é preciso criar o banco nem as coleções: o banco `sistema_petshop` e as coleções são criados automaticamente na primeira gravação.

A conexão é configurada no arquivo `src/main/resources/application.yaml` pela variável de ambiente `MONGODB_URI`
(padrão: `mongodb://localhost:27017/sistema_petshop`):

```yaml
spring:
  mongodb:
    uri: ${MONGODB_URI:mongodb://localhost:27017/sistema_petshop}
```

Exemplo com usuário e senha ou Atlas:

```bash
export MONGODB_URI="mongodb+srv://usuario:senha@cluster.mongodb.net/sistema_petshop"
```

> **Importante:** não coloque credenciais reais no repositório. Utilize variáveis de ambiente para informações sensíveis.

### 4. Configure as variáveis de ambiente

As informações sensíveis ficam fora do código, em variáveis de ambiente:

| Variável | Obrigatória | Descrição |
|---|---|---|
| `JWT_KEY` | Sim | Chave secreta usada para assinar os tokens JWT. Mínimo de 32 caracteres. |
| `MONGODB_URI` | Não | Connection string do MongoDB. Padrão: `mongodb://localhost:27017/sistema_petshop`. Para o MongoDB Atlas, use a string do cluster com `/sistema_petshop` antes do `?`. |
| `JWT_EXPIRATION` | Não | Tempo de validade do token em milissegundos. Padrão: `900000` (15 minutos). |

Para gerar uma chave aleatória no PowerShell:

```powershell
[Convert]::ToBase64String((1..48 | ForEach-Object { Get-Random -Maximum 256 }) -as [byte[]])
```

No IntelliJ, configure as variáveis em *Run → Edit Configurations → Environment variables*, sem marcar *Store as project file*.

### 5. Execute a aplicação

Utilizando o Maven:

```bash
mvn spring-boot:run
```

Ou utilizando o Maven Wrapper:

**Windows:**

```bash
./mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run
```

---

## 📖 Documentação da API

A documentação da API foi desenvolvida utilizando **Swagger / OpenAPI**, permitindo visualizar de forma interativa os endpoints disponíveis, seus parâmetros, requisições e respostas.

### Endpoints da API
![Documentação de autenticação](docs/servicos.png)

![Documentação de pets](docs/autenticacoes.png)

![Documentação de serviços](docs/pets.png)

Com a aplicação em execução, a documentação pode ser acessada em:

```text
http://localhost:8080/swagger-ui/index.html
```

O Swagger UI permite testar os endpoints diretamente pelo navegador, incluindo os endpoints protegidos por autenticação JWT.

### 🔐 Autenticação no Swagger

Para utilizar os endpoints que exigem autenticação:

1. Realize o login através do endpoint de autenticação.
2. Copie o token JWT retornado.
3. Clique no botão **Authorize** no Swagger.
4. Informe o token no formato:

```text
Bearer SEU_TOKEN
```

5. Confirme a autorização.

Após isso, as requisições aos endpoints protegidos poderão utilizar automaticamente o token JWT.

### 📄 OpenAPI

A especificação OpenAPI da aplicação também pode ser acessada através do endpoint:

```text
http://localhost:8080/v3/api-docs
```

---

## 🔑 Fluxo de autenticação

O fluxo básico de autenticação funciona da seguinte forma:

```text
┌──────────────┐
│    Usuário   │
└──────┬───────┘
       │
       │ Login
       ↓
┌──────────────────┐
│   AuthController │
└────────┬─────────┘
         │
         ↓
┌──────────────────┐
│  Spring Security │
└────────┬─────────┘
         │
         ↓
┌──────────────────┐
│   JWT Service    │
└────────┬─────────┘
         │
         ↓
      JWT Token
         │
         ↓
┌──────────────────┐
│ Requisição futura│
└────────┬─────────┘
         │
         ↓
┌──────────────────┐
│    JWT Filter    │
└────────┬─────────┘
         │
         ↓
   Usuário autenticado
```

---

Para executar os testes:

```bash
mvn test
```

---

## 📌 Principais conceitos aplicados

Durante o desenvolvimento foram aplicados conceitos importantes do desenvolvimento backend:

- Programação Orientada a Objetos
- API REST
- HTTP
- Spring Boot
- Injeção de Dependências
- Arquitetura em camadas
- DTO
- Service Layer
- Repository Pattern
- Spring Data MongoDB
- Modelagem orientada a documentos
- Referências entre documentos
- MongoDB
- Bean Validation
- Tratamento de exceções
- Spring Security
- JWT
- Authentication
- Authorization
- Roles e Authorities
- OpenAPI / Swagger
- Maven
- Testes automatizados

---

## 🎯 Objetivo

O objetivo deste projeto foi desenvolver uma aplicação backend completa utilizando **Java e Spring Boot**, colocando em prática conceitos estudados durante minha formação em programação.

O projeto também foi utilizado para aprofundar conhecimentos em **APIs REST, banco de dados, segurança, autenticação JWT e desenvolvimento de aplicações backend**.

---

## 👨‍💻 Autor

**Leandro Nascimento**

GitHub: https://github.com/leandro509

---

## 📄 Licença

Este projeto foi desenvolvido para fins acadêmicos e de portfólio.
