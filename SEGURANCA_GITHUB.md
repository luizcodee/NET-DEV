# 🔒 GUIA DE SEGURANÇA - GITHUB

## ✅ ARQUIVOS PROTEGIDOS

Os seguintes arquivos foram adicionados ao `.gitignore` e **NÃO serão enviados ao GitHub**:

### Scripts Locais (contêm IPs e caminhos específicos):
- `start_all.bat`
- `test_databases.bat`
- `test_integration.bat`
- `test_mobile_api.bat`

### Logs:
- `app.log`
- `mvn_run.log`
- `*.log`

### Configurações Sensíveis:
- `application-local.yml`
- `serviceAccountKey.json`

### Arquivos Temporários:
- `test_login.json`
- `test_posts.json`
- `test_login_result.json`
- `test_posts_result.json`

---

## 📝 ARQUIVOS `.example` CRIADOS

Foram criadas versões de exemplo dos scripts sem informações sensíveis:

1. ✅ `start_all.bat.example`
2. ✅ `test_integration.bat.example`
3. ✅ `test_mobile_api.bat.example`
4. ✅ `test_databases.bat.example`

**Estes arquivos `.example` PODEM ser enviados ao GitHub!**

---

## 🚀 COMO USAR OS ARQUIVOS `.example`

### Para você (desenvolvedor original):

**Você já tem os arquivos originais**, então não precisa fazer nada! Continue usando:
- `start_all.bat`
- `test_integration.bat`
- `test_mobile_api.bat`
- `test_databases.bat`

---

### Para outros desenvolvedores (que clonarem o repositório):

1. **Copie os arquivos `.example`:**
   ```bash
   copy start_all.bat.example start_all.bat
   copy test_integration.bat.example test_integration.bat
   copy test_mobile_api.bat.example test_mobile_api.bat
   copy test_databases.bat.example test_databases.bat
   ```

2. **Edite os arquivos copiados:**
   
   **Em `start_all.bat`:**
   - Substitua `CAMINHO_DO_SEU_PROJETO_BACKEND` pelo caminho real
   - Substitua `CAMINHO_DO_SEU_PROJETO_MOBILE` pelo caminho real

   **Em `test_integration.bat` e `test_mobile_api.bat`:**
   - Substitua `SEU_IP` pelo IP da sua máquina
   - Execute `ipconfig` para descobrir seu IP

   **Em `test_databases.bat`:**
   - Substitua `SUA_SENHA` pela senha do MySQL

3. **Use os arquivos normalmente!**

---

## 📊 RESUMO DO QUE FOI FEITO

### ✅ Atualizado:
- `.gitignore` - Adicionadas regras para proteger arquivos sensíveis

### ✅ Criado:
- `start_all.bat.example`
- `test_integration.bat.example`
- `test_mobile_api.bat.example`
- `test_databases.bat.example`
- `SEGURANCA_GITHUB.md` (este arquivo)

### 🔒 Protegido:
- Scripts com IPs locais
- Scripts com caminhos específicos
- Scripts com senhas
- Logs
- Arquivos temporários

---

## ✅ CHECKLIST PARA COMMIT

Antes de fazer commit, verifique:

- [x] `.gitignore` atualizado
- [x] Arquivos `.example` criados
- [x] Arquivos sensíveis NÃO estão sendo commitados
- [x] `serviceAccountKey.json` está no `.gitignore`
- [x] Senhas NÃO estão em arquivos commitados

---

## 🎯 COMANDOS GIT SEGUROS

```bash
# Ver o que será commitado
git status

# Adicionar apenas arquivos seguros
git add .gitignore
git add *.example
git add *.md
git add *.txt
git add README.md

# Verificar novamente
git status

# Commit
git commit -m "docs: adicionar documentação e arquivos de exemplo"

# Push
git push origin main
```

---

## ⚠️ NUNCA COMMITE:

- ❌ `serviceAccountKey.json` (credenciais Firebase)
- ❌ Arquivos com senhas
- ❌ Arquivos com IPs específicos
- ❌ Logs com dados sensíveis
- ❌ Tokens ou chaves de API

---

## ✅ PODE COMMITAR:

- ✅ Arquivos `.example`
- ✅ Documentação (`.md`, `.txt`)
- ✅ Código fonte (`.java`, `.tsx`, `.ts`)
- ✅ Configurações genéricas
- ✅ README e guias

---

## 🔍 VERIFICAR SE ALGO VAZOU

Se você já commitou algo sensível por engano:

```bash
# Remover arquivo do histórico
git filter-branch --force --index-filter \
  "git rm --cached --ignore-unmatch ARQUIVO_SENSIVEL" \
  --prune-empty --tag-name-filter cat -- --all

# Forçar push (CUIDADO!)
git push origin --force --all
```

**Melhor ainda:** Gere novas credenciais se algo vazou!

---

## 📚 DOCUMENTAÇÃO ADICIONAL

- `.gitignore` - Lista completa de arquivos ignorados
- `README.md` - Documentação principal do projeto
- `INTEGRACAO_COMPLETA.md` - Guia de integração

---

## ✅ CONCLUSÃO

**Seu projeto está seguro para o GitHub!** 🔒

- Arquivos sensíveis protegidos
- Versões `.example` criadas
- `.gitignore` atualizado
- Documentação completa

**Pode fazer commit e push com segurança!** 🚀

---

**Criado em:** ${new Date().toLocaleString('pt-BR')}
**Desenvolvido pela equipe Net-Dev** ❤️
