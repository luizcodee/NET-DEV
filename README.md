# 🌐 Proxnet API - Documentação Completa

> **Backend Spring Boot para detecção de proximidade BLE e rede social**

[![Java](https://img.shields.io/badge/Java-17-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)](https://www.mysql.com/)
[![MongoDB](https://img.shields.io/badge/MongoDB-6.0-green)](https://www.mongodb.com/)
[![Firebase](https://img.shields.io/badge/Firebase-Storage-orange)](https://firebase.google.com/)

LINK DO REPOSITORIO COM AS MELHORIAS ( MOBILE-FRONTEND ) :https://github.com/JoiceBsantos/network-dev

SEM AS MELHORIAS PARA COMPARAR A EVOLUÇÃO
https://github.com/luizcodee/network-dev-front-end

---

## 📋 Índice

- [Visão Geral](#-visão-geral)
- [Arquitetura](#-arquitetura)
- [Configuração do Ambiente](#-configuração-do-ambiente)
- [API Endpoints](#-api-endpoints)
  - [Autenticação](#1-autenticação)
  - [Usuários](#2-usuários)
  - [Posts](#3-posts)
  - [Proximidade](#4-proximidade-ble)
  - [RTC](#5-rtc-real-time-clock)
- [Modelos de Dados](#-modelos-de-dados)
- [Códigos de Status HTTP](#-códigos-de-status-http)
- [Exemplos de Integração Mobile](#-exemplos-de-integração-mobile)
- [Troubleshooting](#-troubleshooting)

---

## 🎯 Visão Geral

O **Proxnet** é uma API REST que combina:

1. **Rede Social**: Sistema de posts com imagens e feed
2. **Detecção de Proximidade**: Logs de dispositivos BLE (ESP32) próximos
3. **Autenticação**: Login com email/senha (sem tokens JWT)
4. **Upload de Imagens**: Firebase Storage para fotos de perfil e posts

### Tecnologias Utilizadas

| Componente | Tecnologia | Uso |
|------------|------------|-----|
| **Backend** | Spring Boot 3.x | API REST |
| **Java** | 17+ (LTS recomendado) | Linguagem de programação |
| **Banco Relacional** | MySQL 8.0 | Usuários, Posts, RTC Logs |
| **Banco NoSQL** | MongoDB 6.0 | Logs de Proximidade |
| **Storage** | Firebase Storage | Imagens (perfil e posts) |
| **Segurança** | BCrypt | Hash de senhas |
| **Validação** | Jakarta Validation | Validação de dados |

---

## 🏗️ Arquitetura

```
┌─────────────────────────────────────────────────────────────┐
│                      MOBILE APP                             │
│  (React Native / Flutter / Android / iOS)                   │
└────────────────┬────────────────────────────────────────────┘
                 │ HTTP/REST
                 ▼
┌─────────────────────────────────────────────────────────────┐
│                   SPRING BOOT API                           │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │ Controllers  │  │   Services   │  │ Repositories │     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
└────────┬────────────────────┬────────────────────┬─────────┘
         │                    │                    │
         ▼                    ▼                    ▼
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│  MySQL 8.0      │  │  MongoDB 6.0    │  │ Firebase Storage│
│  - users        │  │  - proximity_   │  │  - profile-     │
│  - posts        │  │    logs         │  │    images/      │
│  - rtc_logs     │  │                 │  │  - posts/       │
└─────────────────┘  └─────────────────┘  └─────────────────┘
```

---

## ⚙️ Configuração do Ambiente

### Pré-requisitos

- **Java 17+** (recomendado: Java 17 LTS ou Java 21 LTS)
  - Versões compatíveis: Java 17, 18, 19, 20, 21, 22, 23, 24
  - Download: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) ou [OpenJDK](https://adoptium.net/)
  - Verificar versão: `java -version`
- **Maven 3.8+**
- **MySQL 8.0+**
- **MongoDB 6.0+** (local ou Atlas)
- **Firebase Project** (para Storage)

### 1. Clonar o Repositório

```bash
git clone https://github.com/seu-usuario/proxnet.git
cd proxnet
```

### 2. Configurar Banco de Dados

#### MySQL

```bash
# Criar banco de dados
mysql -u root -p < create_database.sql
```

Ou manualmente:

```sql
CREATE DATABASE proxnet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE proxnet;
-- As tabelas serão criadas automaticamente pelo Hibernate
```

#### MongoDB

**Opção 1: Local**
```bash
# Instalar MongoDB Community
# https://www.mongodb.com/try/download/community

# Verificar se está rodando
mongo --version
```

**Opção 2: Docker**
```bash
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

### 3. Configurar Firebase Storage

1. Acesse [Firebase Console](https://console.firebase.google.com/)
2. Crie um projeto ou use existente
3. Vá em **Project Settings → Service Accounts**
4. Clique em **Generate New Private Key**
5. Salve o arquivo como `src/main/resources/serviceAccountKey.json`

### 4. Configurar application.yml

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/proxnet?useSSL=false&serverTimezone=UTC
    username: root
    password: SUA_SENHA_MYSQL
    
  data:
    mongodb:
      uri: mongodb://localhost:27017/proxnet_logs
```

### 5. Build e Executar

```bash
# Build
mvn clean package -DskipTests

# Executar
mvn spring-boot:run

# Ou via JAR
java -jar target/proxnet-0.0.1-SNAPSHOT.jar
```

A API estará disponível em: **http://localhost:8080**

---

## 🔌 API Endpoints

### Base URL

```
http://localhost:8080/api
```

---

### 1. Autenticação

#### 1.1 Registrar Novo Usuário

```http
POST /api/users/register
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "João Silva",
  "email": "joao.silva@example.com",
  "password": "senha123",
  "bio": "Desenvolvedor Full Stack",
  "stack": "Java, Spring Boot, React",
  "position": "Desenvolvedor Sênior",
  "uuidBluetooth": "PROXNET_Java_5"
}
```

---

### 2.x Deletar Usuário

```http
DELETE /api/users/{id}
```

- **Descrição:** Remove o usuário identificado por `{id}`. A implementação atual também:
  - remove todos os `posts` do usuário da tabela `posts`;
  - tenta apagar todas as imagens associadas aos posts no Firebase Storage;
  - tenta apagar a imagem de perfil do usuário no Firebase Storage.
- **Respostas:**
  - `200 OK` — Usuário e posts (e imagens associadas) deletados com sucesso
  - `404 Not Found` — Usuário não encontrado

**Exemplo cURL:**

```bash
curl -X DELETE http://localhost:8080/api/users/123
```

**Response (201 Created):**
```json
{
  "userId": 5,
  "name": "João Silva",
  "email": "joao.silva@example.com",
  "bio": "Desenvolvedor Full Stack",
  "stack": "Java, Spring Boot, React",
  "position": "Desenvolvedor Sênior",
  "uuidBluetooth": "PROXNET_Java_5",
  "profileImageUrl": null,
  "message": "Usuário criado com sucesso"
}
```

**Erros Possíveis:**
- `409 Conflict`: Email já cadastrado
- `400 Bad Request`: Dados inválidos (email inválido, senha < 6 caracteres)

---

#### 1.2 Login

```http
POST /api/users/login
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "joao.silva@example.com",
  "password": "senha123"
}
```

**Response (200 OK):**
```json
{
  "userId": 5,
  "name": "João Silva",
  "email": "joao.silva@example.com",
  "bio": "Desenvolvedor Full Stack",
  "stack": "Java, Spring Boot, React",
  "position": "Desenvolvedor Sênior",
  "uuidBluetooth": "PROXNET_Java_5",
  "profileImageUrl": "https://firebasestorage.googleapis.com/...",
  "message": "Login realizado com sucesso"
}
```

**Erros Possíveis:**
- `401 Unauthorized`: Email ou senha inválidos

**⚠️ IMPORTANTE:** 
- Não há tokens JWT nesta API
- Salve o `userId` retornado no login para usar em outras requisições
- A senha NUNCA é retornada (apenas o hash é armazenado)

---

### 2. Usuários

#### 2.1 Buscar Usuário por ID

```http
GET /api/users/{id}
```

**Exemplo:**
```http
GET /api/users/5
```

**Response (200 OK):**
```json
{
  "id": 5,
  "name": "João Silva",
  "email": "joao.silva@example.com",
  "bio": "Desenvolvedor Full Stack",
  "stack": "Java, Spring Boot, React",
  "position": "Desenvolvedor Sênior",
  "uuidBluetooth": "PROXNET_Java_5",
  "profileImageUrl": "https://firebasestorage.googleapis.com/..."
}
```

**Erros Possíveis:**
- `404 Not Found`: Usuário não encontrado

---

#### 2.2 Atualizar Perfil

```http
PUT /api/users/{id}
Content-Type: application/json
```

**Request Body (todos os campos são opcionais):**
```json
{
  "bio": "Desenvolvedor Full Stack Sênior",
  "stack": "Java, Spring Boot, React, Node.js",
  "position": "Tech Lead",
  "uuidBluetooth": "PROXNET_Java_5"
}
```

**Response (200 OK):**
```json
{
  "id": 5,
  "name": "João Silva",
  "email": "joao.silva@example.com",
  "bio": "Desenvolvedor Full Stack Sênior",
  "stack": "Java, Spring Boot, React, Node.js",
  "position": "Tech Lead",
  "uuidBluetooth": "PROXNET_Java_5",
  "profileImageUrl": "https://firebasestorage.googleapis.com/..."
}
```

**Erros Possíveis:**
- `404 Not Found`: Usuário não encontrado

---

#### 2.3 Upload de Foto de Perfil

```http
POST /api/users/{id}/upload-profile-image
Content-Type: multipart/form-data
```

**Form Data:**
- `file`: Arquivo de imagem (JPEG, PNG, etc.)

**Exemplo (cURL):**
```bash
curl -X POST \
  http://localhost:8080/api/users/5/upload-profile-image \
  -F "file=@/path/to/image.jpg"
```

**Response (200 OK):**
```json
{
  "imageUrl": "https://firebasestorage.googleapis.com/v0/b/dev-net-24be1.firebasestorage.app/o/profile-images%2F123-foto.jpg?alt=media"
}
```

**Erros Possíveis:**
- `404 Not Found`: Usuário não encontrado
- `500 Internal Server Error`: Erro no upload (Firebase)

**⚠️ IMPORTANTE:**
- A imagem antiga é deletada automaticamente ao fazer novo upload
- A URL retornada é pública e pode ser usada diretamente no app
- Formatos suportados: JPEG, PNG, GIF, WebP

---

### 3. Posts

#### 3.1 Criar Post (Apenas Texto)

```http
POST /api/posts
Content-Type: application/json
```

**Request Body:**
```json
{
  "userId": 5,
  "description": "Meu primeiro post no Proxnet! 🚀",
  "imageUrl": null
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "userId": 5,
  "description": "Meu primeiro post no Proxnet! 🚀",
  "imageUrl": null,
  "createdAt": "2024-01-15T10:30:00Z"
}
```

---

#### 3.2 Criar Post com Imagem

```http
POST /api/posts/create-with-image
Content-Type: multipart/form-data
```

**Form Data:**
- `userId`: ID do usuário (Long)
- `description`: Texto do post (String)
- `image`: Arquivo de imagem

**Exemplo (cURL):**
```bash
curl -X POST \
  http://localhost:8080/api/posts/create-with-image \
  -F "userId=5" \
  -F "description=Olha essa foto incrível!" \
  -F "image=@/path/to/photo.jpg"
```

**Response (201 Created):**
```json
{
  "id": 2,
  "userId": 5,
  "description": "Olha essa foto incrível!",
  "imageUrl": "https://firebasestorage.googleapis.com/v0/b/dev-net-24be1.firebasestorage.app/o/posts%2F456-photo.jpg?alt=media",
  "createdAt": "2024-01-15T10:35:00Z"
}
```

**Erros Possíveis:**
- `500 Internal Server Error`: Erro no upload da imagem

---

#### 3.3 Listar Posts (Feed)

```http
GET /api/posts?page=0&size=20&sort=createdAt,desc
```

**Query Parameters:**
- `page`: Número da página (default: 0)
- `size`: Itens por página (default: 20)
- `sort`: Ordenação (default: createdAt,desc)

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 2,
      "userId": 5,
      "description": "Olha essa foto incrível!",
      "imageUrl": "https://firebasestorage.googleapis.com/...",
      "createdAt": "2024-01-15T10:35:00Z"
    },
    {
      "id": 1,
      "userId": 5,
      "description": "Meu primeiro post no Proxnet! 🚀",
      "imageUrl": null,
      "createdAt": "2024-01-15T10:30:00Z"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 2,
  "totalPages": 1,
  "last": true
}
```

---

### 4. Proximidade (BLE)

#### 4.1 Registrar Detecção de Proximidade

```http
POST /api/proximity/detect
Content-Type: application/json
```

**Request Body:**
```json
{
  "originUserId": 2,
  "detectedUserId": 3,
  "rssi": -75,
  "timestamp": "2024-01-15T10:40:00Z"
}
```

**Campos:**
- `originUserId`: ID do usuário que detectou (obrigatório)
- `detectedUserId`: ID do usuário detectado (obrigatório)
- `rssi`: Intensidade do sinal BLE (obrigatório, negativo)
- `timestamp`: Momento da detecção (opcional, usa Instant.now() se omitido)

**Response (201 Created):**
```json
{
  "id": "65a1b2c3d4e5f6g7h8i9j0k1",
  "userIdOrigin": 2,
  "userIdDetected": 3,
  "timestamp": "2024-01-15T10:40:00Z",
  "rssi": -75
}
```

**⚠️ IMPORTANTE:**
- Este endpoint é usado principalmente pelos dispositivos ESP32
- RSSI (Received Signal Strength Indicator): quanto mais negativo, mais fraco o sinal
- Valores típicos: -30 (muito próximo) a -90 (distante)

---

### 5. RTC (Real-Time Clock)

#### 5.1 Sincronizar Timestamp do RTC

```http
POST /api/rtc/sync
Content-Type: application/json
```

**Request Body:**
```json
{
  "deviceId": "esp32_2",
  "timestamp": "2024-01-15T10:45:00"
}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "deviceId": "esp32_2",
  "timestamp": "2024-01-15T10:45:00",
  "createdAt": "2024-01-15T10:45:05Z"
}
```

**⚠️ IMPORTANTE:**
- Este endpoint é usado pelos dispositivos ESP32 com módulo RTC DS3231
- Permite sincronizar o relógio do dispositivo com o servidor

---

## 📊 Modelos de Dados

### User

```typescript
{
  id: number;                    // ID único (gerado automaticamente)
  name: string;                  // Nome completo (obrigatório)
  email: string;                 // Email único (obrigatório)
  passwordHash: string;          // Senha hasheada (NUNCA retornada)
  bio?: string;                  // Biografia (opcional, max 1000 chars)
  stack?: string;                // Tecnologias (opcional)
  position?: string;             // Cargo (opcional)
  uuidBluetooth?: string;        // UUID BLE (opcional)
  profileImageUrl?: string;      // URL da foto (opcional)
}
```

### Post

```typescript
{
  id: number;                    // ID único (gerado automaticamente)
  userId: number;                // ID do autor (obrigatório)
  description?: string;          // Texto do post (opcional, max 2000 chars)
  imageUrl?: string;             // URL da imagem (opcional)
  createdAt: string;             // ISO 8601 timestamp
}
```

### ProximityLog

```typescript
{
  id: string;                    // ID MongoDB (gerado automaticamente)
  userIdOrigin: number;          // ID do usuário que detectou
  userIdDetected: number;        // ID do usuário detectado
  timestamp: string;             // ISO 8601 timestamp
  rssi: number;                  // Intensidade do sinal (negativo)
}
```

---

## 🚦 Códigos de Status HTTP

| Código | Significado | Quando Ocorre |
|--------|-------------|---------------|
| `200 OK` | Sucesso | GET, PUT bem-sucedidos |
| `201 Created` | Criado | POST bem-sucedido (novo recurso) |
| `400 Bad Request` | Dados inválidos | Validação falhou |
| `401 Unauthorized` | Não autorizado | Login falhou |
| `404 Not Found` | Não encontrado | Recurso não existe |
| `409 Conflict` | Conflito | Email já cadastrado |
| `500 Internal Server Error` | Erro no servidor | Erro inesperado |

---

## 📱 Exemplos de Integração Mobile

### React Native / Expo

```typescript
// services/api.ts
import axios from 'axios';

const api = axios.create({
  baseURL: 'http://192.168.1.2:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Login
export const login = async (email: string, password: string) => {
  const response = await api.post('/users/login', { email, password });
  return response.data;
};

// Registrar
export const register = async (userData: {
  name: string;
  email: string;
  password: string;
  bio?: string;
  stack?: string;
  position?: string;
}) => {
  const response = await api.post('/users/register', userData);
  return response.data;
};

// Upload de foto de perfil
export const uploadProfileImage = async (userId: number, imageUri: string) => {
  const formData = new FormData();
  formData.append('file', {
    uri: imageUri,
    type: 'image/jpeg',
    name: 'profile.jpg',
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

// Criar post com imagem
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
    name: 'post.jpg',
  } as any);

  const response = await api.post('/posts/create-with-image', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  });
  return response.data;
};

// Listar posts (feed)
export const getFeed = async (page: number = 0, size: number = 20) => {
  const response = await api.get('/posts', {
    params: { page, size, sort: 'createdAt,desc' },
  });
  return response.data;
};

// Buscar usuário
export const getUser = async (userId: number) => {
  const response = await api.get(`/users/${userId}`);
  return response.data;
};

// Atualizar perfil
export const updateProfile = async (
  userId: number,
  data: {
    bio?: string;
    stack?: string;
    position?: string;
  }
) => {
  const response = await api.put(`/users/${userId}`, data);
  return response.data;
};
```

### Flutter / Dart

```dart
// services/api_service.dart
import 'dart:io';
import 'package:http/http.dart' as http;
import 'dart:convert';

class ApiService {
  static const String baseUrl = 'http://192.168.1.2:8080/api';

  // Login
  static Future<Map<String, dynamic>> login(String email, String password) async {
    final response = await http.post(
      Uri.parse('$baseUrl/users/login'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode({'email': email, 'password': password}),
    );

    if (response.statusCode == 200) {
      return jsonDecode(response.body);
    } else {
      throw Exception('Login falhou: ${response.body}');
    }
  }

  // Registrar
  static Future<Map<String, dynamic>> register(Map<String, dynamic> userData) async {
    final response = await http.post(
      Uri.parse('$baseUrl/users/register'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode(userData),
    );

    if (response.statusCode == 201) {
      return jsonDecode(response.body);
    } else {
      throw Exception('Registro falhou: ${response.body}');
    }
  }

  // Upload de foto de perfil
  static Future<Map<String, dynamic>> uploadProfileImage(
    int userId,
    File imageFile,
  ) async {
    var request = http.MultipartRequest(
      'POST',
      Uri.parse('$baseUrl/users/$userId/upload-profile-image'),
    );

    request.files.add(
      await http.MultipartFile.fromPath('file', imageFile.path),
    );

    var response = await request.send();
    var responseData = await response.stream.bytesToString();

    if (response.statusCode == 200) {
      return jsonDecode(responseData);
    } else {
      throw Exception('Upload falhou: $responseData');
    }
  }

  // Listar posts
  static Future<Map<String, dynamic>> getFeed({int page = 0, int size = 20}) async {
    final response = await http.get(
      Uri.parse('$baseUrl/posts?page=$page&size=$size&sort=createdAt,desc'),
    );

    if (response.statusCode == 200) {
      return jsonDecode(response.body);
    } else {
      throw Exception('Erro ao buscar feed: ${response.body}');
    }
  }

  // Buscar usuário
  static Future<Map<String, dynamic>> getUser(int userId) async {
    final response = await http.get(Uri.parse('$baseUrl/users/$userId'));

    if (response.statusCode == 200) {
      return jsonDecode(response.body);
    } else {
      throw Exception('Usuário não encontrado');
    }
  }
}
```

### Android (Kotlin + Retrofit)

```kotlin
// api/ApiService.kt
import retrofit2.Response
import retrofit2.http.*
import okhttp3.MultipartBody
import okhttp3.RequestBody

interface ApiService {
    @POST("users/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("users/register")
    suspend fun register(@Body request: RegisterRequest): Response<LoginResponse>

    @GET("users/{id}")
    suspend fun getUser(@Path("id") userId: Long): Response<User>

    @PUT("users/{id}")
    suspend fun updateProfile(
        @Path("id") userId: Long,
        @Body request: UpdateProfileRequest
    ): Response<User>

    @Multipart
    @POST("users/{id}/upload-profile-image")
    suspend fun uploadProfileImage(
        @Path("id") userId: Long,
        @Part file: MultipartBody.Part
    ): Response<ImageUploadResponse>

    @GET("posts")
    suspend fun getFeed(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
        @Query("sort") sort: String = "createdAt,desc"
    ): Response<FeedResponse>

    @Multipart
    @POST("posts/create-with-image")
    suspend fun createPostWithImage(
        @Part("userId") userId: RequestBody,
        @Part("description") description: RequestBody,
        @Part image: MultipartBody.Part
    ): Response<Post>
}

// RetrofitClient.kt
object RetrofitClient {
    private const val BASE_URL = "http://192.168.1.2:8080/api/"

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
```

---

## 🔧 Troubleshooting

### Problema: Erro 500 ao registrar proximidade

**Causa:** MongoDB não está rodando ou não está acessível.

**Solução:**
```bash
# Verificar se MongoDB está rodando
mongo --version

# Iniciar MongoDB (Linux/Mac)
sudo systemctl start mongod

# Ou via Docker
docker start mongodb
```

### Problema: Erro ao fazer upload de imagem

**Causa:** Arquivo `serviceAccountKey.json` não encontrado ou inválido.

**Solução:**
1. Baixe o arquivo do Firebase Console
2. Coloque em `src/main/resources/serviceAccountKey.json`
3. Reinicie a aplicação

### Problema: Email já cadastrado (409)

**Causa:** Tentativa de registrar com email que já existe.

**Solução:**
- Use outro email
- Ou faça login com o email existente

### Problema: Conexão recusada (Connection refused)

**Causa:** Backend não está rodando ou URL incorreta.

**Solução:**
```bash
# Verificar se backend está rodando
curl http://localhost:8080/api/posts

# Verificar logs
tail -f app.log
```

---

## 📚 Documentação Adicional

- **[SISTEMA_LOGIN.md](SISTEMA_LOGIN.md)** - Detalhes do sistema de autenticação
- **[MIGRACAO.md](MIGRACAO.md)** - Guia de migração Firebase Auth → Email/Senha
- **[create_database.sql](create_database.sql)** - Script de criação do banco
- **[curl_examples.md](curl_examples.md)** - Exemplos de requisições cURL
- **[postman_collection.json](postman_collection.json)** - Coleção Postman

---

## 👥 Usuários de Teste

| ID | Nome | Email | Senha | Stack |
|----|------|-------|-------|-------|
| 2 | Luiz Henrique | luiz.henrique@proxnet.com | senha123 | Java |
| 3 | Joice Barbosa | joice.barbosa@proxnet.com | senha123 | Java |
| 4 | Adriel Pereira | adriel.pereira@proxnet.com | senha123 | Java |

---

## 🤝 Suporte

Para dúvidas ou problemas:

1. Verifique a seção [Troubleshooting](#-troubleshooting)
2. Consulte os logs da aplicação: `tail -f app.log`
3. Abra uma issue no repositório

---

## 📄 Licença

Este projeto é parte de um trabalho acadêmico.

---

**Desenvolvido com ❤️ pela equipe Net-Dev**
