# FireArena BD — GitHub থেকে APK বানানোর নিয়ম

এই প্রজেক্টে GitHub Actions Workflow (`.github/workflows/build-apk.yml`) আগে থেকেই সেট করা আছে।

## APK ডাউনলোড করার ধাপ

1. এই প্রজেক্টটি আপনার GitHub রিপোজিটরিতে Push করুন।
2. GitHub-এ আপনার রিপোজিটরি খুলে **Actions** ট্যাবে যান।
3. **Build Android APK** ওয়ার্কফ্লো সিলেক্ট করুন (সবুজ টিক ✅ দেখানো পর্যন্ত অপেক্ষা করুন)।
4. বিল্ড শেষ হলে নিচে **Artifacts** সেকশন থেকে **FireArenaBD-debug-apk** ডাউনলোড করে আনজিপ করলেই APK ফাইলটি পেয়ে যাবেন।

## লাইভ Firebase ও Google Sign-In সক্রিয় করতে (গুরুত্বপূর্ণ)

AI Studio থেকে GitHub-এ export করলে নিরাপত্তার জন্য `app/google-services.json` বাদ পড়ে। লাইভ Google Sign-In ও Firestore চালু করতে GitHub রিপোজিটরির **Settings → Secrets and variables → Actions**-এ নিচের secret গুলো যোগ করুন:
- `GOOGLE_SERVICES_JSON` — আপনার `app/google-services.json` ফাইলের পুরো JSON কন্টেন্ট
- `DEBUG_KEYSTORE_BASE64` — আপনার `debug.keystore.base64` ফাইলের কন্টেন্ট (ঐচ্ছিক; Firebase SHA-1 মিলানোর জন্য)

## Release APK (ঐচ্ছিক)

নিজের Release keystore দিয়ে সাইন করা APK বানাতে GitHub Secrets-এ নিচের তিনটি মান যোগ করুন:
- `KEYSTORE_BASE64` — আপনার `.jks` ফাইলের base64 মান
- `STORE_PASSWORD` — keystore password
- `KEY_PASSWORD` — key password
