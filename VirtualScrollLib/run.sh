#!/bin/bash

gradle build

APP_JAR="app/build/libs/app.jar"
POSTGRES_JAR="postgresql-42.7.3.jar"
BCRYPT_JAR="jbcrypt-0.4.jar"

if [ ! -f "$APP_JAR" ]; then
    echo "Error: $APP_JAR not found. Run 'gradle build' first."
    exit 1
fi

if [ ! -f "$POSTGRES_JAR" ]; then
    echo "Downloading $POSTGRES_JAR..."
    curl -sL "https://repo1.maven.org/maven2/org/postgresql/postgresql/42.7.3/postgresql-42.7.3.jar" -o "$POSTGRES_JAR"
fi

if [ ! -f "$BCRYPT_JAR" ]; then
    echo "Downloading $BCRYPT_JAR..."
    curl -sL "https://repo1.maven.org/maven2/org/mindrot/jbcrypt/0.4/jbcrypt-0.4.jar" -o "$BCRYPT_JAR"
fi

java -cp "$APP_JAR:$POSTGRES_JAR:$BCRYPT_JAR" VirtualScrollLibrary.App