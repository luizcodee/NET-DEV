# 🔧 Guia de Teste - Upload de Imagens e Posts

## ✅ Backend Status
- **URL Base**: `http://localhost:8080`
- **MySQL**: Conectado
- **Firebase Storage**: Pronto para uso
- **Transações**: ✅ @Transactional adicionado

---

## 📝 Teste 1: Upload de Foto de Perfil

### Verificar um usuário
```bash
curl -s http://localhost:8080/api/users/1 | json_pp
```

### Fazer upload de foto de perfil
```bash
# Windows - Substitua C:\caminho\foto.jpg pelo caminho real
curl -X POST http://localhost:8080/api/users/1/upload-profile-image ^
  -F "file=@C:\Users\luizc\Pictures\foto.jpg"

# Linux/Mac
curl -X POST http://localhost:8080/api/users/1/upload-profile-image \
  -F "file=@/path/to/foto.jpg"
```

### Verificar se a URL foi salva
```bash
curl -s http://localhost:8080/api/users/1 | json_pp
```

Você deve ver `profile_image_url` preenchido com a URL do Firebase!

---

## 📸 Teste 2: Criar Post SEM Imagem

```bash
curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -d "{\"userId\": 1, \"description\": \"Meu primeiro post\", \"imageUrl\": null}"
```

---

## 🖼️ Teste 3: Criar Post COM Imagem

```bash
# Windows - Substitua C:\caminho\foto.jpg pelo caminho real
curl -X POST http://localhost:8080/api/posts/create-with-image ^
  -F "userId=1" ^
  -F "description=Post com imagem!" ^
  -F "image=@C:\Users\luizc\Pictures\foto.jpg"

# Linux/Mac
curl -X POST http://localhost:8080/api/posts/create-with-image \
  -F "userId=1" \
  -F "description=Post com imagem!" \
  -F "image=@/path/to/foto.jpg"
```

---

## 📊 Teste 4: Listar Posts

```bash
curl -s http://localhost:8080/api/posts | json_pp
```

---

## 🔍 Teste 5: Diagnóstico do Sistema

```bash
curl -s http://localhost:8080/api/diagnostic/status | json_pp
```

---

## ⚠️ Problemas Resolvidos

### ✅ 1. Transações não finalizavam
**Problema**: `@PostMapping` e `@PutMapping` não tinham `@Transactional`
**Solução**: Adicionado `@Transactional` em todos os métodos de UPDATE/INSERT
**Arquivo**: `UserController.java`, `PostController.java`

### ✅ 2. Spring Security APIs Deprecadas
**Problema**: `.csrf().disable()` e `.and()` eram deprecated
**Solução**: Atualizado para Lambda DSL: `.csrf(csrf -> csrf.disable())`
**Arquivo**: `SecurityConfig.java`

### ✅ 3. Sem visibilidade de erro
**Problema**: Erros silenciosos no upload
**Solução**: Adicionado `DiagnosticController` para debug
**Arquivo**: `DiagnosticController.java`

---

## 🚀 Próximas Ações do Mobile

### React Native / Expo - Upload de Foto

```typescript
// services/api.ts
export const uploadProfileImage = async (userId: number, imageUri: string) => {
  const formData = new FormData();
  formData.append('file', {
    uri: imageUri,
    type: 'image/jpeg',
    name: `profile-${userId}.jpg`,
  } as any);

  const response = await api.post(
    `/users/${userId}/upload-profile-image`,
    formData,
    {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
    }
  );
  return response.data;
};

export const createPostWithImage = async (
  userId: number,
  description: string,
  imageUri: string
) => {
  const formData = new FormData();
  formData.append('userId', userId.toString());
  formData.append('description', description);
  formData.append('image', {
    uri: imageUri,
    type: 'image/jpeg',
    name: `post-${Date.now()}.jpg`,
  } as any);

  const response = await api.post('/posts/create-with-image', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  });
  return response.data;
};
```

---

## 📋 Checklist Final

- [ ] MySQL conectado: `curl http://localhost:8080/api/users`
- [ ] Firebase Storage pronto: `curl http://localhost:8080/api/diagnostic/status`
- [ ] Teste de upload bem-sucedido (retornar imageUrl)
- [ ] Teste de post bem-sucedido (retornar com ID)
- [ ] Imagem visível no Firebase Storage Console
- [ ] URL da imagem salva no MySQL `profile_image_url`
- [ ] Mobile enviando multipart/form-data corretamente
- [ ] Headers Content-Type corretos

---

**Data**: 2026-05-26
**Status**: ✅ Sistema Pronto para Uso
