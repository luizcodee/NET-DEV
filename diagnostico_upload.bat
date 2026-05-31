@echo off
echo ========================================
echo   DIAGNOSTICO - UPLOAD DE IMAGENS
echo ========================================
echo.

echo [1/5] Verificando tabela posts no MySQL...
mysql -u root -p58377450 -e "USE proxnet; DESCRIBE posts;" 2>nul
if %errorlevel% equ 0 (
    echo [OK] Tabela posts existe
    echo.
    echo Estrutura da tabela:
    mysql -u root -p58377450 -e "USE proxnet; SHOW CREATE TABLE posts\G" 2>nul
) else (
    echo [ERRO] Tabela posts NAO existe!
    echo.
    echo Criando tabela posts...
    mysql -u root -p58377450 proxnet < create_posts_table.sql
)
echo.

echo [2/5] Verificando tabela users no MySQL...
mysql -u root -p58377450 -e "USE proxnet; DESCRIBE users;" 2>nul
if %errorlevel% equ 0 (
    echo [OK] Tabela users existe
    echo.
    echo Colunas da tabela users:
    mysql -u root -p58377450 -e "USE proxnet; SHOW COLUMNS FROM users;" 2>nul
) else (
    echo [ERRO] Tabela users NAO existe!
)
echo.

echo [3/5] Testando upload de foto de perfil...
echo.
echo Teste manual:
echo curl -X POST http://192.168.1.4:8080/api/users/2/upload-profile-image -F "file=@CAMINHO_DA_IMAGEM.jpg"
echo.

echo [4/5] Testando criacao de post com imagem...
echo.
echo Teste manual:
echo curl -X POST http://192.168.1.4:8080/api/posts/create-with-image -F "userId=2" -F "description=Teste" -F "image=@CAMINHO_DA_IMAGEM.jpg"
echo.

echo [5/5] Verificando logs do backend...
if exist app.log (
    echo [OK] Arquivo de log encontrado
    echo.
    echo Ultimas 20 linhas do log:
    powershell -Command "Get-Content app.log -Tail 20"
) else (
    echo [AVISO] Arquivo app.log nao encontrado
)
echo.

echo ========================================
echo   DIAGNOSTICO CONCLUIDO
echo ========================================
echo.
echo PROXIMOS PASSOS:
echo.
echo 1. Verifique se a tabela posts tem a coluna image_url
echo 2. Verifique se a tabela users tem a coluna profile_image_url
echo 3. Verifique os logs do backend para erros
echo 4. Teste o upload manualmente com curl
echo.
pause
