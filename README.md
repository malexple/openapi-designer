# 1. Логин в Docker Hub
```bash
docker login -u malexple
```

# 2. Сборка образа
```bash
docker build -t malexple/openapi-designer:latest .
```

# 3. (Опционально) Тег с версией
```bash
docker tag malexple/openapi-designer:latest malexple/openapi-designer:1.0.0
```

# 4. Пуш в Docker Hub
```bash
docker push malexple/openapi-designer:latest
docker push malexple/openapi-designer:1.0.0
```

# 5. Запуск локально (с PostgreSQL)
```bash
docker-compose up -d
```