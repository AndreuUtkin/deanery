#!/usr/bin/env bash
#
# Запуск проекта «Деканат» (Jmix 2.8.6, Spring Boot 3.5, PostgreSQL).
#
# Что делает скрипт:
#   1) поднимает контейнер PostgreSQL (порт 5433) и создаёт БД deanery, если нужно;
#   2) находит JDK 21 (javac) и выставляет JAVA_HOME;
#   3) запускает приложение через ./gradlew bootRun.
#
# Приложение: http://localhost:8080   Логин: admin / admin   (demo)
#
set -euo pipefail

cd "$(dirname "$0")"

# ---------- 1. PostgreSQL ----------
if command -v docker >/dev/null 2>&1; then
  if ! docker ps --format '{{.Names}}' | grep -qx 'jmix-postgres'; then
    if docker ps -a --format '{{.Names}}' | grep -qx 'jmix-postgres'; then
      echo "==> Запускаю существующий контейнер jmix-postgres"
      docker start jmix-postgres >/dev/null
    else
      echo "==> Создаю контейнер PostgreSQL (jmix-postgres, порт 5433)"
      docker run -d --name jmix-postgres \
        -e POSTGRES_PASSWORD=postgres -e POSTGRES_USER=postgres \
        -p 5433:5432 postgres:16 >/dev/null
    fi
    echo "==> Жду готовности PostgreSQL..."
    for i in $(seq 1 30); do
      docker exec jmix-postgres pg_isready -U postgres >/dev/null 2>&1 && break
      sleep 2
    done
  fi

  # создать БД deanery, если её нет
  if ! docker exec jmix-postgres psql -U postgres -tAc \
        "SELECT 1 FROM pg_database WHERE datname='deanery'" | grep -q 1; then
    echo "==> Создаю базу данных deanery"
    docker exec jmix-postgres psql -U postgres -c "CREATE DATABASE deanery" >/dev/null
  fi
  echo "==> PostgreSQL готов (localhost:5433, БД deanery)"
else
  echo "!! Docker не найден. Убедитесь, что PostgreSQL доступен на localhost:5433, БД deanery"
fi

# ---------- 2. JDK ----------
if [ -z "${JAVA_HOME:-}" ] || [ ! -x "${JAVA_HOME:-}/bin/javac" ]; then
  for d in \
    /home/user/.vscode/extensions/sonarsource.sonarlint-vscode-6.3.0-linux-x64/jre/21.0.12.1-linux-x86_64.tar \
    /home/user/.vscode/extensions/sonarsource.sonarlint-vscode-6.2.0-linux-x64/jre/21.0.12.1-linux-x86_64.tar \
    /usr/lib/jvm/java-21-openjdk-amd64 \
    /usr/lib/jvm/java-1.21.0-openjdk-amd64 ; do
    if [ -x "$d/bin/javac" ]; then
      export JAVA_HOME="$d"
      break
    fi
  done
fi
if [ -z "${JAVA_HOME:-}" ] || [ ! -x "$JAVA_HOME/bin/javac" ]; then
  echo "!! Не найден JDK 21 (нужен именно JDK с javac, а не JRE)."
  echo "   Установите JDK 21 или задайте JAVA_HOME вручную."
  exit 1
fi
export PATH="$JAVA_HOME/bin:$PATH"
echo "==> JAVA_HOME = $JAVA_HOME"

# ---------- 3. Запуск ----------
if [ -x "./gradlew" ]; then
  GRADLE="./gradlew"
elif [ -x "/home/user/.gradle-dist/gradle-8.14.3/bin/gradle" ]; then
  GRADLE="/home/user/.gradle-dist/gradle-8.14.3/bin/gradle"
else
  echo "!! Gradle не найден (нет ./gradlew и /home/user/.gradle-dist/gradle-8.14.3)."
  exit 1
fi

echo "==> Запускаю приложение (http://localhost:8080, admin/admin). Ctrl+C — остановить."
echo "    Первый запуск собирает фронтенд Vaadin — это может занять пару минут."
exec $GRADLE bootRun --console=plain
