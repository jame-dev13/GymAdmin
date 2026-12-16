# Name Files
COMPOSE_PROD=docker-compose.prod.yaml
COMPOSE_BASE=docker-compose.yaml
COMPOSE_DEV=docker-compose.dev.yaml
ENV_DEV=.env.dev
ENV_PROD=.env.prod

# Production secret tree and compose interpolation file. ENV_FILE must contain
# only non-secret deployment settings (port binding, database name and user).
ENV_FILE ?= $(ENV_PROD)
SECRETS_ROOT ?= $(CURDIR)/secrets

# The backend runs with the same numeric UID/GID that owns the bind-mounted
# config tree. Derive it from the generated tree; before it exists, use the
# current user, or 10001 when invoked as root.
# Dereference the secrets/backend symlink: the link itself belongs to the
# deployment identity, while the config tree belongs to the backend UID/GID.
APP_UID ?= $(shell stat -Lc '%u' "$(SECRETS_ROOT)/backend" 2>/dev/null || { [ "$$(id -u)" -eq 0 ] && echo 10001 || id -u; })
APP_GID ?= $(shell stat -Lc '%g' "$(SECRETS_ROOT)/backend" 2>/dev/null || { [ "$$(id -g)" -eq 0 ] && echo 10001 || id -g; })

export APP_UID APP_GID SECRETS_ROOT ENV_FILE

# CMD prod
prod-secrets:
	./prepare-secrets.sh

prod-infisical-quiet:
	infisical secrets-manager run -- sh -c './prepare-secrets.sh && docker compose -f docker-compose.prod.yaml config --quiet'

prod-infisical-build:
	infisical secrets-manager run -- sh -c './prepare-secrets.sh && docker compose -f docker-compose.prod.yaml up --build --remove-orphans -d'

prod-build:
	docker compose --env-file $(ENV_FILE) -f $(COMPOSE_PROD) up --build -d --remove-orphans

prod-up:
	docker compose --env-file $(ENV_FILE) -f $(COMPOSE_PROD) up -d

prod-down:
	docker compose --env-file $(ENV_FILE) -f $(COMPOSE_PROD) down --timeout 5

prod-down-vol:
	docker compose --env-file $(ENV_FILE) -f $(COMPOSE_PROD) down -v --remove-orphans --timeout 5

prod-logs:
	docker compose --env-file $(ENV_FILE) -f $(COMPOSE_PROD) logs -f

prod-restart:
	docker compose --env-file $(ENV_FILE) -f $(COMPOSE_PROD) restart

# CMD dev
dev-build:
	docker compose --env-file $(ENV_DEV) -f $(COMPOSE_BASE) -f $(COMPOSE_DEV) up --build -d --remove-orphans

dev-up:
	docker compose --env-file $(ENV_DEV) -f $(COMPOSE_BASE) -f $(COMPOSE_DEV) up -d

dev-stop:
	docker compose --env-file $(ENV_DEV) -f $(COMPOSE_BASE) -f $(COMPOSE_DEV) stop --timeout 5

dev-down:
	docker compose --env-file $(ENV_DEV) -f $(COMPOSE_BASE) -f $(COMPOSE_DEV) down --timeout 5

dev-down-vol:
	docker compose --env-file $(ENV_DEV) -f $(COMPOSE_BASE) -f $(COMPOSE_DEV) down -v --timeout 5 --remove-orphans

dev-logs:
	docker compose --env-file $(ENV_DEV) -f $(COMPOSE_BASE) -f $(COMPOSE_DEV) logs -f

dev-restart:
	docker compose --env-file $(ENV_DEV) -f $(COMPOSE_BASE) -f $(COMPOSE_DEV) restart

clean-dev:
	docker compose --env-file $(ENV_DEV) -f $(COMPOSE_BASE) -f $(COMPOSE_DEV) down -v --remove-orphans --timeout 5

clean-prod:
	docker compose --env-file $(ENV_FILE) -f $(COMPOSE_PROD) down -v --remove-orphans --timeout 5

# Containers status
status:
	docker ps -a