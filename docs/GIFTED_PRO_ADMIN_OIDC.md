# Gifted PRO — one-time GitHub-to-Firebase authorization

**Status:** implementation only. No Firebase credentials or grants have been provisioned by this change.

## Required one-time owner/admin setup

1. In Google Cloud project `gel-idoctor`, create a dedicated service account for *gift grants only*. Assign the minimum Firestore/Datastore write and read permissions required for `pro_gift_accounts`; avoid Owner/Editor and broad Firebase Admin credentials. Where collection-level IAM is unavailable, acknowledge project-wide scope and consider a narrowly scoped authenticated Cloud Run service instead.
2. Configure Workload Identity Federation for GitHub Actions, with attribute conditions restricted to repository `gdiolitsis/GEL_iDoctor` and environment `firebase-production`. Allow only that identity to impersonate the dedicated service account.
3. In GitHub repository Settings → Environments, create `firebase-production` with **required reviewers** and restrict deployments to protected `main`. Set environment variables `FIREBASE_WIF_PROVIDER` (full provider resource name) and `FIREBASE_GIFT_ADMIN_SA` (service account email). Do not store JSON private keys.
4. Review and merge PR after security review. From Actions select **Admin — Grant Gifted PRO (manual, OIDC)** → Run workflow on `main`. Supply the four intended, verified Google sign-in emails, enter `GRANT_FOUR_GIFTS`, and approve the production environment.
5. The script hashes normalized emails, atomically writes exactly four permanent grants to `pro_gift_accounts` and reads them back for verification. The existing Hotmail gift is not modified. Confirm each recipient can sign in to the app with their Google identity and obtain FULL ACCESS.

## Operational constraints

- GitHub Actions workflow dispatch and Google Cloud IAM/environment provisioning require actual administrator authorization; this repository change cannot grant it.
- Email inputs are stored in GitHub Actions run metadata. Only use this for recipient emails with the owner's consent; limit Actions access. Do not print emails in logs.
- The script performs *grant only* and cannot revoke gifts. The existing `manage-pro-gift.js` remains available to trusted admins.
- A successful workflow confirms Firestore grants, **not** end-to-end app sign-in. Test on a real device.
- Gifted PRO is independent of Play Closed Testing and 21-day tester activation codes.
