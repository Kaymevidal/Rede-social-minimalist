# Rede Social Minimalista — API RESTful

API RESTful construída com Spring Boot, Java 21, MySQL e Docker.  
Cobre CRUD de usuários e posts, sistema de follows e feed personalizado.

---

## Stack

| Tecnologia | Versao |
|---|---|
| Java | 21 |
| Spring Boot | 3.2.5 |
| MySQL | 8.0 |
| Docker / Docker Compose | — |

---

## Como rodar

### Com Docker (recomendado)

```bash
cp .env.example .env
docker compose up --build
```

A API sobe em `http://localhost:8080`.

### Localmente (MySQL externo)

```bash
# Configure as variaveis de ambiente ou edite application.properties
export DB_HOST=localhost DB_NAME=redesocial DB_USER=root DB_PASS=root

mvn spring-boot:run
```

---

## Estrutura do projeto

```
src/main/java/com/redesocial/
├── config/          AppConfig (BCryptPasswordEncoder)
├── controller/      UserController, PostController, FeedController
├── dto/
│   ├── request/     UserCreateRequest, UserUpdateRequest, PostCreateRequest, PostUpdateRequest
│   └── response/    UserResponse, PostResponse, PageResponse<T>
├── entity/          User, Post, Follow, Like
├── exception/       ResourceNotFoundException, BusinessException, GlobalExceptionHandler
├── repository/      UserRepository, PostRepository, FollowRepository, LikeRepository
└── service/         UserService, PostService, FeedService
```

---

## Modelo de dados

```
users          posts           follows           likes
─────────      ────────────    ─────────────     ────────────
id (PK)        id (PK)         id (PK)           id (PK)
username       content         follower_id (FK)  user_id (FK)
email          image_url       following_id (FK) post_id (FK)
password       user_id (FK)    created_at        created_at
bio            likes_count
avatar_url     created_at
created_at     updated_at
updated_at
```

---

## Endpoints

### Usuarios  `POST /api/users`

| Metodo | Rota | Descricao |
|---|---|---|
| POST | `/api/users` | Cria usuario |
| GET | `/api/users` | Lista usuarios (paginado, `?search=nome`) |
| GET | `/api/users/{id}` | Busca usuario por id |
| PUT | `/api/users/{id}` | Atualiza usuario |
| DELETE | `/api/users/{id}` | Remove usuario |
| POST | `/api/users/{id}/follow/{targetId}` | Seguir usuario |
| DELETE | `/api/users/{id}/unfollow/{targetId}` | Deixar de seguir |
| GET | `/api/users/{id}/followers` | Lista seguidores |
| GET | `/api/users/{id}/following` | Lista quem o usuario segue |

### Posts

| Metodo | Rota | Descricao |
|---|---|---|
| POST | `/api/posts` | Cria post |
| GET | `/api/posts` | Lista posts (`?viewerId=1`) |
| GET | `/api/posts/{id}` | Busca post por id |
| GET | `/api/posts/user/{userId}` | Posts de um usuario |
| PUT | `/api/posts/{id}?requesterId=1` | Edita post |
| DELETE | `/api/posts/{id}?requesterId=1` | Remove post |
| POST | `/api/posts/{id}/like?userId=1` | Curtir post |
| DELETE | `/api/posts/{id}/like?userId=1` | Descurtir post |

### Feed

| Metodo | Rota | Descricao |
|---|---|---|
| GET | `/api/feed/{userId}` | Feed personalizado (posts de seguidos) |

Todos os endpoints de listagem suportam paginacao: `?page=0&size=20&sort=createdAt,desc`

---

## Exemplos curl

```bash
# Criar usuario
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"username":"joao","email":"joao@exemplo.com","password":"senha123"}'

# Criar post
curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -d '{"content":"Meu primeiro post!","authorId":1}'

# Seguir usuario
curl -X POST http://localhost:8080/api/users/1/follow/2

# Ver feed do usuario 1
curl http://localhost:8080/api/feed/1

# Curtir post
curl -X POST "http://localhost:8080/api/posts/1/like?userId=1"
```

---

## Decisoes de design

- **Contador desnormalizado** (`likes_count` em `Post`): evita `COUNT(*)` a cada leitura do feed.
- **Feed pull model**: consulta ao vivo com JPQL + paginacao. Suficiente para escala moderada. Para alta escala, considerar fanout pre-computado.
- **Unique constraints no banco**: além da validacao na camada de servico, o banco garante integridade (par follower/following, par user/post em likes).
- **BCrypt fator 12**: custo razoavel entre seguranca e latencia (~300ms no hardware moderno).
- **readOnly = true** em transacoes de leitura: hint para o Hibernate nao fazer dirty checking e para o JDBC usar replicas de leitura se configuradas.
