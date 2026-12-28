# Kachin AI Agent v1.0

မြန်မာလို ခိုင်းလို့ရတဲ့ ဖုန်း Agent app — Aki ဖန်တီးထားပါတယ်။
Fan-made app ဖြစ်ပြီး OpenAI / Meta / Muse တို့နဲ့ မသက်ဆိုင်ပါ၊ တရားဝင် app မဟုတ်ပါ။
ဆက်သွယ်ရန်: @Akistudioon

- Package: `com.aki.kachinagent` · versionName 1.0 · versionCode 100
- minSdk 21 · targetSdk 28
- နည်းပညာ: Java + WebView UI (starter zip က Kotlin/Compose skeleton ဖြစ်ပေမယ့် build VM မှာ Kotlin/Gradle toolchain မရှိလို့ Java + WebView နဲ့ အစားထိုး တည်ဆောက်ထားပါတယ် — honest substitution)

## သုံးနည်း (Usage Guide)

1. APK ကို install လုပ်ပြီး app ဖွင့်ပါ။ Storage permission တောင်းရင် ခွင့်ပြုပါ (Files အတွက်)။
2. အမိန့် ရိုက်ပါ (သို့) 🎤 နှိပ်ပြီး မြန်မာလို ပြောပါ။ ▶ Agent Start နှိပ်ရင် အစီအစဉ် (numbered steps) ပြပြီး တစ်ဆင့်ချင်း လုပ်ပါတယ်။ ⏹ Stop က ရပ်ပေးပါတယ်။
3. နမူနာ အမိန့်များ:
   - `YouTube မှာ သီချင်း ရှာ`
   - `Google မှာ မိုးလေဝသ ရှာ` / `[အကြောင်း] ရှာပေး`
   - `Telegram ဖွင့်` · `TikTok ဖွင့်` · `Facebook ဖွင့်`
   - `ကင်မရာ ဖွင့်` · `ဂယ်လာရီ ဖွင့်` · `ဖိုင်များ` · `ဆက်တင် ဖွင့်`
   - `ဖုန်းဆက် 09xxxxxxx` (Dialer ပဲ ဖွင့်ပါတယ်၊ အလိုအလျောက် မဆက်ပါ)
   - `မှတ်ထား [အကြောင်း]` — 🧠 Memory မှာ သိမ်း
   - `5 မိနစ် သတိပေး` — App ထဲ reminder (App ပိတ်ထားရင် မပေးနိုင်ပါ)
   - `screenshot` · `back` · `home` · `အကူအညီ`
4. 📺 Screen Share: ခွင့်ပြုချက် ပေးပြီးရင် screenshot ရိုက်ပြီး preview ပြပါတယ်။
5. ♿ Accessibility: Settings မှာ Kachin AI Agent ကို ကိုယ်တိုင် ဖွင့်ပေးမှသာ Back / Home / Recents / အလယ်နှိပ် ရပါတယ်။
6. 📁 Files: Downloads + App folder က ဖိုင်တွေ ကြည့်/ဖွင့်/ဖျက် (ဖျက်ခင် confirm တောင်းပါတယ်)။
7. ⚙ Settings: ကိုယ်ပိုင် OpenAI API key ထည့်ထားရင် မသိတဲ့ အမိန့်ကို OpenAI ကို မေးပါတယ်။ Key က ဖုန်း localStorage ထဲမှာပဲ သိမ်းပါတယ် — App ထဲမှာ key ထည့်သွင်းထားတာ မရှိပါ။

## အလုပ်လုပ်တဲ့ Features (Honest List)

- ✅ Burmese/English intent parser + Task Planner (steps ပြပြီး တစ်ဆင့်ချင်း လုပ်၊ Stop ရပ်)
- ✅ 🎤 Voice command (my-MM RecognizerIntent)
- ✅ YouTube / Google search / website / camera / gallery / files / settings / dialer / Telegram·TikTok·Facebook စတဲ့ app ဖွင့် (မဖွင့်ခင် confirm)
- ✅ 🧠 Memory + 🕘 History (localStorage, confirm နဲ့ ဖျက်)
- ✅ 📁 Files list/open/delete (Downloads + app external dir ပဲ)
- ✅ 📺 Screen Share consent → screenshot preview (MediaProjection + foreground service)
- ✅ ♿ Accessibility basic actions: Back / Home / Recents / click center (service ဖွင့်ထားမှသာ)
- ✅ OpenAI chat fallback — **ကိုယ်ပိုင် key ထည့်ထားမှသာ**

## ကန့်သတ်ချက်များ (Limits — မလိမ်ပါ)

- ❌ Screen vision မဟုတ်ပါ: screenshot preview ပဲ ပြပါတယ်၊ AI က ပုံကို ဖတ်ပြီး နားမလည်ပါ။
- ❌ Touch control အပြည့်အဝ မဟုတ်ပါ: global actions + အလယ်နှိပ် gesture ပဲ ရပါတယ်။
- ⚠️ Accessibility နဲ့ Screen Capture ကို Vivo ဖုန်းမှာ မစမ်းရသေးပါ — install လုပ်ပြီး စမ်းကြည့်ပေးပါ။
- ⚠️ Reminder က App ဖွင့်ထားမှသာ သတိပေးပါတယ်။
- ⚠️ OpenAI က ကိုယ်ပိုင် key + internet ရှိမှသာ အလုပ်လုပ်ပါတယ်။

## Build

```bash
./build.sh
```

Tools: JDK 17 + Android build-tools 34 (`~/workspace/muse-myanmar-edit-apk/tools`)၊
aapt package → javac (source 8) → d8 (min-api 21) → zipalign → apksigner (v1+v2)။
Output: `~/workspace/your_files/Kachin-AI-Agent-v1.0.apk`
