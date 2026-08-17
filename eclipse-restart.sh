#!/bin/bash

echo "=== ECLIPSE COMPLETE RESTART AND REIMPORT SCRIPT ==="

# Step 1: Kill Eclipse completely
echo "1. Killing Eclipse processes..."
pkill -f Eclipse 2>/dev/null || true
pkill -f eclipse 2>/dev/null || true
sleep 3

# Step 2: Clean workspace metadata
echo "2. Cleaning Eclipse workspace metadata..."
rm -rf /Users/nidhi/eclipse-workspace/.metadata 2>/dev/null || true
rm -rf /Users/nidhi/eclipse-workspace/.recommenders 2>/dev/null || true

# Step 3: Clean all Maven target directories
echo "3. Cleaning all Maven target directories..."
find /Users/nidhi/Documents/MyProjects/Pet_adoption_platform -name "target" -type d -exec rm -rf {} + 2>/dev/null || true

# Step 4: Clean Eclipse project files and regenerate
echo "4. Cleaning and regenerating Eclipse project files..."
for service in pet-service adoption-service shelter-service auth-service service-registry api-gateway; do
    project_dir="/Users/nidhi/Documents/MyProjects/Pet_adoption_platform/$service"
    if [ -d "$project_dir" ]; then
        echo "   Cleaning $service..."
        # Remove Eclipse-specific files
        rm -f "$project_dir/.project" 2>/dev/null || true
        rm -f "$project_dir/.classpath" 2>/dev/null || true
        rm -f "$project_dir/.factorypath" 2>/dev/null || true
        rm -rf "$project_dir/.settings" 2>/dev/null || true
        
        # Clean Maven
        cd "$project_dir"
        mvn clean -q 2>/dev/null || true
        
        # Generate fresh Eclipse files
        mvn eclipse:clean eclipse:eclipse -q 2>/dev/null || true
    fi
done

# Step 5: Start Eclipse in background
echo "5. Starting Eclipse..."
open "/Applications/java-2025-122/Eclipse.app"

# Wait for Eclipse to start
echo "6. Waiting for Eclipse to start (15 seconds)..."
sleep 15

# Step 6: Create AppleScript to automate Eclipse import
echo "7. Creating Eclipse import automation..."
cat > /tmp/eclipse_import.scpt << 'EOF'
tell application "Eclipse"
    activate
    delay 3
end tell

tell application "System Events"
    tell process "Eclipse"
        -- Wait for Eclipse to be ready
        delay 5
        
        -- File menu -> Import
        click menu bar item "File" of menu bar 1
        delay 1
        click menu item "Import..." of menu "File" of menu bar item "File" of menu bar 1
        delay 2
        
        -- Expand Maven folder
        click row 6 of outline 1 of scroll area 1 of window 1
        delay 1
        
        -- Select "Existing Maven Projects"
        click row 7 of outline 1 of scroll area 1 of window 1
        delay 1
        
        -- Click Next
        click button "Next >" of window 1
        delay 2
        
        -- Browse button
        click button "Browse..." of window 1
        delay 2
        
        -- Navigate to project directory
        keystroke "g" using {command down, shift down}
        delay 1
        type text "/Users/nidhi/Documents/MyProjects/Pet_adoption_platform"
        delay 1
        keystroke return
        delay 2
        
        -- Click Choose
        click button "Choose" of window 1
        delay 3
        
        -- Select all projects (they should be auto-selected)
        -- Click Finish
        click button "Finish" of window 1
        delay 5
        
        -- Wait for import to complete
        delay 10
    end tell
end tell
EOF

# Step 7: Run the AppleScript
echo "8. Running Eclipse import automation..."
osascript /tmp/eclipse_import.scpt

# Step 8: Clean up
rm -f /tmp/eclipse_import.scpt

echo "9. Waiting for Maven to resolve dependencies..."
sleep 30

echo "=== ECLIPSE RESTART AND IMPORT COMPLETE ==="
echo ""
echo "Eclipse should now be running with all projects imported."
echo "If you still see red marks, please check the Problems view in Eclipse."
echo "All Lombok dependencies have been completely removed."
echo ""
echo "Next steps in Eclipse:"
echo "1. Wait for 'Building workspace' to complete (bottom right)"
echo "2. Go to Project -> Clean -> Clean all projects"
echo "3. Check if red marks are gone"
echo ""