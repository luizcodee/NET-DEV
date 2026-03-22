# Proxnet (NET-DEV)

Projeto backend Spring Boot simples para detecção de proximidade e feed social.

## O que tem aqui
- APIs REST para usuários, posts e logs de proximidade
- Integração com Firebase Admin para verificação de tokens
- Persistência: PostgreSQL (JPA) + MongoDB (logs)

## Segurança — importante
- Não comite arquivos com segredos. Este repositório já contém um `.gitignore` que exclui:
  - `src/main/resources/application.yml`
  - `src/main/resources/serviceAccountKey.json`

## Configuração local
1. Copie `src/main/resources/application.yml.example` para `src/main/resources/application.yml` e preencha as variáveis de conexão (Postgres e Mongo).
2. Coloque sua chave de serviço do Firebase em `src/main/resources/serviceAccountKey.json` (opcional) ou configure a variável de ambiente `GOOGLE_APPLICATION_CREDENTIALS` apontando para o JSON.
3. Verifique que **application.yml** e **serviceAccountKey.json** NÃO estão sendo versionados (veja `.gitignore`).

## Build e execução
Para compilar o JAR:
```
mvn -U clean package -DskipTests
```

Para rodar em desenvolvimento (Spring Boot):
```
mvn spring-boot:run
```

Ou executar o JAR gerado:
```
java -jar target/proxnet-0.0.1-SNAPSHOT.jar
```

## Deploy / CI
- Use GitHub Actions (ou outro CI) e injete segredos via GitHub Secrets — nunca coloque credenciais no repositório.

## Observações
- O repositório remoto foi configurado em: https://github.com/luizcodee/NET-DEV.git
- Se quiser, posso criar um pipeline CI básico que usa `application.yml.example` e variáveis de ambiente para injetar segredos.

## Contato
Se precisar que eu adicione o `README` em outro idioma ou inclua exemplos de chamadas curl, diga qual você prefere.