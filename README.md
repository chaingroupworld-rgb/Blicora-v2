# 🎓 পলিটেকনিক সহায়িকা (Polytechnic Companion)

[![Android CI & Auto Deploy](https://github.com/OWNER/REPOSITORY/actions/workflows/android-deploy.yml/badge.svg)](https://github.com/OWNER/REPOSITORY/actions/workflows/android-deploy.yml)
[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-3DDC84.svg)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Language-Kotlin%20%7C%20Jetpack%20Compose-7F52FF.svg)](https://kotlinlang.org)
[![Database](https://img.shields.io/badge/Storage-100%25%20Offline%20(Room%20SQLite)-00897B.svg)](https://developer.android.com/training/data-storage/room)

**পলিটেকনিক সহায়িকা** হলো বাংলাদেশ কারিগরি শিক্ষা বোর্ড (BTEB) এর ডিপ্লোমা ইন ইঞ্জিনিয়ারিং শিক্ষার্থীদের জন্য প্রস্তুতকৃত একটি পূর্ণাঙ্গ, আধুনিক ও ১০০% অফলাইন অ্যান্ড্রয়েড অ্যাপ্লিকেশন।

---

## 🚀 GitHub Actions অটো বিল্ড ও ডিপ্লয়মেন্ট (CI/CD)

এই প্রজেক্টে **GitHub Actions** প্রি-কনফিগার করা আছে। আপনি যখনই কোড GitHub-এ পুশ করবেন:
1. স্বয়ংক্রিয়ভাবে JDK 17 সেটআপ হয়ে `./gradlew testDebugUnitTest` দ্বারা সকল টেস্ট যাচাই করা হবে।
2. অ্যান্ড্রয়েড এপিকে (`Polytechnic_Companion_v1.0.apk`) বিল্ড সম্পন্ন হবে।
3. বিল্ডকৃত APK সরাসরি **GitHub Releases** এবং **GitHub Actions Artifacts** এ আপলোড ও পাবলিশ হয়ে যাবে।
4. যেকোনো ব্যবহারকারী সরাসরি আপনার রিপোজিটরির **Releases** সেকশন থেকে এপিকেটি নামিয়ে ফোনে ব্যবহার করতে পারবেন।

### কীভাবে GitHub-এ পুশ করবেন:
```bash
# গিট ইনিশিয়ালাইজ করুন (যদি এখনও না করে থাকেন)
git init
git add .
git commit -m "Initial commit of Polytechnic Companion with GitHub Actions"

# আপনার GitHub রিপোজিটরির লিঙ্ক যুক্ত করুন
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPOSITORY.git

# কোড পুশ করুন
git push -u origin main
```
পুশ করার পর GitHub রিপোজিটরির **"Actions"** ট্যাবে গেলেই দেখবেন অটো ডিপ্লয়মেন্ট রান হচ্ছে এবং কয়েক মিনিটের মধ্যে **"Releases"** ট্যাবে রেডিমেড APK চলে আসবে!

---

## 📱 মূল বৈশিষ্ট্যসমূহ (Features)

### ১. BTEB সিজিপিএ ও এসজিপিএ ক্যালকুলেটর
- **সেমিস্টার SGPA**: প্রতিটি বিষয়ের ক্রেডিট ও প্রাপ্ত লেটার গ্রেড নির্বাচন করে নিমেষেই সঠিক পয়েন্ট হিসাব।
- **সিলেবাস অটো-লোড**: ডিপার্টমেন্টের সিলেবাস থেকে ১ ক্লিকে সকল বিষয়ের নাম ও ক্রেডিট ক্যালকুলেটরে লোড করার সুবিধা।
- **৮ সেমিস্টার সামগ্রিক CGPA**:
  - **প্রবিধান ২০২২ (Probidhan 2022)**: ১ম (৫%), ২য় (৫%), ৩য় (১০%), ৪র্থ (১০%), ৫ম (২০%), ৬ষ্ঠ (১৫%), ৭ম (২০%), ৮ম (১৫%)
  - **প্রবিধান ২০১৬ (Probidhan 2016)**: ১ম-৩য় (৫% করে), ৪র্থ (১০%), ৫ম (১৫%), ৬ষ্ঠ (২০%), ৭ম (২৫%), ৮ম (১৫%)
  - **সমহার গড় (Equal Average)**
- **BTEB অফিসিয়াল গ্রেডিং চার্ট**: নম্বর বণ্টন, লেটার গ্রেড ও গ্রেড পয়েন্টের বিশদ তালিকা।

### ২. ডিপার্টমেন্ট ও সিলেবাস গাইড (১ম - ৮ম পর্ব)
- **৪টি প্রধান টেকনোলজি**:
  - **কম্পিউটার টেকনোলজি (CMT)**
  - **সিভিল টেকনোলজি (Civil)**
  - **ইলেকট্রিক্যাল টেকনোলজি (EET)**
  - **মেকানিক্যাল টেকনোলজি (Mech)**
- বিষয় কোড, নাম (বাংলা ও ইংরেজি), এবং থিওরি-প্র্যাক্টিক্যাল-ক্রেডিট (T-P-C) বিবরণী।
- বিষয় কোড ও নাম দিয়ে সার্চিং সুবিধা।

### ৩. সাপ্তাহিক ক্লাস রুটিন
- শনিবার থেকে বৃহস্পতিবার পর্যন্ত দিনভিত্তিক ক্লাস সময়সূচী।
- ক্লাসের সময়, রুম নম্বর, শিক্ষক ও বিশেষ নির্দেশিকা (যেমন: ল্যাব কিট / অ্যাপ্রোন)।
- আজকের দিনের ক্লাস স্বয়ংক্রিয়ভাবে প্রদর্শন।

### ৪. স্টাডি নোটবুক ও অ্যাসাইনমেন্ট
- ল্যাব রিপোর্ট, অ্যাসাইনমেন্ট, থিওরি নোট ও পরীক্ষার প্রস্তুতি ট্র্যাকার।
- কাজ শেষ হলে চেকবক্সে টিক দিয়ে কমপ্লিট করার সুবিধা।
- সার্চ এবং ক্যাটাগরি ফিল্টার।

### ৫. ১০০% অফলাইন ও আধুনিক মেটেরিয়াল ডিজাইন ৩
- ইন্টারনেট সংযোগের প্রয়োজন নেই; ডিভাইসের স্থানীয় মেমরিতে (Room Database) সমস্ত ডাটা সুরক্ষিত থাকে।
- ডার্ক ও লাইট থিম সাপোর্ট, মসৃণ অ্যানিমেশন এবং সহজবোধ্য ইন্টারফেস।

---

## 🛠 প্রযুক্তি ও আর্কিটেকচার (Tech Stack)

- **UI Framework:** Jetpack Compose (Material 3)
- **Architecture:** MVVM (Model-View-ViewModel) + Repository Pattern
- **Local Database:** Room Database with Kotlin Symbol Processing (KSP)
- **Reactive State:** Kotlin Coroutines & StateFlow
- **Automation / CI-CD:** GitHub Actions (`.github/workflows/android-deploy.yml`)
- **Min SDK:** 24 (Android 7.0 Nougat)
- **Target SDK:** 36

---

## 💻 লোকাল ডেভেলপমেন্ট ও বিল্ড

```bash
# ইউনিট টেস্ট চালাতে:
./gradlew testDebugUnitTest

# লোকাল ডেব বা ডিবাগ APK বিল্ড করতে:
./gradlew assembleDebug
# বিল্ডকৃত APK অবস্থান করবে: app/build/outputs/apk/debug/app-debug.apk
```
