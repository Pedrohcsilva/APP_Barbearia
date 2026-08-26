# 💈 Barbearia do Pedro — Sistema Completo de Agendamentos

Aplicativo nativo Android moderno com tema exclusivo **Cyber & Neumorphism**, integrado a uma API REST assíncrona de alta performance desenvolvida em **FastAPI (Python)**.

---

## 📱 Tecnologias Utilizadas

### 🤖 Android Nativo
- **Linguagem**: Kotlin (100%)
- **UI Toolkit**: Jetpack Compose com Material Design 3
- **Design System**: Neumorphic Cyber Theme com paleta escurecida, relevos, sombras suaves e detalhes em Azul Cobalto e Cobre
- **Injeção de Dependências**: Dagger Hilt
- **Arquitetura**: MVVM + Clean Architecture + StateFlow
- **Banco de Dados Local (Offline-First)**: Room Database
- **Comunicação HTTP / REST**: Retrofit 2 + OkHttp + Gson
- **Segurança**: Criptografia de Tokens via EncryptedSharedPreferences

### ⚡ Backend API
- **Framework**: FastAPI (Python 3.12)
- **ORM / Banco de Dados**: SQLAlchemy 2.0 Async + SQLite / PostgreSQL
- **Validação de Dados**: Pydantic v2
- **Autenticação & RBAC**: JWT (JSON Web Tokens) com controle de acesso baseado em papéis (`ADMIN`, `BARBER`, `CLIENT`, `GUEST`)
- **Controle de Concorrência**: Bloqueio pessimista contra duplo agendamento de horários (*double-booking prevention*)
- **Testes Automatizados**: Pytest com 100% de cobertura nos fluxos críticos de autenticação, agendamentos e regras de permissão

---

## 🚀 Como Executar o Projeto

### 1. ⚙️ Inicializando o Backend (FastAPI)

Abra o terminal na pasta `backend`:

```powershell
cd backend
# Ativar o ambiente virtual
.\venv\Scripts\Activate.ps1

# Iniciar o servidor
python -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

Ou simplesmente execute o arquivo:
```powershell
.\INICIAR_SERVIDOR.bat
```

> **Documentação Interativa da API**: Acesse `http://127.0.0.1:8000/docs` no navegador.

---

### 2. 📱 Compilando o Aplicativo Android

1. Abra a pasta `android` no **Android Studio**.
2. Aguarde a sincronização do Gradle.
3. Conecte um dispositivo físico via USB/Wi-Fi ou inicie um emulador.
4. Clique no botão **Run** (`Shift + F10`).

---

## 🔑 Credenciais Padrão para Testes

### 👑 Perfil Administrador / Barbeiro Oficial
- **E-mail**: `pedro@barbearia.com`
- **Senha**: `admin123`
- **Permissões**: Acesso irrestrito à aba **Clientes**, gerenciamento de cortes e criação de serviços.

### 👤 Perfil Cliente
- **Celular**: `11987654321`
- **Senha**: `senha123`
- **Permissões**: Visualização de serviços, agendamento de horários e gerenciamento de seus próprios cortes.

---

## 📂 Estrutura do Repositório

```text
├── android/               # Projeto Android Nativo (Kotlin & Jetpack Compose)
│   ├── app/
│   │   └── src/main/java/com/barbearia/pedro/
│   │       ├── data/      # Repositórios, Room DAO, DTOs, API Retrofit
│   │       ├── domain/    # Modelos de domínio, interfaces, Use Cases
│   │       └── presentation/ # Telas Compose, ViewModels, Design System
├── backend/               # Servidor FastAPI REST
│   ├── app/
│   │   ├── api/routes/    # Rotas (auth, appointments, services, clients, users)
│   │   ├── core/          # Configurações, banco de dados, segurança
│   │   ├── models/        # Modelos SQLAlchemy
│   │   ├── schemas/       # Schemas Pydantic
│   │   └── services/      # Regras de negócio e controle de concorrência
│   └── tests/             # Testes automatizados com Pytest
└── INICIAR_SERVIDOR.bat   # Script rápido para inicialização do servidor local
```
