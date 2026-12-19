# စာသားမှ အသံ (Myanmar + English TTS) — Android starter

## Android Studio ဖြင့်ဖွင့်ရန်
1. Android Studio ကိုဖွင့်ပါ။
2. **Open** ကိုနှိပ်ပြီး `MyanmarEnglishTTS` folder ကိုရွေးပါ။
3. Gradle sync ပြီးသွားလျှင် Android ဖုန်း သို့မဟုတ် Emulator ကိုချိတ်ပါ။
4. Run ကိုနှိပ်ပါ။

## အရေးကြီးသော မှတ်ချက်
- ဒီ project သည် Android ၏ ထည့်သွင်းထားသော Text-to-Speech engine ကို အသုံးပြုသည်။
- မြန်မာဘာသာ TTS ရရှိမှုသည် ဖုန်းနှင့် TTS engine ပေါ်မူတည်သည်။ မရပါက Settings > Accessibility (သို့) Text-to-speech output မှ engine/voice ကို install လုပ်ပါ။
- Android TTS တွင် male/female ကို voice အားလုံးက စံသတ်မှတ်ချက်တစ်ခုတည်းဖြင့် မဖော်ပြပါ။ ဒီ starter သည် voice name ထဲတွင် male/female စာလုံးပါသည့် voice ကိုရှာပြီး မတွေ့လျှင် ရရှိနိုင်သော voice ကို fallback လုပ်သည်။ ထို့ကြောင့် အသံကျား/မကို အာမမခံနိုင်ပါ။
- Export သည် WAV ဖိုင်ဖြစ်ပြီး app ၏ external files folder ထဲသိမ်းသည်။ MP3 လိုအပ်ပါက နောက်တစ်ဆင့်တွင် encoding ထည့်ရမည်။
- `gradlew` wrapper မပါဝင်သေးပါ။ Android Studio က Gradle ကို sync လုပ်ပေးနိုင်သည်။
