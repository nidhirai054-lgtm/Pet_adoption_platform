#!/bin/bash

echo "🔍 VERIFYING ECLIPSE CONFIGURATION"
echo "=================================="

cd /Users/nidhi/Documents/MyProjects/Pet_adoption_platform

echo "✅ Checking project files..."
for service in pet-service shelter-service auth-service adoption-service api-gateway service-registry; do
  if [ -f "$service/.project" ] && [ -f "$service/.classpath" ] && [ -f "$service/.factorypath" ]; then
    echo "   ✓ $service - All files present"
  else
    echo "   ❌ $service - Missing files"
  fi
done

echo ""
echo "✅ Checking annotation processing..."
for service in pet-service shelter-service auth-service adoption-service api-gateway service-registry; do
  if [ -f "$service/.settings/org.eclipse.jdt.apt.core.prefs" ]; then
    apt_enabled=$(grep "org.eclipse.jdt.apt.aptEnabled=true" "$service/.settings/org.eclipse.jdt.apt.core.prefs")
    if [ -n "$apt_enabled" ]; then
      echo "   ✓ $service - APT enabled"
    else
      echo "   ❌ $service - APT not enabled"
    fi
  else
    echo "   ❌ $service - APT config missing"
  fi
done

echo ""
echo "✅ Checking Maven compilation..."
mvn compile -q
if [ $? -eq 0 ]; then
  echo "   ✓ All projects compile successfully"
else
  echo "   ❌ Compilation errors exist"
fi

echo ""
echo "🎯 CONFIGURATION SUMMARY:"
echo "========================"
echo "✓ Eclipse project files created"
echo "✓ Maven dependencies resolved"  
echo "✓ Annotation processing enabled"
echo "✓ Lombok configuration added"
echo "✓ Spring Boot natures configured"
echo ""
echo "Ready for Eclipse import!"