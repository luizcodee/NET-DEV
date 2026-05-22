# Configuração Grafana - MySQL e MongoDB

## 1. Conectar MySQL no Grafana

### 1.1. Adicionar Data Source MySQL
1. Abra o Grafana: `http://localhost:3000` (usuário/senha padrão: admin/admin)
2. Menu lateral → **Connections** → **Data sources** → **Add data source**
3. Selecione **MySQL**
4. Configure:
   - **Name**: `Proxnet MySQL`
   - **Host**: `localhost:3306`
   - **Database**: `proxnet`
   - **User**: `root`
   - **Password**: `********`
   - **Max open connections**: `100`
   - **Max idle connections**: `2`
5. Clique em **Save & test**

### 1.2. Queries úteis para MySQL

#### Tabela Users
```sql
SELECT 
  id,
  name,
  email,
  bio,
  stack,
  position,
  uuid_bluetooth
FROM users
ORDER BY id
```

#### Tabela Posts
```sql
SELECT 
  id,
  user_id,
  description,
  image_url,
  created_at
FROM posts
ORDER BY created_at DESC
LIMIT 100
```

#### Tabela RTC Logs
```sql
SELECT 
  id,
  device_id,
  timestamp,
  received_at,
  TIMESTAMPDIFF(SECOND, timestamp, received_at) AS delay_seconds
FROM rtc_logs
WHERE $__timeFilter(received_at)
ORDER BY received_at DESC
```

#### Estatísticas de Posts por Usuário
```sql
SELECT 
  u.name AS usuario,
  COUNT(p.id) AS total_posts
FROM users u
LEFT JOIN posts p ON u.id = p.user_id
GROUP BY u.id, u.name
ORDER BY total_posts DESC
```

---

## 2. Conectar MongoDB no Grafana

### 2.1. Instalar Plugin MongoDB
1. Abra o terminal/cmd como **Administrador**
2. Execute:
```bash
grafana-cli plugins install grafana-mongodb-datasource
```
3. Reinicie o Grafana:
   - Windows: Reinicie o serviço "Grafana" no Gerenciador de Serviços
   - Ou feche e abra o Grafana novamente

### 2.2. Adicionar Data Source MongoDB
1. Menu lateral → **Connections** → **Data sources** → **Add data source**
2. Busque por **MongoDB**
3. Configure:
   - **Name**: `Proxnet MongoDB`
   - **Connection String**: `mongodb://localhost:27017`
   - **Database**: `proxnet_logs`
4. Clique em **Save & test**

### 2.3. Queries úteis para MongoDB

#### Todos os Proximity Logs
```javascript
db.proximity_logs.find({})
```

#### Logs por usuário origem
```javascript
db.proximity_logs.find({
  "userIdOrigin": 3
})
```

#### Logs recentes (últimas 24h)
```javascript
db.proximity_logs.find({
  "timestamp": {
    "$gte": new Date(Date.now() - 24*60*60*1000)
  }
}).sort({"timestamp": -1})
```

#### Contagem de detecções por usuário
```javascript
db.proximity_logs.aggregate([
  {
    "$group": {
      "_id": "$userIdOrigin",
      "total_detections": { "$sum": 1 }
    }
  },
  {
    "$sort": { "total_detections": -1 }
  }
])
```

#### Média de RSSI por par de usuários
```javascript
db.proximity_logs.aggregate([
  {
    "$group": {
      "_id": {
        "origin": "$userIdOrigin",
        "detected": "$userIdDetected"
      },
      "avg_rssi": { "$avg": "$rssi" },
      "count": { "$sum": 1 }
    }
  },
  {
    "$sort": { "count": -1 }
  }
])
```

---

## 3. Dashboards Sugeridos

### Dashboard 1: Visão Geral de Usuários (MySQL)
- **Panel 1**: Stat - Total de usuários cadastrados
- **Panel 2**: Table - Lista de usuários com stack e position
- **Panel 3**: Bar Chart - Posts por usuário

### Dashboard 2: Feed de Posts (MySQL)
- **Panel 1**: Stat - Total de posts
- **Panel 2**: Table - Posts recentes com usuário e data
- **Panel 3**: Time Series - Posts criados ao longo do tempo

### Dashboard 3: Proximity Logs (MongoDB)
- **Panel 1**: Stat - Total de detecções de proximidade
- **Panel 2**: Table - Logs recentes de proximidade
- **Panel 3**: Heatmap - Matriz de interações entre usuários
- **Panel 4**: Gauge - RSSI médio (qualidade do sinal)

### Dashboard 4: RTC Logs (MySQL)
- **Panel 1**: Time Series - Sincronizações RTC ao longo do tempo
- **Panel 2**: Stat - Delay médio de sincronização
- **Panel 3**: Table - Histórico de sincronizações por dispositivo

---

## 4. Variáveis de Dashboard

### Variável: Selecionar Usuário (MySQL)
```sql
SELECT id AS __value, name AS __text
FROM users
ORDER BY name
```

### Variável: Selecionar Período
- Type: **Interval**
- Values: `5m,15m,1h,6h,12h,1d,7d,30d`

---

## 5. Alertas (Opcional)

### Alerta: Nenhuma detecção de proximidade nas últimas 2 horas
- Query MongoDB: Contar logs nas últimas 2h
- Condição: Se count < 1, disparar alerta

### Alerta: Delay RTC muito alto
- Query MySQL: Média de delay_seconds
- Condição: Se avg > 60 segundos, disparar alerta

---

## 6. Troubleshooting

### MySQL não conecta
- Verifique se o MySQL está rodando: `mysql -u root -p`
- Verifique firewall/porta 3306
- Teste credenciais no MySQL Workbench

### MongoDB não conecta
- Verifique se o MongoDB está rodando: `mongosh`
- Verifique porta 27017
- Teste conexão: `mongosh mongodb://localhost:27017/proxnet_logs`

### Plugin MongoDB não aparece
- Verifique instalação: `grafana-cli plugins ls`
- Reinicie o Grafana após instalar o plugin
- Verifique logs do Grafana em `C:\Program Files\GrafanaLabs\grafana\data\log\`

---

## 7. Exemplo de Dashboard JSON (Importar)

Você pode criar um arquivo `dashboard_proxnet.json` e importar no Grafana:
- Menu → Dashboards → Import → Upload JSON file

---

## 8. Recursos Adicionais

- Documentação Grafana MySQL: https://grafana.com/docs/grafana/latest/datasources/mysql/
- Plugin MongoDB: https://grafana.com/grafana/plugins/grafana-mongodb-datasource/
- Grafana Query Examples: https://grafana.com/docs/grafana/latest/panels-visualizations/query-transform-data/
