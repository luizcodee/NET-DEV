@echo off
chcp 65001 > nul
echo ============================================================================
echo 🔍 TESTE DETALHADO DOS ENDPOINTS
echo ============================================================================
echo.

set BASE_URL=http://localhost:8080/api
set USER_ID=2

echo [TESTE 1] Buscar usuário ID 2
echo Endpoint: GET %BASE_URL%/users/%USER_ID%
echo.
curl -v -X GET %BASE_URL%/users/%USER_ID%
echo.
echo.
echo ============================================================================
echo.

echo [TESTE 2] Listar posts
echo Endpoint: GET %BASE_URL%/posts
echo.
curl -v -X GET %BASE_URL%/posts
echo.
echo.
echo ============================================================================
echo.

echo [TESTE 3] Criar post SEM imagem
echo Endpoint: POST %BASE_URL%/posts
echo Body: {"userId": 2, "description": "Teste de post sem imagem"}
echo.
curl -v -X POST %BASE_URL%/posts ^
  -H "Content-Type: application/json" ^
  -d "{\"userId\": 2, \"description\": \"Teste de post sem imagem\"}"
echo.
echo.
echo ============================================================================
echo.

echo [TESTE 4] Upload de foto de perfil
echo IMPORTANTE: Você precisa ter uma imagem para testar!
echo.
echo Para testar, execute manualmente:
echo curl -v -X POST %BASE_URL%/users/%USER_ID%/upload-profile-image -F "file=@C:\caminho\sua-foto.jpg"
echo.
echo Substitua C:\caminho\sua-foto.jpg pelo caminho real da sua imagem
echo.
echo ============================================================================
echo.

echo [TESTE 5] Criar post COM imagem
echo IMPORTANTE: Você precisa ter uma imagem para testar!
echo.
echo Para testar, execute manualmente:
echo curl -v -X POST %BASE_URL%/posts/create-with-image -F "userId=2" -F "description=Teste" -F "image=@C:\caminho\sua-foto.jpg"
echo.
echo ============================================================================
echo.

echo Testes concluídos!
echo.
echo Se você viu erros 500 ou 400, copie a mensagem de erro e me envie.
echo.
pause
