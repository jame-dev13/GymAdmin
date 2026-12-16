#!/usr/bin/env bash
# Generate Docker/Spring secret files from environment variables (for example,
# variables injected by `infisical run`). The existing secrets tree is replaced.
set -Eeuo pipefail
set +x
umask 077

SECRETS_ROOT="${SECRETS_ROOT:-}"
REBUILD_STARTED=0
BUILD_COMPLETE=0
GENERATED_FILES=0
SKIPPED_OPTIONAL=0

log() {
  printf '[prepare-secrets] %s\n' "$*"
}

die() {
  printf '[prepare-secrets] ERROR: %s\n' "$*" >&2
  exit 1
}

on_error() {
  local status="$1"
  local line="$2"
  printf '[prepare-secrets] ERROR: falló un comando del sistema (código %s, línea %s). No se muestra el comando ni datos sensibles.\n' \
    "$status" "$line" >&2
  exit "$status"
}

on_signal() {
  local signal="$1"
  local status="$2"
  printf '[prepare-secrets] ERROR: ejecución interrumpida por %s.\n' "$signal" >&2
  exit "$status"
}

cleanup() {
  local status=$?
  trap - EXIT

  # Never leave a partially generated tree that could be mistaken for a
  # complete set of secrets. Preserve the old tree on preflight failures.
  if (( REBUILD_STARTED == 1 && BUILD_COMPLETE == 0 )) && [[ -n "$SECRETS_ROOT" ]]; then
    if [[ -e "$SECRETS_ROOT" ]]; then
      if ! rm -rf -- "$SECRETS_ROOT"; then
        printf '[prepare-secrets] ERROR: no fue posible limpiar el árbol incompleto de secretos.\n' >&2
      fi
    fi
  fi

  exit "$status"
}

trap 'on_error "$?" "$LINENO"' ERR
trap 'on_signal INT 130' INT
trap 'on_signal TERM 143' TERM
trap 'on_signal HUP 129' HUP
trap cleanup EXIT

usage() {
  cat <<'USAGE'
Usage:
  infisical run -- sudo -E ./prepare-secrets.sh
  sudo -E ./prepare-secrets.sh

The script replaces the configured secrets directory on every successful run.
Set SECRETS_ROOT to override the default <script-directory>/secrets path.
USAGE
}

if [[ "${1:-}" == "--help" || "${1:-}" == "-h" ]]; then
  usage
  exit 0
