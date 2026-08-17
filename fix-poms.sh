#!/bin/bash

echo "=== FIXING CORRUPTED POM.XML FILES ==="

# Fix all pom.xml files by removing duplicate dependency tags
for service in pet-service adoption-service shelter-service auth-service api-gateway; do
    pom_file="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform/$service/pom.xml"
    if [ -f "$pom_file" ]; then
        echo "Fixing $service pom.xml..."
        
        # Remove lines that are just "<dependency>" without closing tag
        sed -i '' '/^[[:space:]]*<dependency>[[:space:]]*$/d' "$pom_file"
        
        # Remove duplicate dependency opening tags
        sed -i '' 's/<dependency>[[:space:]]*<dependency>/<dependency>/g' "$pom_file"
        
        # Validate XML
        if xmllint --noout "$pom_file" 2>/dev/null; then
            echo "✅ $service pom.xml is valid"
        else
            echo "❌ $service pom.xml still has issues"
        fi
    fi
done

echo "=== POM.XML FIXES COMPLETE ==="