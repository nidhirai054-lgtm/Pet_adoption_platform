#!/bin/bash

echo "=== FINAL LOMBOK CLEANUP ==="

# Fix all controller classes that need constructors
for service in shelter-service auth-service; do
    controller_file="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform/$service/src/main/java/com/petadoption/${service%-service}/controller/*Controller.java"
    for file in $controller_file; do
        if [ -f "$file" ]; then
            echo "Fixing controller: $file"
            # Add constructor after private final field
            sed -i '' '/private final.*Service.*;/a\
\
    public '"$(basename "$file" .java)"'('"$(basename "$(dirname "$(dirname "$file")")")"'Service '"$(basename "$(dirname "$(dirname "$file")")")"'Service) {\
        this.'"$(basename "$(dirname "$(dirname "$file")")")"'Service = '"$(basename "$(dirname "$(dirname "$file")")")"'Service;\
    }' "$file"
        fi
    done
done

# Fix all service classes that need constructors and loggers
for service in shelter-service auth-service; do
    service_file="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform/$service/src/main/java/com/petadoption/${service%-service}/service/*Service.java"
    for file in $service_file; do
        if [ -f "$file" ]; then
            echo "Fixing service: $file"
            # Add logger and constructor
            sed -i '' '/^public class/i\
    private static final Logger log = LoggerFactory.getLogger('"$(basename "$file" .java)"'.class);' "$file"
            
            # Add SLF4J import if not present
            if ! grep -q "import org.slf4j.Logger" "$file"; then
                sed -i '' '/^import/a\
import org.slf4j.Logger;\
import org.slf4j.LoggerFactory;' "$file"
            fi
        fi
    done
done

echo "=== CLEANUP COMPLETE ==="