fi
[[ $# -eq 0 ]] || { usage >&2; exit 2; }

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd -P)"

# Each entry follows: secret-name|INFISICAL_NAME|optional|required
BACKEND_SECRETS=(
  'app-auth-redirect-home|APP_AUTH_REDIRECT_HOME|required'
  'app-auth-redirect-url-reset|APP_AUTH_REDIRECT_URL_RESET|required'
  'app-auth-redirect-welcome|APP_AUTH_REDIRECT_WELCOME|required'
  'app-cors-allowed-origins|APP_CORS_ALLOWED_ORIGINS|required'
  'backup-host|BACKUP_HOST|required'
  'backup-port|BACKUP_PORT|required'
  'datasource-url|DATASOURCE_URL|required'
  'datasource-username|DATASOURCE_USERNAME|required'
  'db-name|DB_NAME|required'
  'db_password|DATASOURCE_PASSWORD|required'
  'facebook-client-id|FACEBOOK_CLIENT_ID|required'
  'facebook-client-secret|FACEBOOK_CLIENT_SECRET|required'
  'google-client-id|GOOGLE_CLIENT_ID|required'
  'google-client-secret|GOOGLE_CLIENT_SECRET|required'
  'jwt-access-expiration|JWT_ACCESS_EXPIRATION|required'
  'jwt-refresh-expiration|JWT_REFRESH_EXPIRATION|required'
  'jwt-secret|JWT_SECRET|required'
  'mail-host|MAIL_HOST|required'
  'mail-password|MAIL_PASSWORD|required'
  'mail-port|MAIL_PORT|optional'
  'mail-user|MAIL_USER|required'
  'mongo-database|MONGO_DATABASE|optional'
  'mongo_uri|MONGO_URI|required'
  'openai-api-key|OPENAI_API_KEY|required'
  'redirect-url|REDIRECT_URL|optional'
  'redis-host|REDIS_HOST|required'
  'redis_password|REDIS_PWD|required'
  'redis-port|REDIS_PORT|required'
  'stripe-cancel-url|STRIPE_CANCEL_URL|required'
  'stripe-secret-key|STRIPE_SECRET_KEY|required'
  'stripe-success-url|STRIPE_SUCCESS_URL|required'
  'stripe-webhook-secret|STRIPE_WEBHOOK_SECRET|required'
)

MONGO_SECRETS=(
  'password_root.txt|MONGO_PASSWORD_ROOT|required'
  'user_root.txt|MONGO_USER_ROOT|required'
  'mongo_app_user.txt|MONGO_APP_USER|required'
  'mongo_app_password.txt|MONGO_APP_PASSWORD|required'
)

DB_SECRETS=(
  'password.txt|DATASOURCE_PASSWORD|required'
)

REDIS_SECRETS=(
  'password.txt|REDIS_PWD|required'
)

# REDIS_PWD is transformed into a Redis configuration file, not copied as-is.
REDIS_CONFIG_SECRETS=(
  'redis.conf|REDIS_PWD|required'
)

validate_relative_path() {
  local path="$1"
  local part
  local -a parts=()

  [[ "$path" =~ ^[A-Za-z0-9._-]+(/[A-Za-z0-9._-]+)*$ ]] \
    || die "ruta relativa inválida en el mapeo: $path"

  IFS='/' read -r -a parts <<< "$path"
  for part in "${parts[@]}"; do
    [[ "$part" != '.' && "$part" != '..' ]] \
      || die "ruta relativa insegura en el mapeo: $path"
  done
}

validate_secret_value() {
  local env_name="$1"
  local value="$2"

  [[ -n "$value" ]] || die "la variable requerida está vacía: $env_name"

  case "$value" in
    *$'\n'*|*$'\r'*|*$'\t'*)
      die "la variable $env_name contiene caracteres de control no permitidos"
      ;;
  esac

  # -q prevents grep from printing any part of the secret.
  if LC_ALL=C grep -q '[[:cntrl:]]' <<< "$value"; then
    die "la variable $env_name contiene caracteres de control no permitidos"
  fi
}

validate_group() {
  local group="$1"
  local array_name="$2"
  local mapping secret_name env_name requirement extra value output_path
  local -n mappings="$array_name"

  for mapping in "${mappings[@]}"; do
    IFS='|' read -r secret_name env_name requirement extra <<< "$mapping"

    [[ -n "$secret_name" && -n "$env_name" && -n "$requirement" && -z "${extra:-}" ]] \
      || die "mapeo mal formado en el grupo $group"

    validate_relative_path "$secret_name"
    [[ "$env_name" =~ ^[A-Z][A-Z0-9_]*$ ]] \
      || die "nombre de variable Infisical inválido en el grupo $group"
    [[ "$requirement" == 'required' || "$requirement" == 'optional' ]] \
      || die "tipo de requisito inválido para $group/$secret_name"

    output_path="$group/$secret_name"
    [[ -z "${OUTPUT_PATHS[$output_path]+present}" ]] \
      || die "ruta de salida duplicada en los mapeos: $output_path"
    OUTPUT_PATHS["$output_path"]=1

    value=""
    if [[ -v "$env_name" ]]; then
      value="${!env_name}"
    fi

    if [[ "$requirement" == 'required' && -z "$value" ]]; then
      die "falta una variable requerida o está vacía: $env_name (grupo $group)"
    fi

    if [[ -n "$value" ]]; then
      validate_secret_value "$env_name" "$value"
    fi
  done
}

validate_identity() {
  local name="$1"
  local value="$2"
  [[ "$value" =~ ^[1-9][0-9]{0,9}$ ]] \
    || die "$name debe ser un UID/GID numérico mayor que cero"
}

redis_config_escape() {
  local value="$1"
  value="${value//\\/\\\\}"
  value="${value//\"/\\\"}"
  printf '%s' "$value"
}

