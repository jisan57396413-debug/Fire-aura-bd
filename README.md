# FireArena BD — GitHub থেকে APK বানানোর নিয়ম

এই প্রজেক্টে GitHub Actions Workflow (`.github/workflows/build-apk.yml`) আগে থেকেই সেট করা আছে।

## APK ডাউনলোড করার ধাপ

1. এই প্রজেক্টটি আপনার GitHub রিপোজিটরিতে Push করুন।
2. GitHub-এ আপনার রিপোজিটরি খুলে **Actions** ট্যাবে যান।
3. **Build Android APK** ওয়ার্কফ্লো সিলেক্ট করুন (প্রয়োজনে **Run workflow** বাটনে ক্লিক করুন)।
4. বিল্ড শেষ হলে নিচে **Artifacts** সেকশন থেকে **FireArenaBD-debug-apk** ডাউনলোড করে আনজিপ করলেই APK ফাইলটি পেয়ে যাবেন।

## Release APK (ঐচ্ছিক)

নিজের Release keystore দিয়ে সাইন করা APK বানাতে GitHub রিপোজিটরির **Settings → Secrets and variables → Actions**-এ নিচের তিনটি secret যোগ করুন:
- `KEYSTORE_BASE64` — আপনার `.jks` ফাইলের base64 মান
- `STORE_PASSWORD` — keystore password
- `KEY_PASSWORD` — key password
