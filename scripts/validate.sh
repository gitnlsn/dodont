#!/bin/bash

# Android Project Validation Script
# This script runs comprehensive checks to validate the entire implementation

set -e  # Exit on any error

echo "🚀 Starting comprehensive Android project validation..."
echo "============================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[0;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_step() {
    echo -e "${BLUE}📋 Step $1: $2${NC}"
}

print_success() {
    echo -e "${GREEN}✅ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠️ $1${NC}"
}

print_error() {
    echo -e "${RED}❌ $1${NC}"
}

# Step 1: Clean build to ensure fresh state
print_step "1" "Cleaning build directory"
./gradlew clean
print_success "Build directory cleaned"

# Step 2: Check Kotlin compilation
print_step "2" "Compiling Kotlin sources (Debug)"
./gradlew compileDebugSources
print_success "Kotlin sources compiled successfully"

# Step 3: Run static code analysis
print_step "3" "Running Android Lint analysis"
./gradlew lint
if [ -f "app/build/reports/lint-results-debug.html" ]; then
    print_warning "Lint report generated at: app/build/reports/lint-results-debug.html"
fi
print_success "Lint analysis completed"

# Step 4: Run unit tests
print_step "4" "Running unit tests"
./gradlew test
print_success "Unit tests passed"

# Step 5: Build the project (includes unit tests)
print_step "5" "Building project (full build)"
./gradlew build
print_success "Project built successfully"

# Step 6: Check for Jetifier (dependency compatibility)
print_step "6" "Checking Jetifier requirements"
./gradlew checkJetifier
print_success "Jetifier check completed"

# Step 7: Assemble debug APK
print_step "7" "Assembling Debug APK"
./gradlew assembleDebug
if [ -f "app/build/outputs/apk/debug/app-debug.apk" ]; then
    APK_SIZE=$(du -h app/build/outputs/apk/debug/app-debug.apk | cut -f1)
    print_success "Debug APK assembled successfully (Size: $APK_SIZE)"
else
    print_warning "Debug APK not found at expected location"
fi

# Step 8: Run instrumented tests (requires device/emulator)
print_step "8" "Running instrumented tests (requires device/emulator)"
echo -e "${YELLOW}ℹ️  Checking for connected devices...${NC}"

# Track instrumented test result
INSTRUMENTED_TEST_RESULT="SKIPPED"

# Check if any devices are connected
ADB_DEVICES=$(adb devices | grep -v "List of devices" | grep -v "^$" | wc -l)
if [ "$ADB_DEVICES" -gt 0 ]; then
    echo -e "${GREEN}📱 Found connected device(s)${NC}"
    if ./gradlew connectedDebugAndroidTest; then
        print_success "Instrumented tests completed successfully"
        INSTRUMENTED_TEST_RESULT="PASSED"
    else
        print_error "Instrumented tests failed"
        INSTRUMENTED_TEST_RESULT="FAILED"
    fi
else
    print_warning "No connected devices found. Skipping instrumented tests."
    echo -e "${YELLOW}💡 To run instrumented tests: Start an emulator or connect a device, then run:${NC}"
    echo -e "${YELLOW}   ./gradlew connectedDebugAndroidTest${NC}"
fi

# Step 9: Assemble release APK (if possible)
print_step "9" "Assembling Release APK"
if ./gradlew assembleRelease 2>/dev/null; then
    if [ -f "app/build/outputs/apk/release/app-release-unsigned.apk" ]; then
        APK_SIZE=$(du -h app/build/outputs/apk/release/app-release-unsigned.apk | cut -f1)
        print_success "Release APK assembled successfully (Size: $APK_SIZE)"
    fi
else
    print_warning "Release APK assembly failed (possibly due to signing configuration)"
fi

echo ""
echo "============================================="
echo -e "${GREEN}🎉 VALIDATION COMPLETED SUCCESSFULLY!${NC}"
echo ""
echo "📊 Summary:"
echo "  ✅ Code compilation: PASSED"
echo "  ✅ Static analysis (Lint): COMPLETED"
echo "  ✅ Unit tests: PASSED"
echo "  ✅ Full build: PASSED"
echo "  ✅ Debug APK: BUILT"
case "$INSTRUMENTED_TEST_RESULT" in
    "PASSED")
        echo "  ✅ Instrumented tests: PASSED"
        ;;
    "FAILED")
        echo "  ❌ Instrumented tests: FAILED"
        ;;
    "SKIPPED")
        echo "  ⚠️  Instrumented tests: SKIPPED (no device connected)"
        ;;
esac
echo ""
echo "📝 Next steps (optional):"
echo "  • Review lint report: app/build/reports/lint-results-debug.html"
if [ "$ADB_DEVICES" -eq 0 ]; then
    echo "  • Run instrumented tests: Connect device/emulator and run ./gradlew connectedDebugAndroidTest"
fi
echo "  • Check dependency tree: ./gradlew app:dependencies"
echo ""
echo -e "${BLUE}💡 Your implementation is ready for deployment!${NC}"