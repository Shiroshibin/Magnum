# Деплой TattooApp на сервер через GitHub Actions (CI/CD)

Эта инструкция описывает, как:
1. Залить проект на GitHub.
2. Настроить автоматический деплой бэкенда на Ubuntu-сервер при каждом пуше в ветку `main`.

---

# Требования

- Аккаунт на [GitHub](https://github.com).
- Сервер на **Ubuntu 22.04/24.04 LTS** с root-доступом по SSH.
- Установленный [Git](https://git-scm.com/download/win) на локальной машине (Windows).

---

# 1. Создание репозитория на GitHub

1. Откройте [github.com](https://github.com) и авторизуйтесь.
2. Нажмите **New** (зелёная кнопка) → дайте имя репозиторию `TattooApp`.
3. Нажмите **Create repository**.
4. Скопируйте URL репозитория.

---

# 2. Авторизация GitHub в PowerShell

GitHub больше не принимает обычный пароль аккаунта при пуше по HTTPS. Нужно использовать **Personal Access Token (classic)**.

## 2.1 Создание токена

1. На GitHub зайдите: **Settings → Developer settings → Personal access tokens → Tokens (classic)**.
2. Нажмите **Generate new token (classic)**.
3. Дайте имя токену, выберите срок действия.
4. В разделе **Select scopes** поставьте галочку **`repo`** (доступ к репозиториям).
5. Нажмите **Generate token**.
6. **Скопируйте токен** — он показывается только один раз.

## 2.2 Настройка Git в PowerShell

Открой PowerShell и выполни:

```powershell
git config --global credential.helper manager
git config --global user.name "your-name"
git config --global user.email "your-email@example.com"
```

При первом `git push` PowerShell спросит логин и пароль:
- **Логин:** ваш username на GitHub.
- **Пароль:** вставьте скопированный **Personal Access Token** (не пароль от аккаунта!).
- Git Credential Manager запомнит токен, и вводить его повторно не придётся.

---

# 3. Первый пуш проекта с локальной машины

Открой терминал PowerShell в корне проекта `TattooApp`:

```powershell
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/TattooApp.git
git push -u origin main
```

После этого весь код будет на GitHub.

---

# 4. Подготовка сервера (Ubuntu)

Зайдите на сервер по SSH:

```bash
ssh root@YOUR_SERVER_IP
```

## 4.1 Обновление системы

```bash
sudo apt update && sudo apt upgrade -y
```

## 4.2 Установка базовых инструментов

```bash
sudo apt install -y curl wget git nano ufw
```

---

## 4.3 Установка Docker и Docker Compose

```bash
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /usr/share/keyrings/docker-archive-keyring.gpg

echo "deb [arch=$(dpkg --print-architecture) signed-by=/usr/share/keyrings/docker-archive-keyring.gpg] https://download.docker.com/linux/ubuntu $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

sudo apt install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin
```

## 4.4 Проверка установки Docker

```bash
sudo docker --version
sudo docker compose version
```

## 4.5 Добавление текущего пользователя в группу docker (опционально)

```bash
sudo usermod -aG docker $USER
newgrp docker
```

---

## 4.6 Создание пользователя для деплоя (опционально, но рекомендуется)

```bash
adduser deployer
usermod -aG docker deployer
```

Далее в инструкции подразумевается пользователь `deployer`. Если используете `root` или `ubuntu`, подставьте своё имя.

# 5 Первое ручное клонирование

На сервере:

```bash
cd ~
git clone https://github.com/YOUR_USERNAME/TattooApp.git
```

## 5.1 Создание SSH-ключа для GitHub Actions

На сервере, от имени пользователя `deployer`:

```bash
ssh-keygen -t ed25519 -C "github-actions" -f ~/.ssh/github_actions -N ""
cat ~/.ssh/github_actions.pub >> ~/.ssh/authorized_keys
chmod 600 ~/.ssh/authorized_keys
```

Скопируйте **приватный** ключ:  

```bash
cat ~/.ssh/github_actions
```

Выделите и скопируйте весь текст (начинается с `-----BEGIN OPENSSH PRIVATE KEY-----`).

---

## 5.2 Настройка секретов в GitHub

В репозитории на GitHub перейдите:  
**Settings → Secrets and variables → Actions → New repository secret**

Добавьте 4 секрета:

| Название | Значение |
|---|---|
| `SSH_HOST` | IP-адрес вашего сервера |
| `SSH_USER` | `deployer` (или ваш пользователь) |
| `SSH_PRIVATE_KEY` | Весь текст приватного ключа |
| `ENV_FILE` | Содержимое production-файла `backend/.env` |

---

## 5.3 Создание workflow для автодеплоя

В проекте создайте файл: `.github/workflows/deploy.yml`

Содержимое:

```yaml
name: Deploy to Ubuntu Server

on:
  push:
    branches: [main]

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout code
        uses: actions/checkout@v4

      - name: Deploy via SSH
        uses: appleboy/ssh-action@v1.0.0
        with:
          host: ${{ secrets.SSH_HOST }}
          username: ${{ secrets.SSH_USER }}
          key: ${{ secrets.SSH_PRIVATE_KEY }}
          envs: ENV_FILE
          script: |
            set -e
            cd ~/TattooApp
            git pull origin main
            echo "$ENV_FILE" > backend/.env
            docker compose down
            docker compose up -d --build
            docker compose ps
```

Закоммите и запушьте:

```powershell
git add .github/workflows/deploy.yml
git commit -m "Add GitHub Actions deploy workflow"
git push origin main
```

---

## 5.4 Проверка деплоя

1. На GitHub откройте вкладку **Actions** — там появится запуск workflow `Deploy to Ubuntu Server`.
2. Дождитесь зелёной галочки (✅).
3. На сервере проверьте статус:

```bash
docker compose ps
curl http://localhost:8000/health
```

4. Откройте в браузере: `http://YOUR_SERVER_IP:8000/docs`

---

# 6. Как работает обновление

Теперь любой `git push` в `main` автоматически:
- подтянет изменения на сервер;
- пересоберёт Docker-образы;
- перезапустит контейнеры;
- применит миграции (сервис `migrate` в `docker-compose.yml`).

Если нужно откатить изменения:
- Зайдите на сервер и выполните: `docker compose down && git reset --hard HEAD~1 && docker compose up -d --build`.

---

# 7. Полезные ссылки

[GitHub Docs: Encrypted secrets](https://docs.github.com/en/actions/security-guides/using-secrets-in-github-actions)

---