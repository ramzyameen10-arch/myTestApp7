# اتصالي (Ittisali) — مشروع Android VPN مبني على v2rayNG

مشروع مشتق من [2dust/v2rayNG](https://github.com/2dust/v2rayNG) تحت رخصة **GPL-3.0** بمعرّف حزمة مستقل `com.ramzyameen.ittisali`.

## أبرز التعديلات
- **الهوية والحزمة**: تغيير اسم التطبيق إلى **اتصالي** و`applicationId` إلى `com.ramzyameen.ittisali` مع أيقونة جديدة.
- **واجهة عربية بسيطة**: تخطيط RTL حديث يعرض **أسماء التكوينات فقط** دون إظهار عناوين IP أو UUID أو روابط الاتصال.
- **دعم البروتوكولات والمحرك**: هيكل جاهز لدمج مكتبات `libv2ray.aar` / Xray-core الأصلية لدعم VLESS وVMess وREALITY.
- **البناء التلقائي**: ملف سير عمل GitHub Actions في `.github/workflows/build-ittisali-apk.yml`.

## خطوات البناء والتثبيت
1. افتح المشروع في **Android Studio** (JDK 17، Android SDK 35) أو زوّد مجلد `app/libs/` بملف `libv2ray.aar` من إصدارات `2dust/v2rayNG` الرسمية.
2. نفّذ البناء:
   ```bash
   ./gradlew assembleDebug
   ```
3. ثبّت ملف APK الناتج على جهاز Android عبر `adb install app/build/outputs/apk/debug/app-debug.apk`.
