# 📚 Índice de Documentação - Proxnet

## 📚 Documentação Principal

### [README.md](README.md) ⭐
**Documentação completa da API para desenvolvedores mobile**
- Visão geral do projeto
- Arquitetura do sistema
- Configuração do ambiente
- Todos os endpoints da API com exemplos
- Modelos de dados
- Exemplos de integração (React Native, Flutter, Android)
- Troubleshooting

**👉 Comece por aqui se você é desenvolvedor mobile!**

---

## 🧪 Testes

### [TESTES.md](TESTES.md)
**Documentação completa da suíte de testes**
- 52 testes implementados (34 unitários + 18 integração)
- Testes unitários com JUnit 5 + Mockito
- Testes de integração com @SpringBootTest
- Como executar os testes
- Cobertura de testes
- Exemplos de uso

### [src/test/README.md](src/test/README.md)
**Guia rápido de testes**
- Resumo dos testes
- Comandos para executar
- Status dos testes

---

## 🔐 Autenticação e Login

### [SISTEMA_LOGIN.md](SISTEMA_LOGIN.md)
**Detalhes do sistema de autenticação**
- Como funciona o login com email/senha
- Estrutura do banco de dados
- Endpoints de autenticação
- Fluxo mobile completo
- Diferenças do Firebase Authentication

---

## 🔄 Migração

### [MIGRACAO.md](MIGRACAO.md)
**Guia de migração Firebase Auth → Email/Senha**
- O que foi removido
- O que foi adicionado
- Como usar no mobile
- Como usar no ESP32
- Comparação antes/depois

---

## 🗄️ Banco de Dados

### [create_database.sql](create_database.sql)
**Script completo para criar banco de dados do zero**
- Criação do banco `proxnet`
- Criação de todas as tabelas (users, posts, rtc_logs)
- Inserção de usuários de teste
- Configuração inicial

### [insert_users.sql](insert_users.sql)
**Script para inserir apenas usuários de teste**
- 3 usuários pré-configurados
- Senhas hasheadas com BCrypt
- IDs fixos (2, 3, 4)

---

## 🧪 Testes e Exemplos

### [curl_examples.md](curl_examples.md)
**Exemplos de requisições cURL**
- Todos os endpoints com exemplos práticos
- Fluxo completo de teste
- Dicas de uso do cURL

### [postman_collection.json](postman_collection.json)
**Coleção Postman para importar**
- Todos os endpoints configurados
- Variáveis de ambiente
- Exemplos de requisições

---

## 📊 Monitoramento

### [GRAFANA_MYSQL_MONGODB.md](GRAFANA_MYSQL_MONGODB.md)
**Configuração de dashboards Grafana**
- Monitoramento de logs
- Visualização de dados
- Métricas do sistema

---

## ✅ Apresentação

### [CHECKLIST_APRESENTACAO.md](CHECKLIST_APRESENTACAO.md)
**Checklist para apresentação do projeto**
- Itens a demonstrar
- Funcionalidades principais
- Roteiro de apresentação

---

## 🗑️ Arquivos Obsoletos

Os seguintes arquivos foram removidos ou não são mais necessários:

- ❌ `TESTE_SEM_AUTH.md` - Removido (informações no README.md)
- ❌ `FIREBASE_AUTH_REMOVIDO.md` - Removido (informações no MIGRACAO.md)
- ❌ `FirebaseAuthenticationFilter.java` - Deletado (não usa mais Firebase Auth)
- ❌ `FirebaseAuthService.java` - Deletado (não usa mais Firebase Auth)

---

## 🎯 Guia Rápido por Perfil

### 👨‍💻 Desenvolvedor Mobile (React Native / Flutter / Android / iOS)

1. **Leia primeiro:** [README.md](README.md)
2. **Autenticação:** [SISTEMA_LOGIN.md](SISTEMA_LOGIN.md)
3. **Testes:** [curl_examples.md](curl_examples.md) ou [postman_collection.json](postman_collection.json)

### 🔧 Desenvolvedor Backend

1. **Setup:** [README.md](README.md) → Seção "Configuração do Ambiente"
2. **Banco:** [create_database.sql](create_database.sql)
3. **Migração:** [MIGRACAO.md](MIGRACAO.md)
4. **Testes:** [TESTES.md](TESTES.md)

### 🧪 Desenvolvedor de Testes / QA

1. **Documentação:** [TESTES.md](TESTES.md)
2. **Executar testes:** `mvn test`
3. **Testes unitários:** `mvn test -Dtest=*Test`
4. **Testes integração:** `mvn test -Dtest=*IntegrationTest`
5. **Cobertura:** `mvn clean test jacoco:report`

### 🤖 Desenvolvedor ESP32/IoT

1. **API de Proximidade:** [README.md](README.md) → Seção "Proximidade (BLE)"
2. **Exemplos:** [curl_examples.md](curl_examples.md) → Seção "Proximidade"
3. **Código ESP32:** `NET-DEV/` (pasta separada)

### 📊 DevOps / Monitoramento

1. **Grafana:** [GRAFANA_MYSQL_MONGODB.md](GRAFANA_MYSQL_MONGODB.md)
2. **Logs:** Verificar `app.log` na raiz do projeto

---

## 📞 Suporte

Para dúvidas:
1. Consulte o [README.md](README.md) → Seção "Troubleshooting"
2. Verifique os logs: `tail -f app.log`
3. Teste com cURL: [curl_examples.md](curl_examples.md)

---

**Última atualização:** 2026-05-22

---

## 🗑️ Endpoint: Deletar Usuário

`DELETE /api/users/{id}`

- **Descrição:** Remove o registro do usuário com o ID informado. A implementação atual também:
	- remove todos os `posts` do usuário da tabela `posts`;
	- tenta apagar todas as imagens associadas aos posts no Firebase Storage;
	- tenta apagar a imagem de perfil do usuário no Firebase Storage.
- **Retornos:**
		- `200 OK` — Usuário e posts (e imagens associadas) removidos
		- `404 Not Found` — Usuário não encontrado

**Observação de implementação:** Relationships adicionais (comentários, likes, etc.) não são removidos automaticamente a menos que haja lógica e/ou cascades implementados para isso.
