#!/bin/bash

echo "=== Lombok Eclipse Configuration Test ==="

# Check if Lombok is in eclipse.ini
echo "1. Checking eclipse.ini for Lombok..."
if grep -q "lombok" "/Applications/java-2025-122/Eclipse.app/Contents/Eclipse/eclipse.ini"; then
    echo "✅ Lombok found in eclipse.ini"
else
    echo "❌ Lombok NOT found in eclipse.ini"
fi

# Check if Lombok is in dropins
echo "2. Checking dropins folder..."
if [ -f "/Applications/java-2025-122/Eclipse.app/Contents/Eclipse/dropins/lombok-1.18.38.jar" ]; then
    echo "✅ Lombok jar found in dropins"
else
    echo "❌ Lombok jar NOT found in dropins"
fi

# Check if Lombok is in classpath files
echo "3. Checking .classpath files..."
for service in pet-service adoption-service shelter-service auth-service; do
    if grep -q "lombok" "/Users/nidhi/Documents/MyProjects/Pet_adoption_platform/$service/.classpath"; then
        echo "✅ $service: Lombok in classpath"
    else
        echo "❌ $service: Lombok NOT in classpath"
    fi
done

# Check annotation processing settings
echo "4. Checking annotation processing..."
for service in pet-service adoption-service shelter-service auth-service; do
    apt_file="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform/$service/.settings/org.eclipse.jdt.apt.core.prefs"
    if [ -f "$apt_file" ] && grep -q "org.eclipse.jdt.apt.aptEnabled=true" "$apt_file"; then
        echo "✅ $service: APT enabled"
    else
        echo "❌ $service: APT not properly configured"
    fi
done

echo "=== Test Complete ==="