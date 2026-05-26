@echo off
echo ========================================
echo   LIBERANDO PORTA 8080 NO FIREWALL
echo ========================================
echo.
echo Execute este arquivo como ADMINISTRADOR!
echo.
pause

netsh advfirewall firewall add rule name="Proxnet API - Porta 8080" dir=in action=allow protocol=TCP localport=8080

echo.
echo [OK] Porta 8080 liberada no Firewall!
echo.
echo Seu colega pode acessar a API em:
echo http://172.16.22.16:8080/api
echo.
pause
