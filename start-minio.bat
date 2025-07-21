@echo off
docker ps -q --filter "name=minio" | findstr . > nul
IF %ERRORLEVEL%==0 (
    echo ✅ MinIO is already running.
) ELSE (
    echo 🚀 Starting MinIO...
    docker-compose -f docker-compose.yml up -d minio
)
