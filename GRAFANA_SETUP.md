# Configuração Grafana para RTC Dashboard

## 1. Adicionar Data Source (MySQL)
- Settings → Data Sources → Add data source → MySQL
- Host: `localhost:3306`
- Database: `proxnet` (ou o nome do seu banco)
- User/Password: suas credenciais MySQL

## 2. Criar Dashboard

### Query SQL para Time Series:
```sql
SELECT 
  timestamp AS time,
  deviceId AS metric,
  UNIX_TIMESTAMP(timestamp) AS value
FROM rtc_logs
WHERE $__timeFilter(timestamp)
ORDER BY timestamp
```

### Query para tabela de logs recentes:
```sql
SELECT 
  deviceId,
  timestamp,
  receivedAt,
  TIMESTAMPDIFF(SECOND, timestamp, receivedAt) AS delay_seconds
FROM rtc_logs
ORDER BY receivedAt DESC
LIMIT 100
```

## 3. Painéis sugeridos
- **Time Series**: Linha do tempo dos timestamps recebidos
- **Stat**: Último timestamp recebido
- **Table**: Histórico de sincronizações
- **Gauge**: Delay entre timestamp RTC e recebimento no servidor

## 4. Variáveis
Criar variável `$deviceId` para filtrar por dispositivo:
```sql
SELECT DISTINCT deviceId FROM rtc_logs
```
