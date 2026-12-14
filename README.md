# Rede Social Minimalista

API REST em Spring Boot 3 com usuários, posts, curtidas, sistema de seguidores e feed
personalizado. Projeto de portfólio, construído para exercitar modelagem de domínio,
paginação e design de API REST.

> **Estado atual:** a API está funcional e os endpoints abaixo respondem, mas **ainda não
> existe camada de autenticação**. Todos os endpoints estão abertos. A autenticação por
> JWT está desenhada e planejada — veja [Autenticação (planejado)](#autenticação-planejado)
> e [Limitações conhecidas](#limitações-conhecidas). Não use em produção neste estado.

## O problema

Um feed social parece simples até você precisar responder "quais posts das pessoas que eu
sigo, em ordem, paginados, com a contagem de curtidas e indicando quais eu já curti" sem
fazer uma consulta por post. O projeto existe para resolver esse tipo de problema:
relacionamento muitos-para-muitos entre usuários, contagem denormalizada de curtidas e
paginação consistente em todas as listagens.

## O que está implementado

- **Usuários** — cadastro com validação de username, e-mail e senha; atualização de perfil
  (bio, avatar); remoção; listagem paginada. Senha gravada apenas como hash BCrypt.
- **Posts** — criação com limite de 280 caracteres, edição, remoção, listagem geral e por
  autor, todas paginadas.
- **Curtidas** — curtir e descurtir, com contador denormalizado em `posts.likes_count` para
  evitar `COUNT` a cada leitura, e o campo `likedByViewer` na resposta.
- **Seguidores** — seguir e deixar de seguir, com listagem paginada de seguidores e de
  quem o usuário segue.
- **Feed** — posts dos usuários seguidos, paginado.
- **Paginação** — padrão de 20 itens por página, máximo de 100, com um envelope
  `PageResponse` uniforme (`content`, `page`, `size`, `totalElements`, `totalPages`,
  `first`, `last`).
- **Tratamento de erro** — `GlobalExceptionHandler` centralizado, com `BusinessException` e
  `ResourceNotFoundException` próprias.
- **Documentação interativa** — OpenAPI 3 via springdoc, em `/swagger-ui.html`.
- **Índices** — declarados nas entidades para os acessos mais frequentes: `users.username`,
  `users.email`, `posts.user_id`, `posts.created_at`, `follows.follower_id`,
  `follows.following_id`, `likes.post_id`, `likes.user_id`.

## Autenticação (planejado)

A autenticação **não está implementada**. O desenho pretendido, para uma próxima etapa:

| Endpoint planejado | Finalidade |
|---|---|
| `POST /api/auth/register` | Criar conta e devolver o par de tokens |
| `POST /api/auth/login` | Autenticar e devolver `accessToken` e `refreshToken` |
| `POST /api/auth/refresh` | Trocar um refresh token válido por um novo access token |

Decisões já tomadas sobre esse desenho:

- JWT assinado em HS256, enviado no header `Authorization: Bearer <token>`
- Access token de vida curta e refresh token de vida longa, com rotação
- `SecurityFilterChain` do Spring Security validando o token e populando o contexto
- O `authorId` dos posts e o `followerId` das operações de seguir passam a vir do token,
  não do corpo nem da URL — hoje eles vêm do cliente, que é justamente o que a
  autenticação precisa corrigir
- CORS configurável por ambiente

A senha já é tratada corretamente hoje: `BCryptPasswordEncoder` em `UserService`, nunca
armazenada em texto. O que falta é a emissão e a verificação do token.

## Stack

| Peça | Versão |
| --- | --- |
| Java | 21 |
| Spring Boot | 3.2.5 |
| Persistência | Spring Data JPA / Hibernate |
| Banco | MySQL 8 |
| Validação | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Hash de senha | BCrypt (`spring-security-crypto`) |
| Documentação | springdoc-openapi 2.5.0 |
| Build | Maven |
| Container | Docker multi-stage + Docker Compose |

## Pré-requisitos

- JDK 21
- Maven 3.9+
- MySQL 8 — ou Docker, que sobe o banco junto

## Instalação e execução

### Com Docker (recomendado)

Sobe a aplicação e o MySQL juntos, sem instalar nada além do Docker:

```bash
git clone https://github.com/Kaymevidal/Rede-social-minimalist.git
cd Rede-social-minimalist
cp .env.example .env
docker compose up --build
```

A API fica em <http://localhost:8080> e a documentação em
<http://localhost:8080/swagger-ui.html>.

### Local

Requer um MySQL 8 em execução. O schema é criado automaticamente
(`createDatabaseIfNotExist=true` e `ddl-auto=update`).

```bash
git clone https://github.com/Kaymevidal/Rede-social-minimalist.git
cd Rede-social-minimalist
export DB_HOST=localhost DB_PORT=3306 DB_NAME=redesocial DB_USER=root DB_PASS=root
mvn spring-boot:run
```

### Variáveis de ambiente

Todas têm valor padrão, definido em `src/main/resources/application.properties`:

| Variável | Padrão |
|---|---|
| `DB_HOST` | `localhost` |
| `DB_PORT` | `3306` |
| `DB_NAME` | `redesocial` |
| `DB_USER` | `root` |
| `DB_PASS` | `root` |
| `SERVER_PORT` | `8080` |

## API

Todos os endpoints de listagem aceitam `?page=` e `?size=` e devolvem `PageResponse`.

### Usuários — `/api/users`

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/users` | Cria um usuário |
| `GET` | `/api/users` | Lista usuários, paginado |
| `GET` | `/api/users/{id}` | Busca por id |
| `PUT` | `/api/users/{id}` | Atualiza username, bio e avatar |
| `DELETE` | `/api/users/{id}` | Remove o usuário |
| `POST` | `/api/users/{followerId}/follow/{followingId}` | Seguir |
| `DELETE` | `/api/users/{followerId}/unfollow/{followingId}` | Deixar de seguir |
| `GET` | `/api/users/{id}/followers` | Seguidores, paginado |
| `GET` | `/api/users/{id}/following` | Quem o usuário segue, paginado |

### Posts — `/api/posts`

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/api/posts` | Cria um post |
| `GET` | `/api/posts` | Lista todos, paginado |
| `GET` | `/api/posts/{id}` | Busca por id |
| `GET` | `/api/posts/user/{userId}` | Posts de um autor, paginado |
| `PUT` | `/api/posts/{id}` | Edita conteúdo e imagem |
| `DELETE` | `/api/posts/{id}` | Remove o post |
| `POST` | `/api/posts/{id}/like` | Curtir |
| `DELETE` | `/api/posts/{id}/like` | Descurtir |

### Feed — `/api/feed`

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/feed/{userId}` | Posts dos usuários seguidos, paginado |

## Exemplos

### Criar usuário

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "kayo.vidal",
    "email": "kayo@exemplo.com",
    "password": "senha-forte",
    "bio": "Desenvolvedor backend"
  }'
```

Resposta:

```json
{
  "id": 1,
  "username": "kayo.vidal",
  "email": "kayo@exemplo.com",
  "bio": "Desenvolvedor backend",
  "avatarUrl": null,
  "followersCount": 0,
  "followingCount": 0,
  "postsCount": 0,
  "createdAt": "2026-01-15T10:30:00"
}
```

### Criar post

```bash
curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -d '{ "content": "Primeiro post na API.", "authorId": 1 }'
```

### Seguir um usuário e buscar o feed

```bash
curl -X POST http://localhost:8080/api/users/1/follow/2
curl "http://localhost:8080/api/feed/1?page=0&size=20"
```

Resposta do feed:

```json
{
  "content": [
    {
      "id": 7,
      "content": "Post de quem eu sigo",
      "imageUrl": null,
      "authorId": 2,
      "authorUsername": "outro.usuario",
      "authorAvatarUrl": null,
      "likesCount": 3,
      "likedByViewer": false,
      "createdAt": "2026-01-15T11:00:00",
      "updatedAt": "2026-01-15T11:00:00"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

## Estrutura do projeto

```
src/main/java/com/redesocial/
├── config/          AppConfig (BCrypt), OpenApiConfig
├── controller/      UserController, PostController, FeedController
├── dto/
│   ├── request/     payloads de entrada, com Bean Validation
│   └── response/    payloads de saída e o envelope PageResponse
├── entity/          User, Post, Like, Follow
├── exception/       BusinessException, ResourceNotFoundException, GlobalExceptionHandler
├── repository/      interfaces Spring Data
└── service/         UserService, PostService, FeedService
```

## Modelo de dados

| Tabela | Observações |
|---|---|
| `users` | `username` e `email` únicos; senha em hash BCrypt |
| `posts` | conteúdo até 280 caracteres; `likes_count` denormalizado |
| `likes` | relação usuário–post |
| `follows` | relação usuário–usuário, com índice nos dois lados |

As tabelas são criadas pelo Hibernate (`ddl-auto=update`). Não há migrations versionadas —
veja as limitações abaixo.

## Testes

**O projeto ainda não tem testes automatizados.** O `spring-boot-starter-test` está
declarado no `pom.xml`, mas nenhuma classe de teste foi escrita.

É a próxima dívida a pagar, e a ordem prevista é: testes de serviço para a regra de
curtida (que não pode duplicar nem deixar o contador inconsistente), para o feed e para as
validações de cadastro; depois testes de integração dos controllers com `@SpringBootTest`
e Testcontainers.

## Limitações conhecidas

Listadas aqui de propósito, para que ninguém descubra depois de clonar:

1. **Sem autenticação.** Todos os endpoints estão abertos. Qualquer cliente pode criar um
   post em nome de qualquer `authorId` e fazer qualquer usuário seguir qualquer outro.
2. **Sem testes automatizados.**
3. **Sem migrations.** O schema é gerado por `ddl-auto=update`, que serve para
   desenvolvimento e não para produção — ele não remove colunas, não versiona mudanças e
   não permite rollback. Flyway ou Liquibase antes de qualquer uso real.
4. **Credenciais padrão.** `root`/`root` no `.env.example` e no Compose; servem para subir
   rápido em máquina local, não para ambiente exposto.
5. **Sem rate limiting e sem CORS configurado.**
6. **Nenhuma medição de performance foi feita.** Os índices foram declarados por análise
   dos padrões de acesso, não a partir de profiling.

## Roadmap

1. Autenticação JWT conforme o desenho acima, movendo `authorId` e `followerId` para o token
2. Testes de serviço e de integração
3. Migrations com Flyway
4. Comentários em posts
5. Rate limiting por IP e por usuário

## Licença

Ainda não definida. Até que uma licença seja adicionada, o código permanece com
todos os direitos reservados — está público para avaliação técnica, não para reuso.

---

Desenvolvido por [Kayo Vidal](https://github.com/Kaymevidal).
