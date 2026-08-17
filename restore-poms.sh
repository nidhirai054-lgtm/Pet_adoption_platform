#!/bin/bash

echo "=== RESTORING ALL POM.XML FILES ==="

# Try to restore from git first
cd /Users/nidhi/Documents/MyProjects/Pet_adoption_platform

if [ -d ".git" ]; then
    echo "Restoring pom.xml files from git..."
    git checkout HEAD -- */pom.xml 2>/dev/null || echo "Git restore failed, will recreate manually"
fi

# Test if Maven can read the pom files now
echo "Testing Maven pom.xml files..."
for service in pet-service adoption-service shelter-service auth-service service-registry api-gateway; do
    cd "/Users/nidhi/Documents/MyProjects/Pet_adoption_platform/$service"
    if mvn validate -q 2>/dev/null; then
        echo "✅ $service pom.xml is valid"
    else
        echo "❌ $service pom.xml needs manual fix"
    fi
done

echo "=== POM.XML RESTORATION COMPLETE ==="