-- Создаём тестовую команду
INSERT INTO teams (id, name, description) VALUES
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Backend Team', 'Команда бэкенд-разработки');

-- Добавляем тестовых пользователей в команду
INSERT INTO team_members (team_id, username, role) VALUES
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'admin', 'ADMIN'),
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'architect', 'ARCHITECT'),
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'analyst', 'ANALYST'),
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'reviewer', 'REVIEWER'),
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'developer', 'VIEWER');

-- Глобальный шаблон
INSERT INTO specification_templates (id, name, description, content, format, is_default) VALUES
    ('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', 'REST API Template', 'Базовый шаблон REST API',
'openapi: 3.0.3
info:
  title: My API
  version: 1.0.0
  description: API description
  contact:
    name: API Support
    email: support@example.com
servers:
  - url: https://api.example.com/v1
    description: Production
  - url: http://localhost:8080/v1
    description: Development
paths: {}
components:
  schemas: {}
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT
security:
  - bearerAuth: []
', 'YAML', true);
