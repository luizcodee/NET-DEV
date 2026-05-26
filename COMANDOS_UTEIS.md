# 🛠️ Comandos Úteis - Proxnet

## 🚀 Inicialização

### Iniciar Tudo Automaticamente
```bash
cd "c:\Users\luizc\OneDrive\Desktop\App facul 2026"
start_all.bat
```

### Iniciar Backend
```bash
cd "c:\Users\luizc\OneDrive\Desktop\App facul 2026"
mvn spring-boot:run
```

### Iniciar Mobile
```bash
cd "C:\Projeto front end\network-dev"
npm start
```

---

## 🧪 Testes

### Testar Integração Completa
```bash
cd "c:\Users\luizc\OneDrive\Desktop\App facul 2026"
test_integration.bat
```

### Testar Backend (cURL)
```bash
# Listar posts
curl http://192.168.1.4:8080/api/posts

# Login
curl -X POST http://192.168.1.4:8080/api/users/login ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"luiz.henrique@proxnet.com\",\"password\":\"senha123\"}"

# Buscar usuário
curl http://192.168.1.4:8080/api/users/2
```

---

## 🔧 Manutenção

### Limpar e Recompilar Backend
```bash
cd "c:\Users\luizc\OneDrive\Desktop\App facul 2026"
mvn clean install -DskipTests
```

### Reinstalar Dependências Mobile
```bash
cd "C:\Projeto front end\network-dev"
rm -rf node_modules
npm install
```

### Limpar Cache do Expo
```bash
cd "C:\Projeto front end\network-dev"
npx expo start -c
```

---

## 🗄️ Banco de Dados

### Iniciar MySQL
```bash
net start MySQL80
```

### Iniciar MongoDB
```bash
net start MongoDB
```

### Conectar ao MySQL
```bash
mysql -u root -p
use proxnet;
show tables;
```

### Conectar ao MongoDB
```bash
mongo
use proxnet_logs
db.proximity_logs.find().pretty()
```

---

## 🔍 Debug

### Ver Logs do Backend
```bash
cd "c:\Users\luizc\OneDrive\Desktop\App facul 2026"
type app.log
```

### Ver IP da Máquina
```bash
ipconfig | findstr /i "IPv4"
```

### Verificar Portas em Uso
```bash
netstat -ano | findstr :8080
netstat -ano | findstr :3306
netstat -ano | findstr :27017
```

---

## 🔥 Firewall

### Liberar Porta 8080 (Backend)
```bash
netsh advfirewall firewall add rule name="Proxnet Backend" dir=in action=allow protocol=TCP localport=8080
```

### Verificar Regras do Firewall
```bash
netsh advfirewall firewall show rule name=all | findstr "Proxnet"
```

---

## 📦 Build

### Build Backend (JAR)
```bash
cd "c:\Users\luizc\OneDrive\Desktop\App facul 2026"
mvn clean package -DskipTests
```

### Build Mobile (APK - Android)
```bash
cd "C:\Projeto front end\network-dev"
eas build --platform android
```

---

## 🔄 Atualizar IP

### 1. Descobrir Novo IP
```bash
ipconfig | findstr /i "IPv4"
```

### 2. Atualizar no Mobile
Edite: `C:\Projeto front end\network-dev\src\services\api.ts`
```typescript
const baseURL = 'http://SEU_NOVO_IP:8080/api';
```

### 3. Reiniciar Mobile
```bash
cd "C:\Projeto front end\network-dev"
npx expo start -c
```

---

## 📊 Monitoramento

### Ver Requisições em Tempo Real (Backend)
```bash
cd "c:\Users\luizc\OneDrive\Desktop\App facul 2026"
tail -f app.log
```

### Ver Logs do Expo (Mobile)
Os logs aparecem automaticamente no terminal onde você rodou `npm start`

---

## 🎯 Atalhos Rápidos

| Comando | Descrição |
|---------|-----------|
| `start_all.bat` | Inicia backend + mobile |
| `test_integration.bat` | Testa conectividade |
| `mvn spring-boot:run` | Inicia backend |
| `npm start` | Inicia mobile |
| `ipconfig` | Ver IP da máquina |

---

## 📱 Expo Commands

```bash
# Iniciar com cache limpo
npm start -- --clear

# Iniciar em modo tunnel (para redes complexas)
npm start -- --tunnel

# Abrir no Android
npm run android

# Abrir no iOS
npm run ios

# Abrir no navegador
npm run web
```

---

## 🐛 Comandos de Emergência

### Backend não responde
```bash
# Matar processo na porta 8080
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### Mobile travado
```bash
# Limpar tudo e reiniciar
cd "C:\Projeto front end\network-dev"
rm -rf node_modules
npm install
npx expo start -c
```

### Banco de dados corrompido
```bash
# Recriar banco MySQL
mysql -u root -p < create_database.sql
```

---

**Mantenha este arquivo como referência rápida!** 📚
