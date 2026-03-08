# Subir o projeto no GitHub

## 1. Instalar Git (se ainda não tiver)

- Baixe em: https://git-scm.com/download/win  
- Durante a instalação, marque a opção **"Git from the command line and also from 3rd-party software"** para que o `git` fique disponível no PowerShell/CMD.

## 2. Fazer login no GitHub

### Opção A — GitHub no navegador (criar repositório manualmente)

1. Acesse https://github.com e faça **Login**.
2. Clique em **"+"** (canto superior direito) → **"New repository"**.
3. Preencha:
   - **Repository name:** `ms-axonios-identity-access` (ou outro nome).
   - **Description:** `Microserviço Identity & Access - Axonios`.
   - **Public** ou **Private**.
   - **Não** marque "Add a README" (o projeto já tem um).
4. Clique em **"Create repository"**.
5. Na página do repositório vazio, copie a URL (HTTPS ou SSH), por exemplo:  
   `https://github.com/SEU_USUARIO/ms-axonios-identity-access.git`

### Opção B — GitHub CLI (terminal)

Se tiver o [GitHub CLI](https://cli.github.com/) instalado:

```powershell
gh auth login
```

Siga o fluxo (browser ou token). Depois:

```powershell
cd c:\Users\kamil\source\ms_axonios_identity_access
gh repo create ms-axonios-identity-access --private --source=. --remote=origin --push
```

Isso cria o repositório, configura o `origin` e faz o primeiro push.

## 3. Inicializar Git e enviar o código (se usou Opção A)

Abra **PowerShell** ou **Git Bash** no diretório do projeto e rode:

```powershell
cd c:\Users\kamil\source\ms_axonios_identity_access

git init
git add .
git commit -m "Initial commit: Identity & Access microservice"

git branch -M main
git remote add origin https://github.com/SEU_USUARIO/ms-axonios-identity-access.git
git push -u origin main
```

Substitua `SEU_USUARIO` pelo seu usuário do GitHub.

### Autenticação no push (HTTPS)

- Se o GitHub pedir usuário e senha, use:
  - **Usuário:** seu login do GitHub  
  - **Senha:** um **Personal Access Token** (senha de conta não funciona mais).  
- Criar token: GitHub → **Settings** → **Developer settings** → **Personal access tokens** → **Tokens (classic)** → **Generate new token**. Marque pelo menos o escopo **repo**.

### Usar SSH em vez de HTTPS

Se você já configurou uma chave SSH no GitHub:

```powershell
git remote add origin git@github.com:SEU_USUARIO/ms-axonios-identity-access.git
git push -u origin main
```

## 4. Conferir

Acesse o repositório no navegador; todos os arquivos do microserviço devem aparecer lá.
