#!/bin/bash

echo "🔧 COMPREHENSIVE ECLIPSE RED CROSS FIX"
echo "======================================"

cd /Users/nidhi/Documents/MyProjects/Pet_adoption_platform

echo "✅ Step 1: Clean Maven cache and rebuild"
mvn clean install -DskipTests -q

echo "✅ Step 2: Force dependency resolution"
mvn dependency:resolve dependency:sources -q

echo "✅ Step 3: Enable annotation processing for all projects"
for service in pet-service shelter-service auth-service adoption-service api-gateway service-registry; do
  if [ -d "$service" ]; then
    echo "   Configuring $service..."
    
    # Update .factorypath for Lombok
    cat > "$service/.factorypath" << 'EOF'
<factorypath>
    <factorypathentry kind="VARJAR" id="M2_REPO/org/projectlombok/lombok/1.18.38/lombok-1.18.38.jar" enabled="true" runInBatchMode="false"/>
</factorypath>
EOF

    # Ensure APT is enabled
    mkdir -p "$service/.settings"
    cat > "$service/.settings/org.eclipse.jdt.apt.core.prefs" << 'EOF'
eclipse.preferences.version=1
org.eclipse.jdt.apt.aptEnabled=true
org.eclipse.jdt.apt.genSrcDir=target/generated-sources/annotations
org.eclipse.jdt.apt.genTestSrcDir=target/generated-test-sources/test-annotations
EOF

    # Update JDT core settings
    cat > "$service/.settings/org.eclipse.jdt.core.prefs" << 'EOF'
eclipse.preferences.version=1
org.eclipse.jdt.core.compiler.codegen.methodParameters=generate
org.eclipse.jdt.core.compiler.codegen.targetPlatform=21
org.eclipse.jdt.core.compiler.compliance=21
org.eclipse.jdt.core.compiler.problem.enablePreviewFeatures=disabled
org.eclipse.jdt.core.compiler.problem.forbiddenReference=warning
org.eclipse.jdt.core.compiler.problem.reportPreviewFeatures=ignore
org.eclipse.jdt.core.compiler.processAnnotations=enabled
org.eclipse.jdt.core.compiler.release=enabled
org.eclipse.jdt.core.compiler.source=21
EOF

  fi
done

echo "✅ Step 4: Create annotation processing directories"
for service in pet-service shelter-service auth-service adoption-service api-gateway service-registry; do
  if [ -d "$service" ]; then
    mkdir -p "$service/target/generated-sources/annotations"
    mkdir -p "$service/target/generated-test-sources/test-annotations"
  fi
done

echo ""
echo "🎯 FINAL ECLIPSE STEPS:"
echo "======================"
echo "1. CLOSE Eclipse completely"
echo "2. REOPEN Eclipse"
echo "3. Delete all projects from workspace (keep files on disk)"
echo "4. File → Import → Existing Maven Projects"
echo "5. Browse to: /Users/nidhi/Documents/MyProjects/Pet_adoption_platform"
echo "6. Select ALL 6 services and click Finish"
echo "7. Wait for Maven import to complete"
echo "8. Project → Clean → Clean all projects"
echo "9. Wait for auto-build to finish"
echo ""
echo "✅ This should resolve all 1969 errors!"
echo "📝 If errors persist, check Problems view for specific issues"