#!/bin/bash

echo "🔧 Fixing Eclipse Red Cross Issues..."

# Navigate to project root
cd /Users/nidhi/Documents/MyProjects/Pet_adoption_platform

echo "✅ Step 1: Clean and compile all projects"
mvn clean compile -q

echo "✅ Step 2: All Eclipse configuration files have been created"
echo "   - .project files with Spring Boot and Maven natures"
echo "   - .classpath files with correct JRE configuration"
echo "   - .settings directories with proper preferences"

echo "🎯 Final Eclipse Steps:"
echo "1. In Eclipse: File → Import → Existing Projects into Workspace"
echo "2. Browse to: /Users/nidhi/Documents/MyProjects/Pet_adoption_platform"
echo "3. Select all 6 services (pet-service, shelter-service, etc.)"
echo "4. Click Finish"
echo "5. Right-click each project → Refresh (F5)"
echo "6. Project → Clean → Clean all projects"
echo "7. Wait for auto-build to complete"

echo "✅ Red crosses should now be replaced with green checkmarks and Spring Boot icons!"
echo "📋 If issues persist, check Eclipse Problems view for specific errors"