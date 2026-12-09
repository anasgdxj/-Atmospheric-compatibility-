# Official Android Release Signing

Application identity:
- Display name: تطابق الأجواء
- Application ID: `com.anasgdxj.vibematch`
- Developer: `anasgdxj`

## Signing key requirements

- Keep using the original release/upload keystore that belongs to this application identity.
- Do not generate a replacement keystore for an update to an already-published package.
- Never commit `.jks`, `.keystore`, passwords, or private signing material to Git.
- The Gradle release configuration expects the key alias `upload`.
- Supply `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` through the protected build environment.
- For GitHub Actions, store the keystore as a protected secret/file input and map its path and passwords to those Gradle environment variables. Restrict access to trusted release workflows.

## Package migration warning

The previous package ID was `com.aistudio.vibematch.qrxmzk`. The new ID `com.anasgdxj.vibematch` is a separate Android application identity. Android will not install it as an in-place update over the previous package. Users will install it separately unless a deliberate migration plan is implemented.

## Release versioning

The new package starts at `versionCode 1` and `versionName 1.0.0`. Every subsequent release for this package must increase `versionCode` and use the same signing identity.
