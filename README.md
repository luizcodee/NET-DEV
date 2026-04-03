# Proxnet (NET-DEV)

Projeto backend Spring Boot para detecção de proximidade e feed social.

## Visão geral
Projeto backend Spring Boot para detecção de proximidade (logs) e feed social (posts), com autenticação via Firebase.

## Estrutura do projeto (resumo)
- `config` — Beans e configurações (Firebase, JPA, Mongo, Segurança)
- `controller` — Endpoints REST (Users, Posts, Proximity)
- `domain` — Entidades persistidas (JPA para users/posts, Mongo para logs)
- `dto` — Objetos para entrada/saída da API
- `exception` — Tratamento centralizado de erros
- `repository` — Repositórios JPA e Mongo
- `service` — Serviços auxiliares (ex: verificação de token Firebase)

## Campos da entidade `User`
- `id`: identificador numérico gerado pelo banco (`@Id`, `@GeneratedValue`).
- `name`: nome do usuário (String). `@Column(nullable = false)` = obrigatório.
- `bio`: biografia/descrição do usuário (String). `@Column(length = 1000)` = até 1000 caracteres.
- `stack`: stack/tecnologias do usuário (String) — ex: "Java, Spring, React".
- `position`: cargo/posição do usuário (String) — ex: "Desenvolvedor", "Estagiário".
- `uuidBluetooth`: UUID do dispositivo Bluetooth do usuário (String). Mapeado para a coluna `uuid_bluetooth`.
- `firebaseUid`: UID do usuário no Firebase (String). Mapeado para `firebase_uid` e é `unique` — vem do authentication principal (não do request).

> Observação: no fluxo de criação de usuário (`POST /api/users`) o campo `firebaseUid` **não** vem do `CreateUserRequest` — ele é obtido a partir do principal de autenticação (token Firebase) e armazenado no banco para ligar o usuário ao provedor de autenticação.

## Endpoints principais (resumo)
- `POST /api/users` — cria um usuário (ou retorna o já existente vinculado ao `firebaseUid`).
- `GET /api/users/me` — obtém usuário vinculado ao token atual.
- `PUT /api/users/{id}` — atualiza perfil (bio, stack, position, uuidBluetooth).
- `POST /api/posts` — cria um post (userId, description, imageUrl).
- `GET /api/posts` — lista posts (paginação, ordenação por `createdAt` por padrão).
- `POST /api/proximity/detect` — registra um `ProximityLog` (originUserId, detectedUserId, rssi, timestamp opcional).

## Como rodar localmente
1. Copie `src/main/resources/application.yml.example` para `src/main/resources/application.yml` e preencha conexões (MySQL e Mongo).
2. Configure credenciais Firebase em `src/main/resources/serviceAccountKey.json` ou via `GOOGLE_APPLICATION_CREDENTIALS`.
3. Build:

```bash
mvn -U clean package -DskipTests
```

4. Run em dev:

```bash
mvn spring-boot:run
```

ou:

```bash
java -jar target/proxnet-0.0.1-SNAPSHOT.jar
```

## Observações sobre segurança e segredos
- Nunca commite `application.yml` com credenciais nem o JSON do Firebase.
- Use variáveis de ambiente no CI para injetar segredos.

## OpenAPI / Swagger
Após adicionar a dependência `springdoc-openapi-starter-webmvc-ui`, a aplicação expõe automaticamente a especificação OpenAPI em `/v3/api-docs` e a interface Swagger UI em `/swagger-ui/index.html`.

Exemplo local (assumindo `http://localhost:8080`):
- Especificação JSON: `http://localhost:8080/v3/api-docs`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## Exemplos `curl` e coleção Postman
Criei exemplos básicos `curl` e uma coleção Postman na raiz do repositório: `curl_examples.md` e `postman_collection.json`.

## Comentários no código
Adicionei comentários Javadoc/inline nos arquivos principais (`config`, `controller`, `domain`, `dto`, `exception`, `repository`, `service`) para explicar responsabilidades das classes, comportamento esperado e observações importantes (ex.: origem do `firebaseUid`, uso de timestamps, validações).

## Próximos passos sugeridos
- Gerar documentação OpenAPI/Swagger mais específica (descrições, exemplos de schemas).
- Adicionar autenticação de teste (token de desenvolvimento) para experimentação no Swagger UI.
- Criar testes de integração para fluxos críticos (criar usuário, criar post, registrar log).

----

Se desejar, faço um commit com estas mudanças ou ajusto o `README` para incluir mais exemplos a pedido.