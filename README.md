# API de Usuarios - Comparativos de Carros

API REST em **Java + Spring Boot** para o sistema de comparativos de carros.

Este modulo cuida do **gerenciamento de usuarios** (cadastro, login, edicao
de perfil, troca de senha, etc.) com **autenticacao JWT**. O CRUD dos
modelos de carros sera implementado em outro modulo no futuro.

A API foi pensada para ser consumida por um **frontend em JavaScript**
(qualquer framework: React, Vue, Svelte, ou Vanilla). CORS ja vem
configurado e ha um arquivo `exemplo-frontend.js` com todas as funcoes
prontas para copiar.

## Tecnologias

- Java 17 + Spring Boot 3.3.4
- Spring Security + JWT (jjwt 0.12.6)
- Spring Data JPA + Hibernate
- PostgreSQL via **Supabase**
- BCrypt para hash de senha
- Lombok + Maven

## Estrutura

```
projeto-usuarios/
├── pom.xml
├── .env.example
├── .gitignore
├── exemplo-frontend.js                 # Funcoes JS prontas para o frontend
├── README.md
└── src/main/
    ├── java/com/projeto/usuarios/
    │   ├── UsuariosApplication.java
    │   ├── config/         (ApplicationConfig, SecurityConfig)
    │   ├── controller/     (AuthController, UsuarioController)
    │   ├── dto/            (Login/Register/UpdateUsuario/ChangePassword + AuthResponse + UsuarioResponse)
    │   ├── entity/         (Usuario, Role)
    │   ├── exception/      (BusinessException, ResourceNotFoundException, GlobalExceptionHandler)
    │   ├── repository/     (UsuarioRepository)
    │   ├── security/       (JwtService, JwtAuthenticationFilter)
    │   └── service/        (AuthService, UsuarioService, UsuarioMapper)
    └── resources/
        └── application.properties
```

---

## Configurando o Supabase

### 1. Crie um projeto

1. https://supabase.com -> **New Project**
2. Defina senha forte e anote
3. Escolha regiao proxima (`sa-east-1` para Brasil)

### 2. Pegue a connection string

**Project Settings -> Database -> Connection string -> JDBC**

Use a aba **Transaction pooler** (porta 6543). Voce vai receber:
- URL: `jdbc:postgresql://aws-0-sa-east-1.pooler.supabase.com:6543/postgres`
- User: `postgres.SEU_PROJECT_REF`

### 3. Configure variaveis de ambiente

```bash
cp .env.example .env
# edite .env com seus valores
export $(cat .env | xargs)
```

### 4. Suba a aplicacao

```bash
mvn spring-boot:run
```

Na primeira execucao, o **Hibernate cria automaticamente as tabelas**
`usuarios` e `usuario_roles` no Supabase (graças ao `ddl-auto=update`).
Confira em **Table Editor** no painel.

---

## Endpoints

A URL base e `http://localhost:8080`.

### Publicos (sem token)

#### `POST /api/auth/register`
Cadastra novo usuario. Frontend envia:
```json
{
  "username": "joaosilva",
  "nome": "Joao Silva",
  "email": "joao@email.com",
  "password": "senha123",
  "telefone": "(11) 98765-4321"
}
```
Resposta `201 Created`:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "expiresIn": 86400000,
  "usuario": {
    "id": 1,
    "username": "joaosilva",
    "nome": "Joao Silva",
    "email": "joao@email.com",
    "telefone": "(11) 98765-4321",
    "roles": ["ROLE_USER"],
    "createdAt": "2025-05-16T14:30:00",
    "updatedAt": "2025-05-16T14:30:00"
  }
}
```

#### `POST /api/auth/login`
Aceita `username` **ou** `email` no campo `username`:
```json
{
  "username": "joaosilva",
  "password": "senha123"
}
```
Resposta `200 OK` (mesmo formato do register).

### Protegidos (header `Authorization: Bearer <token>`)

| Metodo | URL                          | Descricao                                  |
|--------|------------------------------|--------------------------------------------|
| GET    | /api/usuarios/me             | Dados do usuario logado (a partir do token)|
| GET    | /api/usuarios                | Lista todos                                |
| GET    | /api/usuarios/{id}           | Busca por id                               |
| PUT    | /api/usuarios/{id}           | Atualiza nome, email, telefone             |
| PATCH  | /api/usuarios/{id}/senha     | Troca a senha (precisa da senha atual)     |
| DELETE | /api/usuarios/{id}           | Remove o usuario                           |

**Atualizar perfil:**
```json
PUT /api/usuarios/1
{
  "nome": "Joao Silva Pereira",
  "email": "joao.novo@email.com",
  "telefone": "(11) 99999-9999"
}
```

**Trocar senha:**
```json
PATCH /api/usuarios/1/senha
{
  "senhaAtual": "senha123",
  "novaSenha": "novaSenhaForte456"
}
```

### Formato de erro

Toda excecao volta em formato consistente para o frontend tratar:
```json
{
  "timestamp": "2025-05-16T14:35:22",
  "status": 400,
  "error": "Bad Request",
  "message": "Email ja esta em uso"
}
```

Erros de validacao trazem detalhes por campo:
```json
{
  "timestamp": "2025-05-16T14:35:22",
  "status": 400,
  "error": "Erro de validacao",
  "message": "Verifique os campos enviados",
  "campos": {
    "email": "Email invalido",
    "password": "Password deve ter entre 6 e 100 caracteres"
  }
}
```

---

## Integracao com frontend JavaScript

O arquivo `exemplo-frontend.js` traz funcoes prontas:

```javascript
// Cadastro
await cadastrar({
    username: "joao",
    nome: "Joao Silva",
    email: "joao@email.com",
    password: "senha123",
    telefone: "(11) 98765-4321"
});

