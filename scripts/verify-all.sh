#!/bin/bash

# verify-all.sh - Run quick verification tests across all lessons
# Usage: ./scripts/verify-all.sh [--skip-build] [--lesson NUMBER]

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

SKIP_BUILD=false
SPECIFIC_LESSON=""

# Parse arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        --skip-build)
            SKIP_BUILD=true
            shift
            ;;
        --lesson)
            SPECIFIC_LESSON="$2"
            shift 2
            ;;
        *)
            echo "Unknown option: $1"
            echo "Usage: $0 [--skip-build] [--lesson NUMBER]"
            exit 1
            ;;
    esac
done

echo "========================================="
echo "Micronaut Mastery Labs - Verification"
echo "========================================="
echo ""

TOTAL_LESSONS=0
PASSED_LESSONS=0
FAILED_LESSONS=0

# Function to verify a lesson
verify_lesson() {
    local lesson_dir=$1
    local lesson_name=$(basename "$lesson_dir")

    echo ""
    echo "Testing: $lesson_name"
    echo "-----------------------------------"

    if [ ! -d "$lesson_dir/example" ]; then
        echo -e "${YELLOW}⚠ No example directory found, skipping${NC}"
        return 0
    fi

    cd "$lesson_dir/example"

    # Check if pom.xml exists
    if [ ! -f "pom.xml" ]; then
        echo -e "${YELLOW}⚠ No pom.xml found, skipping${NC}"
        cd - > /dev/null
        return 0
    fi

    TOTAL_LESSONS=$((TOTAL_LESSONS + 1))

    # Build
    if [ "$SKIP_BUILD" = false ]; then
        echo "Building..."
        if ! ./mvnw -B -q clean compile > /dev/null 2>&1; then
            echo -e "${RED}✗ Build failed${NC}"
            FAILED_LESSONS=$((FAILED_LESSONS + 1))
            cd - > /dev/null
            return 1
        fi
        echo -e "${GREEN}✓ Build successful${NC}"
    fi

    # Run tests
    echo "Running tests..."
    if ./mvnw -B -q test -DskipTests=false > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Tests passed${NC}"
        PASSED_LESSONS=$((PASSED_LESSONS + 1))
    else
        echo -e "${RED}✗ Tests failed${NC}"
        FAILED_LESSONS=$((FAILED_LESSONS + 1))
        cd - > /dev/null
        return 1
    fi

    cd - > /dev/null
    return 0
}

# Main verification loop
if [ -n "$SPECIFIC_LESSON" ]; then
    # Verify specific lesson
    LESSON_DIR=$(find lessons -type d -name "${SPECIFIC_LESSON}-*" | head -1)
    if [ -z "$LESSON_DIR" ]; then
        echo -e "${RED}Error: Lesson $SPECIFIC_LESSON not found${NC}"
        exit 1
    fi
    verify_lesson "$LESSON_DIR"
else
    # Verify all lessons
    for lesson_dir in lessons/*/; do
        if [ -d "$lesson_dir" ]; then
            verify_lesson "$lesson_dir"
        fi
    done
fi

# Summary
echo ""
echo "========================================="
echo "Verification Summary"
echo "========================================="
echo "Total lessons tested: $TOTAL_LESSONS"
echo -e "${GREEN}Passed: $PASSED_LESSONS${NC}"
if [ $FAILED_LESSONS -gt 0 ]; then
    echo -e "${RED}Failed: $FAILED_LESSONS${NC}"
else
    echo -e "${GREEN}Failed: 0${NC}"
fi
echo ""

if [ $FAILED_LESSONS -gt 0 ]; then
    echo -e "${RED}Some lessons failed verification${NC}"
    exit 1
else
    echo -e "${GREEN}All lessons passed verification!${NC}"
    exit 0
fi
