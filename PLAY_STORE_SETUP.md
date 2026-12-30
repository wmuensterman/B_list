# Play Store Automated Publishing Setup (Workload Identity Federation)

This guide walks you through setting up automated Play Store publishing on every push to main using **Workload Identity Federation** (WIF) for secure, keyless authentication.

## Overview: How Workload Identity Federation Works

Instead of storing a long-lived service account key:
1. **GitHub issues an OIDC token** to your workflow (automatic)
2. **Google Cloud exchanges it** for temporary credentials (~1 hour)
3. **Your workflow authenticates** without storing any secrets
4. **Credentials auto-expire** — much more secure

---

## Step 1: Create a Google Cloud Workload Identity Pool

This is the trust relationship between GitHub and Google Cloud.

1. Go to [Google Cloud Console](https://console.cloud.google.com)
2. Select or create your project
3. Go to **IAM & Admin > Workload Identity Federation**
4. Click **Create Pool**
   - **Display name**: `github-pool`
   - **Pool ID**: `github-pool`
   - **Disable managed identity**: Leave unchecked
5. Click **Create**
6. Click on your pool to open it
7. **Copy the pool ID** (you'll need this later) — it looks like: `github-pool`

## Step 2: Create a Workload Identity Provider

This configures GitHub as a trusted provider.

1. Inside your pool, click **Create Provider**
2. Select **OpenID Connect (OIDC)** as the provider type
3. Click **Continue**
4. Fill in:
   - **Display name**: `github-provider`
   - **Provider ID**: `github-provider`
   - **Issuer URL**: `https://token.actions.githubusercontent.com`
5. Click **Continue**
6. Under **Attribute mappings**, select **Use default mappings** (it auto-fills)
7. Click **Create**
8. **Copy the full provider resource name** — it's shown after creation and looks like:
   ```
   projects/YOUR_PROJECT_ID/locations/global/workloadIdentityPools/github-pool/providers/github-provider
   ```

## Step 3: Create a Service Account (or use existing)

This account needs Play Store permissions.

1. Go to **IAM & Admin > Service Accounts**
2. Click **Create Service Account**
   - **Service account name**: `github-play-publisher`
   - Click **Create and Continue**
3. Skip the optional steps and click **Done**
4. **Copy the service account email** (you'll need this) — looks like:
   ```
   github-play-publisher@YOUR_PROJECT_ID.iam.gserviceaccount.com
   ```

## Step 4: Grant the Service Account Play Store Access

1. Go to [Google Play Console](https://play.google.com/console)
2. Select your app
3. Go to **Settings > Users and permissions**
4. Click **Invite new user**
5. Paste the service account email (from Step 3)
6. Assign the **Release Manager** role (or Admin if Release Manager doesn't exist)
7. Accept the permissions

## Step 5: Set Up Workload Identity Bindings

This allows GitHub to impersonate the service account.

1. Go back to [Google Cloud Console](https://console.cloud.google.com)
2. Go to **IAM & Admin > IAM** (the main IAM page)
3. Click **Grant Access**
4. Under **New principals**, paste:
   ```
   principalSet://iam.googleapis.com/projects/YOUR_PROJECT_ID/locations/global/workloadIdentityPools/github-pool/attribute.repository_owner/YOUR_GITHUB_USERNAME
   ```
   Replace:
   - `YOUR_PROJECT_ID` with your Google Cloud project ID
   - `YOUR_GITHUB_USERNAME` with your GitHub username (the account that owns this repo)

5. Under **Assign roles**, search for and select:
   - **Workload Identity User**
6. Click **Continue**
7. Click **Grant Access**

**Note**: This gives all repos under your GitHub account access. For tighter security, you could scope it to just this repo:
```
principalSet://iam.googleapis.com/projects/YOUR_PROJECT_ID/locations/global/workloadIdentityPools/github-pool/attribute.repository/YOUR_GITHUB_USERNAME/B_list
```

## Step 6: Add GitHub Secrets

Go to your repository on GitHub:
- **Settings > Secrets and variables > Actions > New repository secret**

Add these secrets:

| Secret Name | Value |
|-------------|-------|
| `WIF_PROVIDER` | The full provider resource name from Step 2 (the long URL-like string) |
| `WIF_SERVICE_ACCOUNT` | The service account email from Step 3 |
| `KEYSTORE_BASE64` | Base64-encoded keystore (see below) |
| `KEYSTORE_PASSWORD` | Your keystore password |
| `KEY_ALIAS` | Your key alias (from Android Studio) |
| `KEY_PASSWORD` | Your key password |

### Encoding the Keystore

```bash
# In your project directory
base64 -w 0 app/keystore.jks > keystore.txt
cat keystore.txt
```

Copy the entire output and paste it as `KEYSTORE_BASE64` in GitHub.

## Step 7: Handle Version Codes Automatically

Play Store requires that each upload has a **higher version code** than the previous one.

### Option A: Manual Increment (Simple)
Before pushing, update `app/build.gradle.kts`:
```kotlin
versionCode = 21  // increment by 1
versionName = "1.3.21"  // optional
```

### Option B: Auto-Increment in Workflow (Advanced)
Add a step before the build in `.github/workflows/build-apk.yml`:
```yaml
- name: Increment version code
  run: |
    CURRENT=$(grep "versionCode = " app/build.gradle.kts | grep -oP '\d+')
    NEW=$((CURRENT + 1))
    sed -i "s/versionCode = $CURRENT/versionCode = $NEW/" app/build.gradle.kts
```

## Step 8: (Optional) Add Release Notes

The workflow can read custom release notes from a directory.

```bash
mkdir -p app/src/release/whatsnew/en-US
```

Create `app/src/release/whatsnew/en-US/default.txt` with your release notes:
```
Fixed bug with task deletion
```

If this file doesn't exist, the workflow uses the commit message as the update description.

---

## Testing the Workflow

1. Make a small code change (commit message will be the update description)
2. Update `versionCode` in `app/build.gradle.kts` to be 1 higher than your Play Store version
3. Push to main: `git push origin main`
4. Check **GitHub Actions** tab to see the workflow run
5. The workflow should complete in 3-5 minutes
6. Check [Google Play Console](https://play.google.com/console) under **Release > Production** to see your new version

## Troubleshooting

### "Workload Identity error" in GitHub Actions
- Verify `WIF_PROVIDER` and `WIF_SERVICE_ACCOUNT` secrets are correct
- Check that IAM binding was created correctly in Step 5
- Confirm the service account email matches exactly

### "Permission denied" when uploading to Play Store
- Service account must have **Release Manager** role in Play Console (Step 4)
- Wait a few minutes after adding the role for permissions to propagate

### Build fails
- Run locally: `./gradlew assembleRelease`
- Check Java version compatibility

### Version code errors
- Check current version in Play Console
- Update `versionCode` to be higher than the last uploaded version
- Note: Lower or equal version codes are rejected

## Workflow Behavior

- **Trigger**: Every push to `main` branch
- **What it does**:
  1. Checks out your code
  2. Exchanges GitHub OIDC token for Google Cloud credentials
  3. Builds a signed release APK
  4. Extracts the commit message as release notes
  5. Uploads to Play Store production track
  6. Cleans up sensitive files
- **Time**: Usually 3-5 minutes
- **Credentials**: Auto-expire in ~1 hour (no long-lived secrets stored)

## Security Benefits

✅ **No long-lived keys stored** in GitHub  
✅ **Temporary credentials** (1-hour expiry)  
✅ **Revocable at any time** (remove IAM binding)  
✅ **Auditable** (all OIDC exchanges logged in Google Cloud)  
✅ **Follows OAuth 2.0 standards**  

---

## Need Help?

- [Google Cloud Workload Identity Federation docs](https://cloud.google.com/docs/authentication/workload-identity-federation)
- [GitHub OIDC Token documentation](https://docs.github.com/en/actions/deployment/security-hardening-your-deployments/about-security-hardening-with-openid-connect)
- [Google Play Console API docs](https://developers.google.com/play/console)