// Login (aceita username ou email)
await login("joao", "senha123");

// Pegar dados do usuario logado (para popular perfil)
const perfil = await meuPerfil();

// Atualizar
await atualizarUsuario(perfil.id, {
    nome: "Joao Silva Pereira",
    email: "joao.novo@email.com",
    telefone: "(11) 99999-9999"
});

// Trocar senha
await alterarSenha(perfil.id, "senha123", "novaSenhaForte456");

// Logout
logout();
```

O token e salvo em `localStorage` e injetado automaticamente como header
`Authorization: Bearer ...` em todas as chamadas subsequentes.

### CORS

A API ja aceita origens locais comuns:
- `http://localhost:5173` (Vite)
- `http://localhost:3000` (CRA/Next dev)
- `http://127.0.0.1:5500` (Live Server)

Em producao, configure no `.env`:
```
CORS_ALLOWED_ORIGINS=https://meu-site.com,https://www.meu-site.com
```

---

## Como funciona o fluxo

### Cadastro/Login
1. Frontend JS envia POST para `/api/auth/register` ou `/login`
2. API valida (formato, unicidade, etc.)
3. Senha e hasheada com **BCrypt** e salva no Supabase
4. **JWT** e gerado e devolvido com os dados do usuario
5. Frontend salva o token e usa em chamadas seguintes

### Requisicoes autenticadas
1. Frontend envia header `Authorization: Bearer <token>`
2. `JwtAuthenticationFilter` extrai e valida o token
3. Se valido, popula o `SecurityContext` com o usuario
4. Controller executa normalmente

### Persistencia
- Entidades Java -> Hibernate gera SQL -> tabelas no Supabase
- Na primeira execucao, `ddl-auto=update` cria tudo
- Nas seguintes, so adiciona colunas/tabelas novas (sem apagar dados)

---

## Seguranca

- Senhas com **BCrypt** (nunca em texto puro)
- JWT assinado com **HMAC-SHA256**
- Sessao **stateless** (escala melhor)
- Senha **nunca** aparece em respostas JSON (`@JsonIgnore`)
- CORS restrito as origens listadas
- Validacao de entrada com Bean Validation
- Tratamento global de excecoes (nada de stack trace para o cliente)

## Proximos passos (modulo de carros)

Quando for implementar o CRUD de modelos de carros para o comparativo,
voce pode adicionar nesta mesma API:
- entidade `ModeloCarro` (marca, modelo, ano, motor, consumo, preco, etc.)
- `CarroController` com endpoints publicos (`GET` sem token) e admin (`POST/PUT/DELETE` so para `ROLE_ADMIN`)
- entidade `Comparativo` para usuarios salvarem suas comparacoes

A estrutura de seguranca atual ja esta pronta para isso — basta adicionar
`.requestMatchers(...).hasRole("ADMIN")` no `SecurityConfig` para as
rotas administrativas.

## Troubleshooting

**`password authentication failed`**
Usuario deve ter o formato `postgres.<project_ref>` (com ponto).

**CORS error no browser**
Acrescente a origem no `CORS_ALLOWED_ORIGINS` do `.env` e reinicie.

**`relation "usuarios" does not exist`**
Cheque se `spring.jpa.hibernate.ddl-auto=update` esta no properties.

**Token expira muito cedo**
Ajuste `jwt.expiration` no properties (valor em milissegundos).
Default = 86400000 = 24h.
