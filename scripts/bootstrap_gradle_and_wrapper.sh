#!/usr/bin/env bash
set -euo pipefail

# bootstrap_gradle_and_wrapper.sh
# Purpose: Ensure a system Gradle exists (install via Homebrew or SDKMAN if possible),
# then generate a Gradle wrapper for this project (Gradle 8.5) and make ./gradlew executable.
# Run this from the project root: ./scripts/bootstrap_gradle_and_wrapper.sh

PROJECT_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$PROJECT_ROOT"

echo "Project root: $PROJECT_ROOT"

# Helper: check command
has_cmd() { command -v "$1" >/dev/null 2>&1; }

# 1) Ensure Gradle (system) exists
if has_cmd gradle; then
  echo "Found system 'gradle' at: $(command -v gradle)"
  gradle --version | sed -n '1,5p'
else
  echo "No system 'gradle' found. Attempting to install..."

  if has_cmd brew; then
    echo "Homebrew found: installing gradle via brew..."
    brew install gradle
  else
    echo "Homebrew not found. Trying SDKMAN (non-interactive install)..."
    if ! has_cmd curl; then
      echo "curl is required to install SDKMAN. Please install Homebrew or curl and re-run this script." >&2
      exit 1
    fi
    # Attempt to install SDKMAN non-interactively
    curl -s "https://get.sdkman.io" | bash || true
    # source sdkman if available
    if [ -s "$HOME/.sdkman/bin/sdkman-init.sh" ]; then
      # shellcheck source=/dev/null
      source "$HOME/.sdkman/bin/sdkman-init.sh"
      sdk install gradle 8.5 || true
    else
      echo "SDKMAN installation not detected. Please install Homebrew or SDKMAN manually and re-run." >&2
      exit 1
    fi
  fi
fi

# Verify gradle is now available
if ! has_cmd gradle; then
  echo "gradle is still unavailable. Please install Gradle (e.g. brew install gradle) and re-run." >&2
  exit 1
fi

echo "Using Gradle: $(command -v gradle)"
gradle --version | sed -n '1,10p'

# 2) Generate Gradle wrapper for version 8.5 (bin distribution)
echo "Generating Gradle wrapper (8.5)..."
gradle wrapper --gradle-version 8.5 --distribution-type bin

# 3) Ensure wrapper script is present and executable
if [ -f ./gradlew ]; then
  chmod +x ./gradlew
  echo "Created ./gradlew and set executable permissions."
  echo "./gradlew --version output:"
  ./gradlew --version | sed -n '1,20p'
else
  echo "Failed to create ./gradlew. Please check wrapper generation output." >&2
  exit 1
fi

# 4) Quick test: attempt a tiny task to validate (list projects)
echo "Running './gradlew projects' (this will not build, just list projects)..."
./gradlew projects --no-daemon || true

echo "Bootstrap complete. If you still see 'Unsupported class file major version 65', ensure 'org.gradle.java.home' in gradle.properties points to a JDK <= 19 (e.g. Java 17)."

exit 0

