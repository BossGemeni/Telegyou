# Android release signing security

## Current incident

The repository previously tracked `TMessagesProj/config/release.keystore`, and its Gradle signing passwords were stored in `gradle.properties`. Treat that signing key as exposed. Removing the file from the current branch does **not** remove it from Git history or from existing clones.

Do not assume that changing the keystore password makes the old key safe. Anyone who obtained the keystore can retain a copy.

## Build configuration

Debug builds use the Android Gradle Plugin's standard debug signing key. Release and standalone variants require these values to be supplied outside source control:

- `RELEASE_STORE_FILE`: path to the keystore on the build machine
- `RELEASE_STORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

Supply them as protected CI secrets/environment variables or local untracked Gradle properties. Never commit the keystore or its passwords.

For GitHub Actions, store the keystore bytes as a base64-encoded Actions secret named `RELEASE_KEYSTORE_BASE64`, and store the three passwords/alias as Actions secrets. Before a release build, materialize the file on the runner:

```yaml
- name: Prepare release signing key
  env:
    RELEASE_KEYSTORE_BASE64: ${{ secrets.RELEASE_KEYSTORE_BASE64 }}
  run: |
    test -n "$RELEASE_KEYSTORE_BASE64"
    printf '%s' "$RELEASE_KEYSTORE_BASE64" | base64 --decode > "$RUNNER_TEMP/telegyou-release.keystore"
    chmod 600 "$RUNNER_TEMP/telegyou-release.keystore"
    echo "RELEASE_STORE_FILE=$RUNNER_TEMP/telegyou-release.keystore" >> "$GITHUB_ENV"
```

Also expose `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, and `RELEASE_KEY_PASSWORD` to the release job from GitHub Actions secrets. The current build workflows produce debug APKs; do not add release signing secrets to jobs that do not publish release artifacts.

## Rotation and existing installations

Do not generate and switch to a new signing identity blindly. First identify how each package is distributed and compare the certificate on the published APK with the certificate registered by the distribution channel.

- If Google Play App Signing is enabled, review the supported upload-key reset/rotation process in Play Console.
- If APKs are distributed directly, a different signing certificate generally cannot update existing installations. Plan a migration that preserves the installed app's update path; a new application ID may be necessary.
- Keep a protected backup of the existing keystore until the migration plan is confirmed. It is compromised for security purposes, but may still be required to sign compatible updates during a controlled transition.

Deleting this file from the latest commit does not erase historical copies. History rewriting can reduce casual exposure but cannot revoke copies already fetched; coordinate any history rewrite with contributors and automation.
