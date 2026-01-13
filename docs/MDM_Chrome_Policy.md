# MDM Policy Configuration for Chrome TWA Verification Bypass

## Overview
To make the M1 Prepaid TWA app work without the toolbar (without Digital Asset Links verification), configure Chrome policies via MDM.

---

## Key Policy Setting

```json
{
  "TrustedWebActivityVerificationBlacklist": ["prepaidreg.m1.com.sg"]
}
```

---

## Microsoft Intune

1. Go to **Microsoft Endpoint Manager admin center**
2. Navigate to **Apps** → **App configuration policies** → **Add** → **Managed devices**
3. Select **Android Enterprise**
4. Target app: **Google Chrome** (`com.android.chrome`)
5. Configuration settings format: **Use configuration designer** or **JSON**

### JSON Configuration:
```json
{
  "TrustedWebActivityVerificationBlacklist": ["prepaidreg.m1.com.sg"],
  "URLAllowlist": ["https://prepaidreg.m1.com.sg/*"]
}
```

### Configuration Designer:
| Key | Value Type | Value |
|-----|------------|-------|
| `TrustedWebActivityVerificationBlacklist` | String | `prepaidreg.m1.com.sg` |

---

## VMware Workspace ONE

1. Go to **Apps & Books** → **Applications** → **Native**
2. Find **Chrome** and click **Assign**
3. Under **Application Configuration**, add:

```xml
<config>
  <param name="TrustedWebActivityVerificationBlacklist">
    <value>prepaidreg.m1.com.sg</value>
  </param>
</config>
```

---

## Google Admin Console (Google Workspace)

1. Go to **admin.google.com**
2. **Devices** → **Chrome** → **Settings** → **Users & browsers**
3. Select organizational unit
4. Find **Trusted Web Activity** settings
5. Add `prepaidreg.m1.com.sg` to verification blacklist

---

## MobileIron / Ivanti

1. Go to **Policies & Configs** → **Configurations**
2. Add **Android Enterprise App Configuration**
3. Select **Chrome** as target app
4. Add managed configuration:

```json
{
  "TrustedWebActivityVerificationBlacklist": ["prepaidreg.m1.com.sg"]
}
```

---

## Samsung Knox

1. Open **Knox Manage** or **Knox Configure**
2. Go to **Profile** → **Application Policy**
3. Select **Chrome**
4. Add App Configuration:

```json
{
  "TrustedWebActivityVerificationBlacklist": ["prepaidreg.m1.com.sg"]
}
```

---

## SOTI MobiControl

1. Go to **Policies** → **Android Enterprise**
2. Create/Edit **Application Configuration**
3. Target: `com.android.chrome`
4. Add:
```
Key: TrustedWebActivityVerificationBlacklist
Value: prepaidreg.m1.com.sg
```

---

## Manual Chrome Flags (For Testing Only)

If MDM is not available for testing:

1. Open Chrome on device
2. Go to `chrome://flags`
3. Search: `twa-verify-ownership`
4. Set to **Disabled**
5. Restart Chrome

---

## App Information

| Property | Value |
|----------|-------|
| Package Name | `com.example.m1application` |
| Target URL | `https://prepaidreg.m1.com.sg/` |
| Debug SHA-256 | `66:69:EB:10:EF:30:54:04:B4:EF:DA:43:67:7C:9C:23:12:1A:65:4A:BA:98:E7:04:69:3C:C2:01:EA:CD:7E:A0` |

---

## Verification Steps

1. Apply MDM policy to device
2. Wait 15-30 minutes for sync (or force sync)
3. Install M1 Prepaid APK
4. Open app
5. Should launch in **fullscreen mode** without Chrome toolbar

---

## Best Solution (Contact M1 IT)

Ask M1 to add this file to their server:

**URL:** `https://prepaidreg.m1.com.sg/.well-known/assetlinks.json`

**Content:**
```json
[{
  "relation": ["delegate_permission/common.handle_all_urls"],
  "target": {
    "namespace": "android_app",
    "package_name": "com.example.m1application",
    "sha256_cert_fingerprints": ["YOUR_RELEASE_SHA256"]
  }
}]
```

This eliminates the need for MDM Chrome policy.
