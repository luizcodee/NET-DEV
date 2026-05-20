# Proxnet (NET-DEV)

Projeto backend Spring Boot para detecção de proximidade e feed social.

## Visão geral
Projeto backend Spring Boot para detecção de proximidade (logs) e feed social (posts), com autenticação via email/senha (MySQL) e armazenamento de imagens no Firebase Storage.

## Estrutura do projeto (resumo)
- `config` — Beans e configurações (Firebase, JPA, Mongo, Segurança)
- `controller` — Endpoints REST (Users, Posts, Proximity, RTC)
- `domain` — Entidades persistidas (JPA para users/posts/rtc_logs, Mongo para proximity_logs)
- `dto` — Objetos para entrada/saída da API
- `exception` — Tratamento centralizado de erros
- `repository` — Repositórios JPA e Mongo
- `service` — Serviços auxiliares (ex: verificação de token Firebase)

## Campos da entidade `User`
- `id`: identificador numérico gerado pelo banco (`@Id`, `@GeneratedValue`).
- `name`: nome do usuário (String). `@Column(nullable = false)` = obrigatório.
- `email`: email do usuário (String). `@Column(unique = true, nullable = false)` = único e obrigatório.
- `passwordHash`: senha hasheada com BCrypt (String). `@Column(nullable = false)` = obrigatório.
- `bio`: biografia/descrição do usuário (String). `@Column(length = 1000)` = até 1000 caracteres.
- `stack`: stack/tecnologias do usuário (String) — ex: "Java, Spring, React".
- `position`: cargo/posição do usuário (String) — ex: "Desenvolvedor", "Estagiário".
- `uuidBluetooth`: UUID do dispositivo Bluetooth do usuário (String). Mapeado para a coluna `uuid_bluetooth`.
- `profileImageUrl`: URL da imagem de perfil armazenada no Firebase Storage (String).

## Endpoints principais (resumo)
- `POST /api/users/register` — registra um novo usuário (email, senha, nome, etc).
- `POST /api/users/login` — faz login e retorna dados do usuário.
- `GET /api/users/{id}` — obtém usuário por ID.
- `PUT /api/users/{id}` — atualiza perfil (bio, stack, position, uuidBluetooth).
- `POST /api/users/{id}/upload-profile-image` — faz upload de foto de perfil para Firebase Storage.
- `POST /api/posts` — cria um post (userId, description, imageUrl).
- `GET /api/posts` — lista posts (paginação, ordenação por `createdAt` por padrão).
- `POST /api/proximity/detect` — registra um `ProximityLog` (originUserId, detectedUserId, rssi, timestamp opcional).

## Como rodar localmente
1. Copie `src/main/resources/application.yml.example` para `src/main/resources/application.yml` e preencha conexões (MySQL e Mongo).
2. Configure credenciais Firebase Storage em `src/main/resources/serviceAccountKey.json` (apenas para upload de imagens).
3. Build:

```bash
mvn -U clean package -DskipTests
```

4. Run em dev:

```bash
mvn spring-boot:run
```

5. Inserir usuários de teste:

```bash
mysql -u root -p proxnet < insert_users.sql
```

## Observações sobre segurança e segredos
- Nunca commite `application.yml` com credenciais nem o JSON do Firebase.
- Use variáveis de ambiente no CI para injetar segredos.

## OpenAPI / Swagger
Após adicionar a dependência `springdoc-openapi-starter-webmvc-ui`, a aplicação expõe automaticamente a especificação OpenAPI em `/v3/api-docs` e a interface Swagger UI em `/swagger-ui/index.html`.

Exemplo local (assumindo `http://localhost:8080`):
- Especificação JSON: `http://localhost:8080/v3/api-docs`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## Documentação adicional
- `SISTEMA_LOGIN.md` — Documentação completa do sistema de login com email/senha
- `insert_users.sql` — Script para inserir usuários de teste no banco
- `TESTE_SEM_AUTH.md` — Testes sem autenticação Firebase (deprecated)
- `curl_examples.md` — Exemplos de requisições curl
- `postman_collection.json` — Coleção Postman para testes

## Usuários de teste
- luiz.henrique@proxnet.com / senha123 (ID: 2)
- joice.barbosa@proxnet.com / senha123 (ID: 3)
- adriel.pereira@proxnet.com / senha123 (ID: 4)



----