write_group() {
  local group="$1"
  local array_name="$2"
  local mapping secret_name env_name requirement extra value target target_parent escaped
  local -n mappings="$array_name"

  for mapping in "${mappings[@]}"; do
    IFS='|' read -r secret_name env_name requirement extra <<< "$mapping"

    value=""
    if [[ -v "$env_name" ]]; then
      value="${!env_name}"
    fi

    if [[ -z "$value" ]]; then
      SKIPPED_OPTIONAL=$((SKIPPED_OPTIONAL + 1))
      log "se omite secreto opcional: $group/$secret_name ($env_name sin valor)"
      continue
    fi

    target="$SECRETS_ROOT/$group/$secret_name"
    target_parent="$(dirname -- "$target")"
    mkdir -p -- "$target_parent"

    if [[ "$group" == 'redis-config' && "$secret_name" == 'redis.conf' ]]; then
      escaped="$(redis_config_escape "$value")"
      {
        printf '# Generated file; do not edit.\n'
        printf 'appendonly yes\n'
        printf 'appendfsync everysec\n'
        printf 'dir /data\n'
        printf 'requirepass "%s"\n' "$escaped"
      } > "$target"
    else
      printf '%s' "$value" > "$target"
    fi

    GENERATED_FILES=$((GENERATED_FILES + 1))
    log "secreto generado: $group/$secret_name"
  done
}

# Runtime identities must match the non-root users configured inside each image.
APP_UID="${APP_UID:-10001}"
APP_GID="${APP_GID:-10001}"
DB_UID="${DB_UID:-999}"
DB_GID="${DB_GID:-999}"
MONGO_UID="${MONGO_UID:-999}"
MONGO_GID="${MONGO_GID:-999}"
REDIS_UID="${REDIS_UID:-999}"
REDIS_GID="${REDIS_GID:-999}"

for identity in APP_UID APP_GID DB_UID DB_GID MONGO_UID MONGO_GID REDIS_UID REDIS_GID; do
  validate_identity "$identity" "${!identity}"
done

# chown to arbitrary container UIDs/GIDs requires root. This works on local
# Linux hosts and GitHub-hosted Ubuntu runners when invoked through sudo.
(( EUID == 0 )) || die "ejecuta el script como root para asignar los UID/GID de los contenedores (por ejemplo: sudo -E ./prepare-secrets.sh)"

for command_name in dirname basename mkdir rm chmod chown find grep findmnt; do
  command -v "$command_name" >/dev/null 2>&1 \
    || die "no se encontró el comando requerido: $command_name"
done

# Resolve the parent physically, but reject a symlink at the secrets path itself.
SECRETS_ROOT_INPUT="${SECRETS_ROOT:-${SCRIPT_DIR}/secrets}"
[[ -n "$SECRETS_ROOT_INPUT" ]] || die "SECRETS_ROOT no puede estar vacío"
while [[ "$SECRETS_ROOT_INPUT" != '/' && "$SECRETS_ROOT_INPUT" == */ ]]; do
  SECRETS_ROOT_INPUT="${SECRETS_ROOT_INPUT%/}"
