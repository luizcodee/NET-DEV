# 🧪 Documentação de Testes - Proxnet API

## 📋 Índice

- [Visão Geral](#visão-geral)
- [Estrutura de Testes](#estrutura-de-testes)
- [Testes Unitários](#testes-unitários)
- [Testes de Integração](#testes-de-integração)
- [Como Executar](#como-executar)
- [Cobertura de Testes](#cobertura-de-testes)

---

## 🎯 Visão Geral

A suíte de testes do Proxnet utiliza:

- **JUnit 5** - Framework de testes
- **Mockito** - Mock de dependências (testes unitários)
- **Spring Boot Test** - Testes de integração
- **MockMvc** - Testes de API REST
- **H2 Database** - Banco em memória para testes

---

## 📁 Estrutura de Testes

```
src/test/java/com/example/proxnet/
├── controller/
│   ├── UserControllerTest.java              (Unitário)
│   ├── UserControllerIntegrationTest.java   (Integração)
│   ├── PostControllerTest.java              (Unitário)
│   ├── PostControllerIntegrationTest.java   (Integração)
│   └── ProximityControllerTest.java         (Unitário)
├── service/
│   └── PasswordServiceTest.java             (Unitário)
└── resources/
    └── application-test.yml                 (Configuração)
```

---

## 🔬 Testes Unitários

### PasswordServiceTest

**Objetivo:** Testar funcionalidade de hash e verificação de senhas com BCrypt.

**Testes:**
- ✅ Hash de senha corretamente
- ✅ Gera hashes diferentes para mesma senha
- ✅ Verifica senha correta
- ✅ Rejeita senha incorreta
- ✅ Rejeita senha vazia
- ✅ Hash de senhas longas
- ✅ Hash de senhas com caracteres especiais

**Comando:**
```bash
mvn test -Dtest=PasswordServiceTest
```

---

### UserControllerTest

**Objetivo:** Testar lógica de negócio do UserController isoladamente.

**Testes:**
- ✅ Registrar novo usuário
- ✅ Conflito ao registrar email duplicado
- ✅ Login com sucesso
- ✅ Unauthorized para email não encontrado
- ✅ Unauthorized para senha incorreta
- ✅ Buscar usuário por ID
- ✅ Not found para usuário inexistente
- ✅ Atualizar perfil
- ✅ Upload de imagem de perfil
- ✅ Deletar imagem antiga ao fazer novo upload
- ✅ Not found ao fazer upload para usuário inexistente

**Comando:**
```bash
mvn test -Dtest=UserControllerTest
```

---

### PostControllerTest

**Objetivo:** Testar lógica de negócio do PostController isoladamente.

**Testes:**
- ✅ Criar post apenas com texto
- ✅ Criar post com imagem
- ✅ Erro ao falhar upload de imagem
- ✅ Listar posts com paginação
- ✅ Ordenar posts por createdAt desc
- ✅ Retornar página vazia quando não há posts
- ✅ Criar post com descrição vazia
- ✅ Criar post com descrição longa

**Comando:**
```bash
mvn test -Dtest=PostControllerTest
```

---

### ProximityControllerTest

**Objetivo:** Testar lógica de negócio do ProximityController isoladamente.

**Testes:**
- ✅ Registrar detecção de proximidade
- ✅ Usar timestamp fornecido
- ✅ Usar Instant.now() quando timestamp não fornecido
- ✅ Salvar log em MongoDB e MySQL simultaneamente
- ✅ Listar todos os logs
- ✅ Retornar lista vazia quando não há logs
- ✅ Aceitar RSSI negativo
- ✅ Aceitar diferentes pares de usuários

**Comando:**
```bash
mvn test -Dtest=ProximityControllerTest
```

---

## 🔗 Testes de Integração

### UserControllerIntegrationTest

**Objetivo:** Testar fluxo completo da API de usuários com contexto Spring.

**Testes:**
- ✅ Registrar novo usuário via API
- ✅ Conflito ao registrar email duplicado via API
- ✅ Login com sucesso via API
- ✅ Unauthorized para credenciais inválidas
- ✅ Buscar usuário por ID via API
- ✅ Not found para usuário inexistente
- ✅ Atualizar perfil via API
- ✅ Validar email inválido no registro
- ✅ Validar senha curta no registro
- ✅ Validar campos obrigatórios no registro

**Comando:**
```bash
mvn test -Dtest=UserControllerIntegrationTest
```

---

### PostControllerIntegrationTest

**Objetivo:** Testar fluxo completo da API de posts com contexto Spring.

**Testes:**
- ✅ Criar post apenas com texto via API
- ✅ Listar posts com paginação via API
- ✅ Retornar posts ordenados por data de criação
- ✅ Retornar página vazia quando não há posts
- ✅ Criar post com descrição vazia
- ✅ Validar userId obrigatório
- ✅ Aceitar diferentes tamanhos de página
- ✅ Navegar entre páginas

**Comando:**
```bash
mvn test -Dtest=PostControllerIntegrationTest
```

---

## 🚀 Como Executar

### Executar Todos os Testes

```bash
mvn test
```

### Executar Apenas Testes Unitários

```bash
mvn test -Dtest=*Test
```

### Executar Apenas Testes de Integração

```bash
mvn test -Dtest=*IntegrationTest
```

### Executar Teste Específico

```bash
mvn test -Dtest=UserControllerTest
```

### Executar Método Específico

```bash
mvn test -Dtest=UserControllerTest#shouldRegisterNewUserSuccessfully
```

### Executar com Relatório de Cobertura

```bash
mvn clean test jacoco:report
```

O relatório será gerado em: `target/site/jacoco/index.html`

---

## 📊 Cobertura de Testes

### Componentes Testados

| Componente | Testes Unitários | Testes Integração | Cobertura |
|------------|------------------|-------------------|-----------|
| **UserController** | ✅ 11 testes | ✅ 10 testes | ~95% |
| **PostController** | ✅ 8 testes | ✅ 8 testes | ~90% |
| **ProximityController** | ✅ 8 testes | - | ~85% |
| **PasswordService** | ✅ 7 testes | - | 100% |

### Total de Testes

- **Testes Unitários:** 34
- **Testes de Integração:** 18
- **Total:** 52 testes

---

## 🔧 Configuração de Testes

### application-test.yml

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    
  jpa:
    hibernate:
      ddl-auto: create-drop
      
  data:
    mongodb:
      uri: mongodb://localhost:27017/proxnet_test
```

### Banco H2 em Memória

- Criado automaticamente para cada teste
- Destruído após execução
- Não afeta banco de produção

---

## 🎯 Boas Práticas Implementadas

### Testes Unitários

- ✅ Isolamento com Mockito
- ✅ Nomenclatura clara (Given-When-Then)
- ✅ Um assert por conceito
- ✅ Testes independentes
- ✅ Cobertura de casos de erro

### Testes de Integração

- ✅ Contexto Spring completo
- ✅ Banco em memória (H2)
- ✅ Transações rollback automático
- ✅ Testes de API REST completos
- ✅ Validação de JSON responses

---

## 📝 Exemplos de Uso

### Teste Unitário Simples

```java
@Test
@DisplayName("Deve hashear senha corretamente")
void shouldHashPasswordCorrectly() {
    // Given
    String plainPassword = "senha123";

    // When
    String hashedPassword = passwordService.hashPassword(plainPassword);

    // Then
    assertNotNull(hashedPassword);
    assertNotEquals(plainPassword, hashedPassword);
    assertTrue(hashedPassword.startsWith("$2a$"));
}
```

### Teste de Integração com MockMvc

```java
@Test
@DisplayName("Deve registrar novo usuário via API")
void shouldRegisterNewUserViaAPI() throws Exception {
    // Given
    CreateUserRequest request = new CreateUserRequest();
    request.setName("Test User");
    request.setEmail("test@example.com");
    request.setPassword("senha123");

    // When & Then
    mockMvc.perform(post("/api/users/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.userId").exists())
            .andExpect(jsonPath("$.email").value("test@example.com"));
}
```

---

## 🐛 Troubleshooting

### MongoDB não está rodando

**Problema:** Testes de integração falham por não conectar no MongoDB.

**Solução:**
```bash
# Iniciar MongoDB local
mongod

# Ou usar Docker
docker run -d -p 27017:27017 mongo:latest
```

### H2 Database não encontrado

**Problema:** Erro ao criar banco H2.

**Solução:** Verifique se a dependência H2 está no `pom.xml`:
```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

### Testes lentos

**Problema:** Testes demorando muito.

**Solução:**
- Execute apenas testes unitários: `mvn test -Dtest=*Test`
- Use perfil de teste: `-Dspring.profiles.active=test`
- Desabilite logs: `logging.level.root=ERROR`

---

## 📚 Referências

- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [Spring Boot Testing](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing)
- [MockMvc Documentation](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/test/web/servlet/MockMvc.html)

---

## ✅ Checklist de Testes

Antes de fazer commit:

- [ ] Todos os testes passando
- [ ] Cobertura > 80%
- [ ] Sem testes ignorados (@Disabled)
- [ ] Sem System.out.println() nos testes
- [ ] Nomenclatura clara e descritiva
- [ ] Documentação atualizada

---

**Desenvolvido com ❤️ pela equipe Proxnet**
