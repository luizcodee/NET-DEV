@echo off
echo ============================================================================
echo PROXNET - Teste de Upload de Imagens
echo ============================================================================
echo.

REM Configuração
set BASE_URL=http://localhost:8080/api
set USER_ID=2

echo [1/4] Testando conexão com o servidor...
curl -s -o nul -w "Status: %%{http_code}\n" %BASE_URL%/users/%USER_ID%
echo.

echo [2/4] Testando buscar usuário...
curl -X GET %BASE_URL%/users/%USER_ID%
echo.
echo.

echo [3/4] Testando criar post SEM imagem...
curl -X POST %BASE_URL%/posts ^
  -H "Content-Type: application/json" ^
  -d "{\"userId\": %USER_ID%, \"description\": \"Teste de post sem imagem\"}"
echo.
echo.

echo [4/4] Para testar upload de imagem de perfil, use:
echo curl -X POST %BASE_URL%/users/%USER_ID%/upload-profile-image -F "file=@CAMINHO_DA_IMAGEM.jpg"
echo.

echo Para testar upload de post com imagem, use:
echo curl -X POST %BASE_URL%/posts/create-with-image -F "userId=%USER_ID%" -F "description=Teste" -F "image=@CAMINHO_DA_IMAGEM.jpg"
echo.

echo ============================================================================
echo Testes concluídos!
echo ============================================================================
pause