done
case "/${SECRETS_ROOT_INPUT}/" in
  */../*) die "SECRETS_ROOT no puede contener segmentos '..'" ;;
esac

case "$SECRETS_ROOT_INPUT" in
  /*) ;;
  *) SECRETS_ROOT_INPUT="$SCRIPT_DIR/$SECRETS_ROOT_INPUT" ;;
esac

SECRETS_PARENT_INPUT="$(dirname -- "$SECRETS_ROOT_INPUT")"
SECRETS_BASENAME="$(basename -- "$SECRETS_ROOT_INPUT")"
[[ "$SECRETS_BASENAME" =~ ^[A-Za-z0-9._-]+$ && "$SECRETS_BASENAME" != '.' && "$SECRETS_BASENAME" != '..' ]] \
  || die "el nombre de SECRETS_ROOT no es válido"

[[ -d "$SECRETS_PARENT_INPUT" ]] || die "el directorio padre de SECRETS_ROOT no existe: $SECRETS_PARENT_INPUT"
SECRETS_PARENT="$(cd -- "$SECRETS_PARENT_INPUT" && pwd -P)"
SECRETS_ROOT="$SECRETS_PARENT/$SECRETS_BASENAME"

[[ "$SECRETS_ROOT" != '/' && "$SECRETS_ROOT" != "$SCRIPT_DIR" ]] \
  || die "SECRETS_ROOT apunta a una ruta protegida"
case "$SCRIPT_DIR/" in
  "$SECRETS_ROOT/"*) die "SECRETS_ROOT no puede ser un directorio padre del proyecto" ;;
esac
[[ ! -L "$SECRETS_ROOT" ]] || die "SECRETS_ROOT no puede ser un enlace simbólico"

# Validate every mapping and input before deleting the current tree. This avoids
# destroying a working set when an Infisical variable is missing or malformed.
declare -A OUTPUT_PATHS=()
validate_group backend BACKEND_SECRETS
validate_group mongo MONGO_SECRETS
validate_group db DB_SECRETS
validate_group redis REDIS_SECRETS
validate_group redis-config REDIS_CONFIG_SECRETS

log "validación previa completada; se reemplazará el directorio de secretos"
log "ruta de destino: $SECRETS_ROOT"
log "nota: recrea los contenedores consumidores después de generar los archivos"

# Refuse to recursively delete a mount point or a directory containing mounts.
if [[ -e "$SECRETS_ROOT" ]]; then
  while IFS= read -r mounted_path; do
    case "$mounted_path" in
      "$SECRETS_ROOT"|"$SECRETS_ROOT"/*)
        die "SECRETS_ROOT contiene un punto de montaje; no se eliminará por seguridad"
        ;;
    esac
  done < <(findmnt -rn -o TARGET)
fi

# The requested strategy is a full rebuild: no hashes, releases, locks or
# comparisons against previous secret values.
REBUILD_STARTED=1
if [[ -e "$SECRETS_ROOT" ]]; then
  log "eliminando el directorio de secretos existente y todo su contenido"
  rm -rf -- "$SECRETS_ROOT" || die "no se pudo eliminar el directorio de secretos existente"
fi

mkdir -p -- "$SECRETS_ROOT/backend" \
           "$SECRETS_ROOT/mongo" \
           "$SECRETS_ROOT/db" \
           "$SECRETS_ROOT/redis" \
           "$SECRETS_ROOT/redis-config"
chown 0:0 "$SECRETS_ROOT"
chmod 0711 "$SECRETS_ROOT"

write_group backend BACKEND_SECRETS
write_group mongo MONGO_SECRETS
write_group db DB_SECRETS
write_group redis REDIS_SECRETS
write_group redis-config REDIS_CONFIG_SECRETS

# Restrict traversal to each service identity and make files group-readable.
# This also normalizes permissions on any nested relative paths in the mappings.
normalize_group_permissions() {
  local group="$1"
  local uid="$2"
  local gid="$3"
  local service_dir="$SECRETS_ROOT/$group"

  chown -R "$uid:$gid" "$service_dir"
  find "$service_dir" -type d -exec chmod 0750 {} +
  find "$service_dir" -type f -exec chmod 0640 {} +
}

normalize_group_permissions backend "$APP_UID" "$APP_GID"
normalize_group_permissions mongo "$MONGO_UID" "$MONGO_GID"
normalize_group_permissions db "$DB_UID" "$DB_GID"
normalize_group_permissions redis "$REDIS_UID" "$REDIS_GID"
normalize_group_permissions redis-config "$REDIS_UID" "$REDIS_GID"

BUILD_COMPLETE=1
log "generación completada: $GENERATED_FILES archivo(s), $SKIPPED_OPTIONAL secreto(s) opcional(es) omitido(s)"
log "directorios generados: backend, mongo, db, redis y redis-config"
log "propietarios: backend=$APP_UID:$APP_GID; mongo=$MONGO_UID:$MONGO_GID; db=$DB_UID:$DB_GID; redis/redis-config=$REDIS_UID:$REDIS_GID"
log "recuerda recrear todos los contenedores que montan estos archivos"