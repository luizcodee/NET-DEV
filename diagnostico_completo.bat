@echo off
chcp 65001 > nul
echo ============================================================================
echo 🔧 PROXNET - Diagnóstico Completo de Upload
echo ============================================================================
echo.

REM Configuração
set BASE_URL=http://localhost:8080/api
set MYSQL_USER=root
set MYSQL_DB=proxnet

echo [1/6] Verificando se o Spring Boot está rodando...
curl -s -o nul -w "Status HTTP: %%{http_code}\n" %BASE_URL%/users/2
if %errorlevel% neq 0 (
    echo ❌ ERRO: Aplicação Spring Boot não está respondendo!
    echo    Solução: Execute 'mvn spring-boot:run' ou 'start_all.bat'
    echo.
) else (
    echo ✅ Spring Boot está rodando
    echo.
)

echo [2/6] Verificando arquivo serviceAccountKey.json...
if exist "src\main\resources\serviceAccountKey.json" (
    echo ✅ Arquivo serviceAccountKey.json encontrado
    echo.
) else (
    echo ❌ ERRO: Arquivo serviceAccountKey.json NÃO encontrado!
    echo    Localização esperada: src\main\resources\serviceAccountKey.json
    echo    Solução: Baixe do Firebase Console e coloque neste caminho
    echo.
)

echo [3/6] Verificando estrutura do banco de dados MySQL...
echo    Executando: SHOW TABLES;
mysql -u %MYSQL_USER% -p%MYSQL_DB% -e "USE %MYSQL_DB%; SHOW TABLES;" 2>nul
if %errorlevel% neq 0 (
    echo ❌ ERRO: Não foi possível conectar ao MySQL
    echo    Solução: Verifique se o MySQL está rodando e as credenciais estão corretas
    echo.
) else (
    echo.
    echo    Verificando tabela 'posts'...
    mysql -u %MYSQL_USER% -p%MYSQL_DB% -e "USE %MYSQL_DB%; DESCRIBE posts;" 2>nul
    if %errorlevel% neq 0 (
        echo ❌ ERRO: Tabela 'posts' NÃO existe!
        echo    Solução: Execute 'mysql -u root -p < fix_database.sql'
        echo.
    ) else (
        echo ✅ Tabela 'posts' existe
        echo.
    )
    
    echo    Verificando coluna 'profile_image_url' na tabela 'users'...
    mysql -u %MYSQL_USER% -p%MYSQL_DB% -e "USE %MYSQL_DB%; DESCRIBE users;" | findstr "profile_image_url" >nul
    if %errorlevel% neq 0 (
        echo ❌ ERRO: Coluna 'profile_image_url' NÃO existe na tabela 'users'!
        echo    Solução: Execute 'mysql -u root -p < fix_database.sql'
        echo.
    ) else (
        echo ✅ Coluna 'profile_image_url' existe na tabela 'users'
        echo.
    )
)

echo [4/6] Testando endpoint GET /api/users/2...
curl -s %BASE_URL%/users/2 > temp_response.json
if %errorlevel% neq 0 (
    echo ❌ ERRO: Não foi possível buscar usuário
    echo.
) else (
    echo ✅ Usuário encontrado:
    type temp_response.json
    echo.
    echo.
    del temp_response.json
)

echo [5/6] Testando endpoint GET /api/posts...
curl -s %BASE_URL%/posts > temp_posts.json
if %errorlevel% neq 0 (
    echo ❌ ERRO: Não foi possível buscar posts
    echo.
) else (
    echo ✅ Endpoint de posts funcionando:
    type temp_posts.json
    echo.
    echo.
    del temp_posts.json
)

echo [6/6] Testando criar post SEM imagem...
curl -s -X POST %BASE_URL%/posts ^
  -H "Content-Type: application/json" ^
  -d "{\"userId\": 2, \"description\": \"Teste de diagnóstico\"}" > temp_post_created.json
if %errorlevel% neq 0 (
    echo ❌ ERRO: Não foi possível criar post
    echo.
) else (
    echo ✅ Post criado com sucesso:
    type temp_post_created.json
    echo.
    echo.
    del temp_post_created.json
)

echo ============================================================================
echo 📋 RESUMO DO DIAGNÓSTICO
echo ============================================================================
echo.
echo Para testar upload de FOTO DE PERFIL, execute:
echo curl -X POST %BASE_URL%/users/2/upload-profile-image -F "file=@C:\caminho\foto.jpg"
echo.
echo Para testar upload de POST COM IMAGEM, execute:
echo curl -X POST %BASE_URL%/posts/create-with-image -F "userId=2" -F "description=Teste" -F "image=@C:\caminho\foto.jpg"
echo.
echo ============================================================================
echo Diagnóstico concluído!
echo ============================================================================
pause
