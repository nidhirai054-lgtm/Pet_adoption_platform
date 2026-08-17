#!/bin/bash

echo "=== REMOVING ALL LOMBOK FROM ALL SERVICES ==="

# Remove Lombok from all pom.xml files
for service in pet-service adoption-service shelter-service auth-service service-registry api-gateway; do
    pom_file="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform/$service/pom.xml"
    if [ -f "$pom_file" ]; then
        echo "Removing Lombok from $service pom.xml..."
        # Create backup
        cp "$pom_file" "$pom_file.backup"
        # Remove Lombok dependency block
        sed -i '' '/<dependency>/,/<\/dependency>/{
            /<groupId>org\.projectlombok<\/groupId>/,/<\/dependency>/d
        }' "$pom_file"
    fi
done

# Remove Lombok from all .classpath files
for service in pet-service adoption-service shelter-service auth-service service-registry api-gateway; do
    classpath_file="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform/$service/.classpath"
    if [ -f "$classpath_file" ]; then
        echo "Removing Lombok from $service .classpath..."
        # Create backup
        cp "$classpath_file" "$classpath_file.backup"
        # Remove Lombok classpath entry
        sed -i '' '/lombok-1\.18\.38\.jar/d' "$classpath_file"
    fi
done

# Remove Lombok from Eclipse dropins
echo "Removing Lombok from Eclipse dropins..."
rm -f "/Applications/java-2025-122/Eclipse.app/Contents/Eclipse/dropins/lombok-1.18.38.jar"

# Remove Lombok from eclipse.ini
echo "Removing Lombok from eclipse.ini..."
eclipse_ini="/Applications/java-2025-122/Eclipse.app/Contents/Eclipse/eclipse.ini"
cp "$eclipse_ini" "$eclipse_ini.backup"
sed -i '' '/lombok/d' "$eclipse_ini"

# Clean all target directories
echo "Cleaning all target directories..."
find /Users/nidhi/Documents/MyProjects/Pet_adoption_platform -name "target" -type d -exec rm -rf {} + 2>/dev/null || true

echo "=== LOMBOK REMOVAL COMPLETE ==="
echo "Now restart Eclipse and refresh all projects!"