#!/usr/bin/env bash

set -Eeuo pipefail
set +x
umask 077

log() {
    printf '[mongo-init] %s\n' "$*"
}

die() {
    printf '[mongo-init] ERROR: %s\n' "$*" >&2
    exit 1
}

read_secret() {
    local file="$1"
    local name="$2"
    local value

    [[ -f "$file" && -r "$file" ]] \
        || die "No se puede acceder al secreto: $name"

    value="$(<"$file")"

    [[ -n "$value" ]] \
        || die "El secreto está vacío: $name"

    printf '%s' "$value"
}

# Application credentials
APP_USER="$(read_secret \
    /run/mongo-secrets/app/username APP_USER)"

APP_PASSWORD="$(read_secret \
    /run/mongo-secrets/app/password APP_PASSWORD)"

# MongoDB root credentials
MONGO_ROOT_USER="$(read_secret \
    /run/mongo-secrets/root/username MONGO_ROOT_USER)"

MONGO_ROOT_PASSWORD="$(read_secret \
    /run/mongo-secrets/root/password MONGO_ROOT_PASSWORD)"

APP_DATABASE="utilities_db"

[[ "$APP_USER" != "$MONGO_ROOT_USER" ]] \
    || die "User cannot be the root user."

export APP_USER
export APP_PASSWORD
export MONGO_ROOT_USER
export MONGO_ROOT_PASSWORD
export APP_DATABASE

log "Starting user configuration."

mongosh \
    --host 127.0.0.1 \
    --port 27017 \
    --quiet \
    --eval '
        const adminDb = db.getSiblingDB("admin");

        const authenticated = adminDb.auth(
            process.env.MONGO_ROOT_USER,
            process.env.MONGO_ROOT_PASSWORD
        );

        if (!authenticated || authenticated.ok !== 1) {
            throw new Error("MongoDB root authentication failed");
        }

        const appUser = process.env.APP_USER;
        const appPassword = process.env.APP_PASSWORD;
        const appDatabase = process.env.APP_DATABASE;

        if (!appUser || !appPassword || !appDatabase) {
            throw new Error("Application configuration is incomplete");
        }

        const roles = [
            {
                role: "readWrite",
                db: appDatabase
            }
        ];

        if (!adminDb.getUser(appUser)) {
            adminDb.createUser({
                user: appUser,
                pwd: appPassword,
                roles: roles
            });

            print("Application user created successfully");
        } else {
            adminDb.updateUser(appUser, {
                pwd: appPassword,
                roles: roles
            });

            print("Application user updated successfully");
        }
    '

log "Configuración de usuario completada"
