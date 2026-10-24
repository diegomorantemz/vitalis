# VITALIS

Sistema de monitoreo de signos vitales para pacientes con tratamiento de fitocannabinoides.

## Estructura

```text
core-model/   Modelos compartidos (Kotlin/JVM): sesiones, mediciones, eventos, auth
backend/      API REST con Spring Boot 4 + Kotlin, PostgreSQL y JWT
android/      App móvil (Compose + Retrofit)
docker-compose.yml  PostgreSQL 16 para desarrollo local
```

## Requisitos

- JDK 17
- Docker (o Colima en macOS)
- Android Studio con SDK 37 (para la app móvil)

## Ejecutar el backend

```bash
docker compose up -d                 # PostgreSQL en localhost:55432
cd backend && ./gradlew bootRun      # API en http://localhost:8081
```

Al arrancar se crean usuarios de demo (solo si no existen):

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin@vitalis.local | Admin123! |
| MEDICO | medico@vitalis.local | Medico123! |
| PACIENTE | paciente@vitalis.local | Paciente123! |

Para generar una sesión simulada (solo ADMIN):

```bash
TOKEN=$(curl -s -X POST localhost:8081/api/v1/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"admin@vitalis.local","password":"Admin123!"}' | python3 -c "import sys,json;print(json.load(sys.stdin)['accessToken'])")
curl -X POST localhost:8081/api/v1/simulation/sessions -H "Authorization: Bearer $TOKEN"
```

## Ejecutar la app móvil

1. Abre la carpeta `android/` en Android Studio.
2. Inicia un emulador. La app usa `http://10.0.2.2:8081/` para llegar al backend del host.
3. Ejecuta el módulo `mobile`. Inicia sesión con `paciente@vitalis.local`.

## Pruebas

```bash
cd core-model && ../backend/gradlew test   # contratos JSON
cd backend && ./gradlew test               # backend
```

## Variables de entorno (opcionales)

| Variable | Descripción | Valor por defecto |
|---|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexión a PostgreSQL | `localhost:55432`, `vitalis` |
| `SERVER_PORT` | Puerto del backend | `8081` |
| `JWT_SECRET` | Clave de firma JWT (cámbiala fuera de desarrollo) | valor de desarrollo |
| `SEED_DEMO_USERS` | Crear usuarios de demo al arrancar | `true` |
