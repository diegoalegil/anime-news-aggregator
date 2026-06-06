# Releasing

anime-feed-parser publishes to the Maven Central Portal via GitHub Actions when a
`v*` tag is pushed. Artifacts are staged (`autoPublish=false`); you publish the
deployment manually from the Portal after reviewing it.

## One-time setup

The GPG key and Central Portal namespace (`io.github.diegoalegil`) are already
verified from the Tsunagi project and can be reused. The only setup step is to
copy four secrets into this repository (Settings → Secrets and variables →
Actions → New repository secret):

- `CENTRAL_USERNAME` — Central Portal token username (Account → Generate User Token)
- `CENTRAL_PASSWORD` — Central Portal token password
- `GPG_PRIVATE_KEY` — ASCII-armored GPG private key used to sign the artifacts
- `GPG_PASSPHRASE` — passphrase for that key

## Cutting a release

1. Make sure `pom.xml` has the release version (e.g. `1.0.0`, no `-SNAPSHOT`) and
   `CHANGELOG.md` has a dated section for it.
2. Tag and push:
   ```
   git tag v1.0.0
   git push origin v1.0.0
   ```
3. The `Release` workflow runs the full test suite on the tagged state and, if
   green, deploys the signed jar + sources + javadoc to the Portal **staged**.
4. Open https://central.sonatype.com/publishing/deployments, review the
   `io.github.diegoalegil:anime-feed-parser` deployment and press **Publish**. It
   appears on Central a few minutes later.

## After a release

Bump `pom.xml` to the next development version and add a new `[Unreleased]`
heading in `CHANGELOG.md`.

## Manual release (fallback)

```
mvn -B -Prelease deploy
```

Requires a local GPG key and a `~/.m2/settings.xml` server entry with id
`central` holding your Portal token.
