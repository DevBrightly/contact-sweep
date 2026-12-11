#!/usr/bin/env bash
set -euo pipefail

REPO_SLUG="DevBrightly/contact-sweep"
KEYSTORE_PATH="${HOME}/.android/contact-sweep-release.jks"
KEY_ALIAS="contactsweep"
KEYTOOL="/opt/android-studio/jbr/bin/keytool"
TAG="${1:-v1.0.0}"

if ! command -v gh >/dev/null 2>&1; then
  echo "Error: GitHub CLI (gh) is required." >&2
  exit 1
fi

if [[ ! -x "$KEYTOOL" ]]; then
  KEYTOOL="$(command -v keytool || true)"
  if [[ -z "$KEYTOOL" ]]; then
    echo "Error: keytool not found. Install JDK or Android Studio first." >&2
    exit 1
  fi
fi

mkdir -p "$(dirname "$KEYSTORE_PATH")"

echo "=== Contact Sweep Release Setup ($REPO_SLUG) ==="
echo "Keystore path: $KEYSTORE_PATH"
echo "Release tag:   $TAG"
echo

read -rsp "Enter keystore password (min 6 chars): " KEYSTORE_PW
echo
if [[ ${#KEYSTORE_PW} -lt 6 ]]; then
  echo "Error: Password must be at least 6 characters." >&2
  exit 1
fi

if [[ ! -f "$KEYSTORE_PATH" ]]; then
  read -rsp "Confirm keystore password: " KEYSTORE_PW_CONFIRM
  echo
  if [[ "$KEYSTORE_PW" != "$KEYSTORE_PW_CONFIRM" ]]; then
    echo "Error: Passwords do not match." >&2
    exit 1
  fi

  echo "Generating release keystore..."
  export KEYSTORE_PW
  "$KEYTOOL" -genkeypair -v \
    -keystore "$KEYSTORE_PATH" \
    -alias "$KEY_ALIAS" \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -storepass:env KEYSTORE_PW \
    -keypass:env KEYSTORE_PW \
    -dname "CN=DevBrightly, OU=Mobile, O=DevBrightly, C=NG"
  echo "Keystore saved to $KEYSTORE_PATH (back this up safely!)."
else
  echo "Using existing keystore at $KEYSTORE_PATH (verifying password)..."
  export KEYSTORE_PW
  if ! "$KEYTOOL" -list -keystore "$KEYSTORE_PATH" -alias "$KEY_ALIAS" -storepass:env KEYSTORE_PW >/dev/null 2>&1; then
    echo "Error: Incorrect password for existing keystore (or alias '$KEY_ALIAS' missing)." >&2
    exit 1
  fi
fi

echo "Uploading GitHub Actions signing secrets to $REPO_SLUG..."
base64 -w 0 "$KEYSTORE_PATH" | gh secret set ANDROID_KEYSTORE_BASE64 -R "$REPO_SLUG"
printf '%s' "$KEY_ALIAS" | gh secret set ANDROID_KEY_ALIAS -R "$REPO_SLUG"
printf '%s' "$KEYSTORE_PW" | gh secret set ANDROID_KEYSTORE_PASSWORD -R "$REPO_SLUG"
printf '%s' "$KEYSTORE_PW" | gh secret set ANDROID_KEY_PASSWORD -R "$REPO_SLUG"
unset KEYSTORE_PW KEYSTORE_PW_CONFIRM

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$REPO_ROOT"

if [[ -n "$(git status --porcelain)" ]]; then
  echo "Committing and pushing release workflow & README updates..."
  git add -A
  git commit -m "chore: add GitHub Releases pipeline, signing config, and download badges"
  git push origin main
fi

if git rev-parse "$TAG" >/dev/null 2>&1; then
  echo "Tag $TAG already exists locally; pushing to origin..."
else
  echo "Creating annotated tag $TAG..."
  git tag -a "$TAG" -m "Release $TAG"
fi

git push origin "$TAG"

echo
echo "Done! GitHub Actions is building & publishing $TAG now."
echo "Watch progress: gh run watch -R $REPO_SLUG"
echo "Releases page:  https://github.com/$REPO_SLUG/releases"
