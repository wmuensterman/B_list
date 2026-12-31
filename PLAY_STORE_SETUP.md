# Automated Google Play publishing

The workflow builds a signed Android App Bundle (AAB) and submits it to the production track after
each push to `main`. It uses GitHub OIDC and Workload Identity Federation (WIF)
to impersonate a Google Cloud service account; no service account JSON key is
needed. Google Play review, managed publishing, and other account settings can
delay or prevent an update from reaching users.

## 1. Configure Google Cloud

Use your existing identity pool, provider, and service account if already
created. Their actual IDs can differ from the examples below.

1. Enable the Google Play Developer API, IAM, IAM Service Account Credentials,
   Security Token Service, and Cloud Resource Manager APIs in the appropriate
   Google Cloud project.
2. In **IAM & Admin > Workload Identity Federation**, create or open your pool
   and GitHub OIDC provider. The issuer is
   `https://token.actions.githubusercontent.com`. Map at least:

   ```
   google.subject = assertion.sub
   attribute.repository = assertion.repository
   attribute.ref = assertion.ref
   ```

3. Restrict the provider's attribute condition to this repository and branch:

   ```
   assertion.repository == 'wmuensterman/B_list' && assertion.ref == 'refs/heads/main'
   ```

   GitHub recommends using immutable repository and owner IDs in conditions
   instead of names where possible. Protect `main` and restrict who can change
   the workflow; jobs allowed to run on `main` can request an OIDC token.
4. Copy the provider's **full resource name**, which uses the pool project's
   **number**, not its project ID:

   ```
   projects/POOL_PROJECT_NUMBER/locations/global/workloadIdentityPools/POOL_ID/providers/PROVIDER_ID
   ```

## 2. Grant impersonation on the service account

Grant `roles/iam.workloadIdentityUser` **on the service account**, not the
project, to the repository principal. In Cloud Shell, replace the placeholders:

```bash
gcloud iam service-accounts add-iam-policy-binding SERVICE_ACCOUNT_EMAIL \
  --project=SERVICE_ACCOUNT_PROJECT_ID \
  --role=roles/iam.workloadIdentityUser \
  --member="principalSet://iam.googleapis.com/projects/POOL_PROJECT_NUMBER/locations/global/workloadIdentityPools/POOL_ID/attribute.repository/wmuensterman/B_list"
```

`POOL_PROJECT_NUMBER` and `POOL_ID` must identify the pool you actually
created. `SERVICE_ACCOUNT_PROJECT_ID` is the project that owns the service
account, which can differ from the pool project. Copy the service account email
for the GitHub secret below.

**Correction to earlier instructions:** if you granted this role at the project
level, review that project's IAM policy and remove the unnecessarily broad
project-level grant once the service-account-specific binding is in place.
Also check for any broader owner-wide bindings you previously added.

## 3. Grant Google Play access

In [Play Console](https://play.google.com/console), open **Users and
permissions**, invite the service account email, and grant access to this app.
Grant **View app information (read-only)** and **Release to production,
exclude devices, and use Play App Signing**. The app must already exist in Play
Console. IAM impersonation permissions and Play Console permissions are
separate; both are required.

## 4. Configure GitHub Actions

In the repository's **Settings > Secrets and variables > Actions**, add these
repository secrets:

| Secret | Value |
| --- | --- |
| `WIF_PROVIDER` | Full provider resource name from step 1 |
| `WIF_SERVICE_ACCOUNT` | Service account email |
| `KEYSTORE_BASE64` | Base64-encoded upload keystore |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Upload key alias |
| `KEY_PASSWORD` | Upload key password |

Use the **upload key** accepted by Google Play for this app. If Play App
Signing is enabled, this is normally the upload key, not Google's app signing
key. On your own trusted computer, encode the keystore and copy the output
directly into the GitHub secret. For example, on Linux:

```bash
base64 -w 0 /path/to/your/upload-key.jks
```

Do not post the output or passwords in chat. Base64 is not encryption.
This repository currently tracks `app/keystore.jks`. Check whether it contains
your real upload key; if it does, treat the key as exposed and follow Google's
[upload key reset process](https://support.google.com/googleplay/android-developer/answer/9842756)
before relying on it. Removing a tracked file alone does not remove its history.

Also add the following **repository variable**, not a secret:

| Variable | Value |
| --- | --- |
| `PLAY_VERSION_CODE_BASE` | A nonnegative integer at least as large as the highest version code ever uploaded for this app, across all tracks |

Find that highest code in Play Console before the first run. For example, use
`21` only if no uploaded version code exceeds 21.

## 5. How versioning and release notes work

Each run calculates its app bundle version code as
`PLAY_VERSION_CODE_BASE + 100 * GITHUB_RUN_NUMBER + GITHUB_RUN_ATTEMPT`.
Attempts must be between 1 and 99, and the result must not exceed Google Play's
2,100,000,000 limit. Local Android Studio builds retain the version code in
`app/build.gradle.kts`; the automated build supplies its own override.
`versionName` is not automatically changed.

Keep the base fixed after setup and do not rename, delete, or recreate the
workflow without planning a new base: its run counter is workflow-specific.
If you also upload manually or through another pipeline, ensure their codes
cannot overlap and adjust the base before they overtake this workflow. A rerun
of an old run after a newer version is published can be rejected; dispatch a
new run on `main` instead.

For a push, release notes contain the commit subject lines introduced by that
push. A manual run uses the selected commit's subject. Notes are English
(`en-US`) and truncated to fit Google's 500-character limit. Write commit
subjects suitable for app users; they are published as written. A force push
whose previous commit is unavailable will fail rather than invent notes.

Runs are serialized with a queue of up to 100 pending runs. GitHub does not
guarantee dispatch order, so an older version can occasionally be rejected if
a newer one publishes first. Monitor failures; Play review or a full queue can
also prevent a release. This is not a guarantee of an immediately visible
store update for every push.

## 6. Test

1. Confirm the WIF provider, service-account binding, Play permissions, GitHub
   secrets, and version-code variable above.
2. Commit these workflow changes and push to `main`. This requests a
   **production** release, not a test release.
3. Inspect the run in GitHub **Actions**, then check the release and its review
   status in Play Console. The first run verifies the actual credentials and
   upload-key certificate.

If authentication fails, check the exact provider resource name, attribute
condition, and service-account IAM policy. If the upload returns 403, check
the Play API and Play Console permissions. If Play rejects the version code
or certificate, verify the highest existing code or upload key respectively.

References: [Google WIF for deployment pipelines](https://cloud.google.com/iam/docs/workload-identity-federation-with-deployment-pipelines),
[Google Play API setup](https://developers.google.com/android-publisher/getting_started),
and [GitHub Actions OIDC](https://docs.github.com/en/actions/concepts/security/openid-connect).
