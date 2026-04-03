# CURL examples for Proxnet API

Replace `{{BASE_URL}}` (e.g. http://localhost:8080) and `{{BEARER_TOKEN}}` with a valid Firebase ID token (for protected endpoints).

1) Create or get current user

```bash
curl -X POST "{{BASE_URL}}/api/users" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {{BEARER_TOKEN}}" \
  -d '{
    "name": "Luiz",
    "bio": "Dev Fullstack",
    "stack": "Java,Spring,React",
    "position": "Desenvolvedor",
    "uuidBluetooth": "123e4567-e89b-12d3-a456-426614174000"
}'
```

2) Get current user

```bash
curl -X GET "{{BASE_URL}}/api/users/me" \
  -H "Authorization: Bearer {{BEARER_TOKEN}}"
```

3) Update user profile

```bash
curl -X PUT "{{BASE_URL}}/api/users/1" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {{BEARER_TOKEN}}" \
  -d '{"bio":"Nova bio"}'
```

4) Create post

```bash
curl -X POST "{{BASE_URL}}/api/posts" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {{BEARER_TOKEN}}" \
  -d '{"userId":1, "description":"Olá mundo!", "imageUrl":null}'
```

5) Get feed (paginated)

```bash
curl -X GET "{{BASE_URL}}/api/posts?page=0&size=20" \
  -H "Authorization: Bearer {{BEARER_TOKEN}}"
```

6) Register proximity detection

```bash
curl -X POST "{{BASE_URL}}/api/proximity/detect" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {{BEARER_TOKEN}}" \
  -d '{"originUserId":1, "detectedUserId":2, "rssi": -65}'
```
