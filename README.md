# Rede Social Minimalista

API REST robusta em Spring Boot 3 com autenticacao, feed personalizado e sistema de followers.

Uma rede social backend production-ready construida com Spring Boot 3 e Java 21. Foco em padroes REST, seguranca e performance. Containerizada com Docker para deploy facil.

## Problema Resolvido

APIs de rede social costumam ser:
- Monoliticas e dificeis de manter
- Sem autenticacao adequada
- Feed desotimizado (N+1 queries)
- Sem containerizacao

Este projeto mostra como fazer tudo certo desde o inicio.

## Tech Stack

Backend:       Spring Boot 3.x | Java 21
Banco:         MySQL 8+
Autenticacao:  JWT Token
ORM:           JPA/Hibernate
Cache:         Redis (optional)
DevOps:        Docker | Docker Compose

## Arquitetura

REST API (Spring Boot)
|
Controllers --> Services --> JPA
|
  User Controller
  Post Controller
  Follow Controller
  Feed Controller
|
MySQL Database

## Features

### 1. Gerenciamento de Usuarios

POST   /api/users              // Criar usuario
GET    /api/users/{id}         // Buscar perfil
PUT    /api/users/{id}         // Atualizar perfil
DELETE /api/users/{id}         // Deletar conta

- Validacao de email unico
- Hash seguro de senhas (bcrypt)
- Atualizacao de bio e foto

### 2. Autenticacao JWT

POST /api/auth/login           // Login
POST /api/auth/refresh         // Refresh token
// Header: Authorization: Bearer <token>

- Token JWT com expiracao
- Refresh token automatico
- Seguranca CORS configuravel

### 3. Sistema de Posts

POST   /api/posts              // Criar post
GET    /api/posts/{id}         // Buscar post
PUT    /api/posts/{id}         // Editar proprio post
DELETE /api/posts/{id}         // Deletar proprio post
GET    /api/posts              // Listar com paginacao

- Timestamps automaticos (created_at, updated_at)
- Suporte a paginacao
- Soft delete (arquivamento)

### 4. Sistema de Followers

POST   /api/users/{id}/follow      // Seguir usuario
DELETE /api/users/{id}/follow      // Deixar de seguir
GET    /api/users/{id}/followers   // Listar seguidores
GET    /api/users/{id}/following   // Listar seguindo

- Validacoes (nao seguir a si mesmo)
- Relacionamentos otimizados

### 5. Feed Personalizado

GET /api/feed                  // Feed dos seguidos
GET /api/feed/trending         // Posts populares

- Otimizado com indices no banco
- Ordem por data + relevancia
- Suporte a filtros (hashtags, etc)

## Como Usar

### Pre-requisitos

- Java 21+
- MySQL 8+
- Maven 3.8+
- Docker (opcional)

### Setup Local

# 1. Clone
git clone https://github.com/Kaymevidal/Rede-social-minimalista.git
cd Rede-social-minimalista

# 2. Configure banco de dados
# application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/rede_social
spring.datasource.username=root
spring.datasource.password=sua_senha

# 3. Build
mvn clean package

# 4. Execute
mvn spring-boot:run
# API roda em http://localhost:8080

### Com Docker

# Build imagem
docker build -t rede-social:1.0 .

# Compose com MySQL
docker-compose up -d

# API em http://localhost:8080

## Exemplo de Uso

### 1. Criar Usuario

POST http://localhost:8080/api/users
Content-Type: application/json

{
  "nome": "Joao Silva",
  "email": "joao@example.com",
  "senha": "senha123",
  "bio": "Desenvolvedor Backend"
}

Response:
{
  "id": 1,
  "nome": "Joao Silva",
  "email": "joao@example.com",
  "bio": "Desenvolvedor Backend",
  "createdAt": "2024-07-21T10:30:00Z"
}

### 2. Fazer Login

POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "joao@example.com",
  "senha": "senha123"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "...",
  "expiresIn": 3600
}

### 3. Criar Post

POST http://localhost:8080/api/posts
Authorization: Bearer <token>
Content-Type: application/json

{
  "conteudo": "Ola mundo! Meu primeiro post. #desenvolvimento"
}

Response:
{
  "id": 1,
  "autorId": 1,
  "conteudo": "Ola mundo! Meu primeiro post. #desenvolvimento",
  "createdAt": "2024-07-21T10:35:00Z",
  "curtidas": 0
}

### 4. Seguir Usuario

POST http://localhost:8080/api/users/2/follow
Authorization: Bearer <token>

Response:
{
  "message": "Agora seguindo Joao Silva"
}

### 5. Buscar Feed

GET http://localhost:8080/api/feed?page=0&size=20
Authorization: Bearer <token>

Response:
{
  "content": [
    {
      "id": 5,
      "autorId": 2,
      "autorNome": "Maria",
      "conteudo": "Novo post",
      "createdAt": "2024-07-21T11:00:00Z",
      "curtidas": 3
    }
  ],
  "totalElements": 45,
  "totalPages": 3
}

## Seguranca

- Senhas com bcrypt (10 rounds)
- CORS configuravel
- JWT com refresh token
- Validacao de entrada
- SQL Injection prevenido (JPA)
- Rate limiting (opcional)

## Performance

Metrica                 | Valor
Response Time (media)   | <100ms
Requisicoes/segundo     | 1000+
Conexoes MySQL          | Pool de 10
Cache Redis             | Opcional

### Indices Otimizados

-- Feed performance
CREATE INDEX idx_posts_user_id_created 
ON posts(user_id, created_at DESC);

-- Seguidores
CREATE INDEX idx_followers_user_id 
ON followers(user_id);

## Desenvolvimento

### Estrutura de Pastas

src/
├── main/
│   ├── java/com/kaymeira/
│   │   ├── controller/      # REST endpoints
│   │   ├── service/         # Logica de negocio
│   │   ├── repository/      # Acesso a dados (JPA)
│   │   ├── model/           # Entidades
│   │   ├── config/          # Spring config (JWT, etc)
│   │   └── exception/       # Tratamento de erros
│   └── resources/
│       ├── application.properties
│       └── db/migration/    # Flyway/Liquibase
└── test/
    └── java/...             # Testes unitarios

### Rodando Testes

mvn test

# Teste de integracao
mvn verify

## Casos de Uso

- Rede social interna corporativa
- Plataforma de blog com seguimento
- Comunidade online
- Mural de anuncios
- Network profissional

## Deploy em Producao

### AWS ECS/EC2

# Build imagem
docker build -t 123456789.dkr.ecr.us-east-1.amazonaws.com/rede-social:1.0 .

# Push
docker push 123456789.dkr.ecr.us-east-1.amazonaws.com/rede-social:1.0

# Deploy via CloudFormation ou Terraform

### Heroku

git push heroku main

## Roadmap

- Sistema de curtidas em posts
- Comentarios em posts
- Direct messages entre usuarios
- Notificacoes real-time (WebSocket)
- Busca avancada (Elasticsearch)
- Upload de imagens (S3)
- Rate limiting por API key

## Sobre

Projeto demonstra:
- Spring Boot 3 com Java 21
- Padroes REST profissionais
- Seguranca (JWT, bcrypt)
- ORM eficiente (JPA/Hibernate)
- Containerizacao com Docker
- Otimizacao de queries
- Boas praticas de codigo

## Licenca

MIT

---

Perguntas? Abra uma issue: github.com/Kaymevidal/Rede-social-minimalista/issues
