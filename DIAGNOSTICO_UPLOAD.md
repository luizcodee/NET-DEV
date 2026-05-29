# 🔧 Guia de Diagnóstico - Problemas com Upload de Imagens

## ❌ Problema Relatado

- Upload de foto de perfil não funciona
- Criar post com imagem não funciona
- No MySQL só aparece a coluna `profile_image_url` (não é uma tabela!)

---

## ✅ Solução Passo a Passo

### 1️⃣ Corrigir Estrutura do Banco de Dados

**IMPORTANTE:** `profile_image_url` é uma **COLUNA** da tabela `users`, não uma tabela separada!

Execute o script de correção:

```bash
mysql -u root -p < fix_database.sql
```

Ou manualmente no MySQL:

```sql
USE proxnet;

-- Criar tabela posts se não existir
CREATE TABLE IF NOT EXISTS posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    description TEXT,
    image_url VARCHAR(2000),
    created_at TIMESTAMP(6) DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Verificar tabelas
SHOW TABLES;
-- Deve mostrar: posts, rtc_logs, users

-- Verificar estrutura da tabela users
DESCRIBE users;
-- Deve ter a coluna: profile_image_url VARCHAR(2000)

-- Verificar estrutura da tabela posts
DESCRIBE posts;
-- Deve ter a coluna: image_url VARCHAR(2000)
```

---

### 2️⃣ Verificar Firebase Storage

Verifique se o arquivo `serviceAccountKey.json` está correto:

```bash
# Deve estar em:
src/main/resources/serviceAccountKey.json

# Verificar se existe
dir src\main\resources\serviceAccountKey.json
```

Se não existir ou estiver incorreto:

1. Acesse [Firebase Console](https://console.firebase.google.com/)
2. Selecione o projeto: **dev-net-24be1**
3. Vá em **Project Settings → Service Accounts**
4. Clique em **Generate New Private Key**
5. Salve como `src/main/resources/serviceAccountKey.json`
6. **REINICIE** a aplicação Spring Boot

---

### 3️⃣ Testar Endpoints

Execute o script de teste:

```bash
test_upload.bat
```

Ou teste manualmente:

#### A) Testar Upload de Foto de Perfil

```bash
# Substitua C:\caminho\foto.jpg pelo caminho real da sua imagem
curl -X POST http://localhost:8080/api/users/2/upload-profile-image ^
  -F "file=@C:\Users\luizc\Pictures\foto.jpg"
```

**Resposta esperada (200 OK):**
```json
{
  "imageUrl": "https://firebasestorage.googleapis.com/v0/b/dev-net-24be1.firebasestorage.app/o/profile-images%2F..."
}
```

#### B) Testar Criar Post com Imagem

```bash
curl -X POST http://localhost:8080/api/posts/create-with-image ^
  -F "userId=2" ^
  -F "description=Meu primeiro post com imagem!" ^
  -F "image=@C:\Users\luizc\Pictures\foto.jpg"
```

**Resposta esperada (201 Created):**
```json
{
  "id": 1,
  "userId": 2,
  "description": "Meu primeiro post com imagem!",
  "imageUrl": "https://firebasestorage.googleapis.com/v0/b/dev-net-24be1.firebasestorage.app/o/posts%2F...",
  "createdAt": "2024-01-15T10:30:00Z"
}
```

---

### 4️⃣ Verificar Logs de Erro

Se ainda não funcionar, verifique os logs:

```bash
# Ver últimas 50 linhas do log
tail -n 50 app.log

# Ou no Windows
type app.log
```

**Erros comuns:**

#### Erro: "Tabela posts não existe"
```
Table 'proxnet.posts' doesn't exist
```
**Solução:** Execute o `fix_database.sql`

#### Erro: "serviceAccountKey.json não encontrado"
```
FileNotFoundException: serviceAccountKey.json
```
**Solução:** Baixe o arquivo do Firebase Console e coloque em `src/main/resources/`

#### Erro: "403 Forbidden" no Firebase
```
403 Forbidden: Permission denied
```
**Solução:** Verifique as regras do Firebase Storage:

```javascript
// Firebase Console → Storage → Rules
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      allow read, write: if true;  // Para desenvolvimento
    }
  }
}
```

---

### 5️⃣ Verificar no MySQL

Após fazer upload, verifique se salvou no banco:

```sql
USE proxnet;

-- Verificar foto de perfil do usuário 2
SELECT id, name, profile_image_url FROM users WHERE id = 2;

-- Verificar posts com imagem
SELECT id, user_id, description, image_url, created_at FROM posts;
```

**Resultado esperado:**

```
+----+----------------+--------------------------------------------------+
| id | name           | profile_image_url                                |
+----+----------------+--------------------------------------------------+
|  2 | Luiz Henrique  | https://firebasestorage.googleapis.com/v0/b/...  |
+----+----------------+--------------------------------------------------+
```

---

## 🔍 Checklist de Diagnóstico

- [ ] Tabela `posts` existe no MySQL
- [ ] Tabela `users` tem a coluna `profile_image_url`
- [ ] Arquivo `serviceAccountKey.json` existe em `src/main/resources/`
- [ ] Aplicação Spring Boot está rodando (porta 8080)
- [ ] Firebase Storage tem permissões corretas
- [ ] Endpoint `/api/users/2` retorna dados do usuário
- [ ] Endpoint `/api/posts` retorna lista vazia ou com posts

---

## 📱 Testando do Mobile

Se estiver testando do app mobile, use o IP da máquina:

```typescript
// Descobrir IP da máquina Windows
// CMD: ipconfig
// Procure por "IPv4 Address"

// Exemplo: 192.168.1.100
const api = axios.create({
  baseURL: 'http://192.168.1.100:8080/api'
});
```

---

## 🆘 Ainda não funciona?

Execute este comando para diagnóstico completo:

```bash
diagnostico_upload.bat
```

Ou manualmente:

```bash
echo === VERIFICANDO ESTRUTURA DO BANCO ===
mysql -u root -p -e "USE proxnet; SHOW TABLES; DESCRIBE users; DESCRIBE posts;"

echo === VERIFICANDO ARQUIVO FIREBASE ===
dir src\main\resources\serviceAccountKey.json

echo === VERIFICANDO APLICAÇÃO ===
curl http://localhost:8080/api/users/2

echo === VERIFICANDO POSTS ===
curl http://localhost:8080/api/posts
```

---

## 📝 Resumo

1. **Backend (Spring Boot):** Código está correto ✅
2. **Banco de Dados:** Precisa ter a tabela `posts` criada
3. **Firebase:** Precisa do arquivo `serviceAccountKey.json`
4. **Fluxo:**
   - Upload → Firebase Storage (gera URL)
   - URL → Salva no MySQL (coluna `image_url` ou `profile_image_url`)
   - Mobile → Usa a URL para exibir a imagem

**A mudança NÃO é no mobile, é no backend (banco de dados)!**
