-- Добавляем колонку global с дефолтным значением
ALTER TABLE specification_templates
ADD COLUMN IF NOT EXISTS global BOOLEAN NOT NULL DEFAULT false;

-- Добавляем колонку created_by
ALTER TABLE specification_templates
ADD COLUMN IF NOT EXISTS created_by VARCHAR(255);

-- Таблица связи шаблонов с командами (ManyToMany)
CREATE TABLE IF NOT EXISTS template_teams (
    template_id UUID NOT NULL REFERENCES specification_templates(id) ON DELETE CASCADE,
    team_id UUID NOT NULL REFERENCES teams(id) ON DELETE CASCADE,
    PRIMARY KEY (template_id, team_id)
);

-- Индексы для быстрого поиска
CREATE INDEX IF NOT EXISTS idx_template_teams_template ON template_teams(template_id);
CREATE INDEX IF NOT EXISTS idx_template_teams_team ON template_teams(team_id);
