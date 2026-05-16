# ✅ CHECKLIST - DIA DA APRESENTAÇÃO

## Antes de sair de casa:
- [ ] Notebook carregado
- [ ] Cabo USB para ESP32 (2 unidades)
- [ ] ESP32 Luiz Henrique
- [ ] ESP32 Joice Barbosa
- [ ] Projeto PlatformIO no notebook

## Na faculdade (30 min antes):
1. [ ] Conectar notebook no WiFi da faculdade
2. [ ] Anotar nome do WiFi: ___________________
3. [ ] Anotar senha do WiFi: ___________________
4. [ ] Descobrir IP do notebook:
   - Abrir CMD
   - Digitar: `ipconfig`
   - Anotar IPv4: ___________________

5. [ ] Subir o backend Spring Boot:
   ```bash
   cd NET-DEV
   mvn spring-boot:run
   ```
   - [ ] Backend rodando em http://localhost:8080

6. [ ] Atualizar ESP32 Luiz Henrique:
   - [ ] Abrir `esp32_luiz_henrique_APRESENTACAO.cpp`
   - [ ] Trocar WIFI_SSID
   - [ ] Trocar WIFI_PASSWORD
   - [ ] Trocar BACKEND_URL (com IP anotado)
   - [ ] Copiar para `src/main.cpp`
   - [ ] Upload no ESP32
   - [ ] Testar Serial Monitor

7. [ ] Atualizar ESP32 Joice Barbosa:
   - [ ] Abrir `esp32_joice_barbosa_APRESENTACAO.cpp`
   - [ ] Trocar WIFI_SSID
   - [ ] Trocar WIFI_PASSWORD
   - [ ] Trocar BACKEND_URL (com IP anotado)
   - [ ] Copiar para `src/main.cpp`
   - [ ] Upload no ESP32
   - [ ] Testar Serial Monitor

8. [ ] Teste final:
   - [ ] Aproximar os 2 ESP32s
   - [ ] Ver logs de detecção no Serial Monitor
   - [ ] Verificar no backend se chegou o POST

## Durante a apresentação:
- [ ] Mostrar código
- [ ] Mostrar Serial Monitor
- [ ] Demonstrar detecção ao vivo
- [ ] Mostrar dados no backend/banco

## Tempo estimado de preparação: 15-20 minutos
