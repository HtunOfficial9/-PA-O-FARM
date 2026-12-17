package com.example.utils

enum class AppLanguage(val code: String, val label: String, val nativeName: String) {
    BURMESE("my", "Burmese", "မြန်မာစာ"),
    PAO("blk", "Pa-O", "ပအိုဝ်ႏဘာႏသာႏ")
}

object AppStrings {
    // Current active language holder in memory
    var currentLanguage: AppLanguage = AppLanguage.BURMESE

    fun t(burmese: String, pao: String): String {
        return if (currentLanguage == AppLanguage.PAO) pao else burmese
    }

    // App Names & Headings
    val appName get() = t("ပအိုဝ်းလုမ်း စိုက်ပျိုးရေး", "ပအိုဝ်ႏလုမ်း လုဲင်းလွိုးဆို့ꩪရုဲင်")
    val appSubtitle get() = t("ရှမ်းတောင်ဒေသ တောင်သူဦးကြီးများအတွက် စိုက်ပျိုးရေးအထောက်အကူပြုလက်စွဲ", "ဖြဝ်ꩪခမ်းအခဝ်နဝ် လုဲင်းသားသီးတာႏ စွဲးကမ်းလုဲင်းလွိုးဆို့ꩪရုဲင်")
    
    // Bottom Nav Titles
    val navHome get() = t("ပင်မ", "လမ်းအွဉ်")
    val navCrops get() = t("သီးနှံလမ်းညွှန်", "သီးနှံလမ်းနယ်ꩪ")
    val navMarket get() = t("ပေါက်ဈေး", "ဆေꩪနုံꩪ")
    val navHealth get() = t("အပင်ကျန်းမာရေး", "သီးနှံခြွိုင်ႏသန်ꩪရေꩪ")
    val navMyFarm get() = t("ကျွန်ုပ်ခြံ", "နမ်းခြံ")
    val navCommunity get() = t("လူထု", "အစွိုꩪ")
    val navAccount get() = t("အကောင့်", "အကောင့်")

    // Home Screen
    val welcomeFarmer get() = t("မင်္ဂလာပါ တောင်သူကြီး", "မင်္ဂလာႏပါ လုဲင်းသားဗွေႏ")
    val weatherShanSouth get() = t("ရှမ်းပြည်နယ်တောင်ပိုင်း ရာသီဥတု", "ဖြဝ်ꩪခမ်းအခဝ်နဝ် ရာႏသီႏဥတု")
    val announcements get() = t("အရေးကြီး စိုက်ပျိုးရေးကြေညာချက်များ", "အရေꩪတန် သီးနှံဆို့ꩪရုဲင်ရေꩪဟော်ꩪထန်ႏချက်")
    val featuredCrops get() = t("အဓိက စိုက်ပျိုးသီးနှံများ", "အဓိက ဆို့ꩪရုဲင်သီးနှံဖုံႏ")
    val quickMarketSummary get() = t("ယနေ့ ဈေးကွက်ပေါက်ဈေးအကျဉ်း", "ဟန်ႏနီꩪ ဆေꩪကွက်ꩪပေါက်ဆေꩪ")
    val viewAll get() = t("အားလုံးကြည့်မည်", "ထွားလို့စင်")
    val recentPosts get() = t("လတ်တလော တောင်သူအတွေ့အကြုံများ", "တောင်သူလုဲင်းသား အကျောင်ꩪခြာအလဲင်ꩪ")

    // Crop Guide
    val searchCrops get() = t("သီးနှံအမည်ဖြင့် ရှာဖွေပါ...", "ထိုမ်ႏသီးနှံမဉ်ꩪ...")
    val cropCategories get() = t("သီးနှံအမျိုးအစားများ", "သီးနှံစွိုးခွိုꩪဖုံႏ")
    val suitableConditions get() = t("သင့်တော်သော ရာသီဥတုနှင့် မြေအမျိုးအစား", "သေပ်းတန်ꩪရာႏသီႏဥတုတောမ်ႏဟံႏစွိုး")
    val soilPreparation get() = t("မြေပြင်ဆင်ခြင်းနှင့် ထယ်ထိုးခြင်း", "မွဉ်းဖျင်ဟံႏတောမ်ႏထိုးထယ်")
    val plantingGuide get() = t("စိုက်ပျိုးနည်းစနစ်နှင့် ပျိုးထောင်ခြင်း", "ဆို့ꩪရုဲင်နယ်ꩪတောမ်ႏပျိုးဆွို့")
    val waterManagement get() = t("ရေသွင်းရေထုတ် စီမံခန့်ခွဲမှု", "ထီနွို့ထီထန်ႏစီႏမံႏဖန်ဆင်ꩪ")
    val fertilizerGuidance get() = t("သဘာဝမြေဩဇာနှင့် အာဟာရကျွေးနည်း", "သဘာႏဝဟံႏဩႏဇာႏတောမ်ႏဖေႏအာဟာႏရနယ်ꩪ")
    val pestAndDisease get() = t("အဖြစ်များသော ပိုးမွှားနှင့် ရောဂါကာကွယ်နည်း", "ကုဲင်းထွာဒါႏပိုးမွှားတောမ်ႏရောႏဂါႏရဲးဆီꩪ")
    val harvestGuide get() = t("ရိတ်သိမ်းခြင်းနှင့် သိုလှောင်ကိုင်တွယ်ခြင်း", "ရိတ်သိမ်းတောမ်ႏသိမ်ꩪဟောမ်နယ်ꩪ")
    val organicSafetyNotice get() = t(
        "သတိပြုရန် - ဒေသထွက် သဘာဝမြေဆွေးနှင့် စနစ်တကျ ပြုပြင်ထားသော အပင်အာဟာရကို အဓိကထား အသုံးပြုပါ။ ဓာတုဆေးညွှန်းများကို မသိရှိဘဲ မသုံးစွဲပါနှင့်။",
        "သတိꩪမာꩪ - ခမ်းကိုထန်ႏ သဘာႏဝဟံႏဆွေးတောမ်ႏ စနစ်ကျဖျင်ဆင်ထားသီးနှံအာဟာႏရယို သုင်ꩪအဓိကသွော့။ ဓာတုတသီႏယို မသေတဝ်းတွော့ꩪ တွမ်ႏသုင်ꩪမွိုန်း။"
    )

    // Market Prices
    val marketTitle get() = t("ဒေသတွင်း သီးနှံပေါက်ဈေး", "ဒေႏသကို သီးနှံဆေꩪနုံꩪ")
    val marketNotice get() = t("ဈေးနှုန်းများသည် အောင်ပန်း၊ တောင်ကြီး၊ ဟိုပုံး ကုန်စည်ဒိုင်များမှ လက်တွေ့ပေါက်ဈေးဖြစ်ပါသည်။", "ဆေꩪနုံꩪယို ထွာဒျာႏ အောင်ႏဗန်း၊ တောင်ႏကီꩪ၊ ဟိုပုံꩪ ပေါက်ဆေꩪဒျာႏသွူ။")
    val verifiedBadge get() = t("အတည်ပြုပြီးဈေး", "စဲစ်ဆေꩪထွူဆေꩪ")
    val proposedBadge get() = t("တောင်သူတင်ပြဈေး", "လုဲင်းသားတင်ꩪထန်ႏ")
    val proposeNewPrice get() = t("ဈေးနှုန်းအသစ် တင်ပြမည်", "အွဉ်ႏထွတ်ꩪဆေꩪတသာ")
    val cropName get() = t("သီးနှံအမည်", "သီးနှံမဉ်ꩪ")
    val priceAmount get() = t("ဈေးနှုန်း (ကျပ်)", "ဆေꩪနုံꩪ (ကျပ်)")
    val unitLabel get() = t("ယူနစ် (ပိဿာ/အိတ်/တင်း)", "ယူနစ် (ပိဿာႏ/ထွတ်/တင်း)")
    val marketLocation get() = t("ကုန်စည်ဒိုင် / မြို့နယ်", "ကုန်စည်ဒိုင် / ဝေင်ꩪ")
    val submit get() = t("တင်ပြမည်", "တင်ꩪလွေꩪ")
    val cancel get() = t("ပယ်ဖျက်", "ပယ်ဖျက်")

    // Plant Health
    val plantHealthTitle get() = t("သီးနှံရောဂါ စစ်ဆေးကုသရေး", "သီးနှံရောႏဂါႏ စဲစ်ဆေꩪလိုမ်ꩪလာꩪရေꩪ")
    val selectPhotoPrompt get() = t("ရောဂါလက္ခဏာရှိသော သီးနှံ/အရွက် ဓာတ်ပုံကို ရွေးချယ်ပါ", "ရောႏဂါႏလက္ခဏာႏကအဝ်ႏဒါႏ သီးနှံ/လာႏ ဓါတ်ပုံႏယို ထူႏသွော့")
    val scanWithCamera get() = t("ကင်မရာဖြင့် ရိုက်မည်", "တွမ်ႏကင်မရာ ရိုက်ꩪသွော့")
    val pickFromGallery get() = t("ပုံပြခန်းမှ ရွေးမည်", "ပုံႏပြခန်းကို ထူႏသွော့")
    val analyzePlant get() = t("ရောဂါလက္ခဏာ စစ်ဆေးမည်", "စဲစ်ဆေꩪရောႏဂါႏလက္ခဏာႏ")
    val aiDisclaimer get() = t(
        "သတိပေးချက် - အပင်ကျန်းမာရေးစစ်ဆေးချက်သည် ပဏာမအကြံပြုချက်သာဖြစ်ပြီး စိုက်ပျိုးရေးပညာရှင်များနှင့် ဆွေးနွေးအတည်ပြုသင့်ပါသည်။ အန္တရာယ်ရှိသော ဓာတုဆေးများကို မဆင်မခြင် အသုံးမပြုပါနှင့်။",
        "သတိꩪမာꩪ - သီးနှံရောႏဂါႏစဲစ်ဆေꩪချက်ယို ထွာဒျာႏအကြံႏဉာဏ်ႏဖေႏချက်လုမ်ꩪတဲင် အဝ်ႏလိုႏဆွေးနွေးစဲစ်ဆေꩪဒျာႏ သီးနှံပညာႏသျင်ႏသီးထျꩪသွူ။ အန္တရာယ်ႏကအဝ်ႏဒါႏ ဓာတုတသီႏယို မဆင်မချင်ႏတွမ်ႏသုင်ꩪမွိုန်း။"
    )
    val possibleIssue get() = t("ဖြစ်နိုင်ခြေရှိသော ရောဂါလက္ခဏာ", "ထွာနွောင်ꩪဒါႏ ရောႏဂါႏလက္ခဏာႏ")
    val confidenceRate get() = t("ခန့်မှန်းတိကျမှု", "မဲဉ်ႏတန်ꩪရာခိုင်နှုန်း")
    val safeNextSteps get() = t("လုံခြုံစိတ်ချရသော ကုသနည်းလမ်းညွှန်", "လွစ်ကင်ꩪအန္တရာယ်ႏ ကုသနယ်ꩪ")

    // My Farm
    val myFarmTitle get() = t("ကျွန်ုပ်၏ စိုက်ပျိုးမြေမှတ်တမ်း", "ခွေနမ်းပဲင်ႏ လုဲင်းခြံမှတ်တမ်း")
    val addFarmRecord get() = t("စိုက်ခင်းမှတ်တမ်းသစ် ထည့်မည်", "သော့ꩪခြံမှတ်တမ်းတသာ")
    val farmName get() = t("စိုက်ခင်းအမည်", "လုဲင်းခြံမဉ်ꩪ")
    val plantingDate get() = t("စိုက်ပျိုးသည့်ရက်စွဲ", "ဆို့ꩪရုဲင်မွူးနီꩪ")
    val harvestDate get() = t("ခန့်မှန်းရိတ်သိမ်းရက်", "ခန့်မှန်းရိတ်သိမ်းမွူးနီꩪ")
    val townshipLocation get() = t("မြို့နယ် (တောင်ကြီး/အောင်ပန်း/ဟိုပုံး/ပင်လောင်း)", "ဝေင်ꩪ (တောင်ႏကီꩪ/အောင်ႏဗန်း/ဟိုပုံꩪ/ပင်လောင်ꩪ)")
    val expenses get() = t("ကုန်ကျစရိတ် (ကျပ်)", "လို့ꩪလို့ꩪစရိတ် (ကျပ်)")
    val harvestYield get() = t("ရိတ်သိမ်းအထွက်နှုန်း", "အထွက်နှုန်းရိတ်သိမ်း")
    val totalExpenseSummary get() = t("စုစုပေါင်း ကုန်ကျစရိတ်", "လို့ꩪလို့ꩪစရိတ်ခြွဉ်း")
    val totalRecords get() = t("စုစုပေါင်း စိုက်ကွက်အရေအတွက်", "လုဲင်းခြံကွက်ခြွဉ်း")

    // Community
    val communityTitle get() = t("တောင်သူအချင်းချင်း အတွေ့အကြုံဖလှယ်ရာ", "လုဲင်းသားချင်ꩪချင်ꩪ အကျောင်ꩪဖြာဖြယ်ရာႏ")
    val createPost get() = t("အတွေ့အကြုံ သို့မဟုတ် မေးခွန်းရေးသားမည်...", "တဲမ်းထန်ႏအကျောင်ꩪ/ရီချက်...")
    val postButton get() = t("တင်မည်", "တင်ꩪလွေꩪ")
    val like get() = t("သဘောကျသည်", "သဘောꩪလꩪ")
    val comment get() = t("မှတ်ချက်", "မှတ်ချက်")
    val writeComment get() = t("မှတ်ချက်ရေးပါ...", "တဲမ်းမှတ်ချက်...")
    val reportContent get() = t("မသင့်လျော်ပါက သတင်းပို့မည်", "မဲဉ်ႏတဝ်းဟော်ꩪထန်ႏ")

    // Authentication & Account
    val loginTitle get() = t("အကောင့်ဝင်ရောက်ရန်", "နွို့အကောင့်")
    val registerTitle get() = t("အကောင့်အသစ်ဖွင့်ရန်", "ဗွောင်အကောင့်တသာ")
    val emailLabel get() = t("အီးမေးလ်", "အီးမေးလ်")
    val passwordLabel get() = t("စကားဝှက်", "စကားဝှက်")
    val displayNameLabel get() = t("တောင်သူအမည်", "လုဲင်းသားမဉ်ꩪ")
    val loginButton get() = t("ဝင်မည်", "နွို့သွော့")
    val registerButton get() = t("အကောင့်သစ်ပြုလုပ်မည်", "ဗွောင်အကောင့်")
    val logoutButton get() = t("အကောင့်မှထွက်မည်", "ထန်ႏအကောင့်")
    val switchLanguage get() = t("ဘာသာစကားပြောင်းရန်", "ပြောင်ꩪဘာႏသာႏငဝ်း")
    val deleteAccount get() = t("အကောင့်ဖျက်သိမ်းမည်", "ယားကုဲင်အကောင့်")
    val needAccount get() = t("အကောင့်မရှိသေးပါက အသစ်ဖွင့်ပါ", "အကောင့်မအဝ်ႏဒွိုန်းဟောင်း ဗွောင်သွော့")
    val alreadyHaveAccount get() = t("အကောင့်ရှိပြီးပါက ဝင်ရောက်ပါ", "အကောင့်အဝ်ႏထွူဟောင်း နွို့သွော့")

    // System Status
    val onlineStatus get() = t("အွန်လိုင်းချိတ်ဆက်ထားသည်", "အွန်လိုင်းဆွိုက်ထွူ")
    val offlineCacheStatus get() = t("အော့ဖ်လိုင်း (စက်တွင်းသိမ်းဆည်းထားသောအချက်အလက်)", "အော့ဖ်လိုင်း (စက်ကိုသိမ်ꩪဟောမ်ချက်)")
    val retry get() = t("ထပ်မံကြိုးစားမည်", "ကျိုꩪစာꩪဖျင်")
    val loading get() = t("ခေတ္တစောင့်ဆိုင်းပါ...", "မဲင်ꩪဆောင်းဆွိုက်...")
    val emptyState get() = t("အချက်အလက် မရှိသေးပါ", "အချက်အလက် မအဝ်ႏဒွိုန်း")
    val noInternet get() = t("အင်တာနက်လိုင်း မရှိသေးပါ", "အင်တာနက်လိုင်း မအဝ်ႏဒွိုန်း")
    val delete get() = t("ဖျက်မည်", "ဖျက်သွော့")
    val edit get() = t("ပြင်ဆင်မည်", "ဖျင်သွော့")
    val close get() = t("ပိတ်မည်", "ပေ့ꩪသွော့")
    val success get() = t("အောင်မြင်ပါသည်", "အောင်ႏမျင်ႏဒျာႏ")
    val error get() = t("မှားယွင်းမှုရှိပါသည်", "မာꩪယွင်ꩪအဝ်ႏ")
    val adminPanel get() = t("စီမံခန့်ခွဲသူ ဧရိယာ", "စီႏမံႏခန့်ခွဲသား ဧရိယာႏ")

    // Precision Agriculture & Welcome UI
    val getStarted get() = "Get Started >>>"
    val getStartedBurmese get() = "စတင်အသုံးပြုမည် >>>"
    val welcomeHeadline1 get() = "Your farm"
    val welcomeHeadline2 get() = "elevated to the"
    val welcomeHeadline3 get() = "next level!"
    val welcomeTagline get() = "Smart agricultural solutions for those who pursue excellence."
    val welcomeGreeting get() = t(
        "ပအိုဝ်းဒေသနှင့် ရှမ်းတောင်တန်း တောင်သူဦးကြီးများအတွက် ခေတ်မီစမတ်စိုက်ပျိုးရေး နည်းပညာလက်ထောက်မှ နွေးထွေးစွာ ကြိုဆိုပါသည်",
        "ပအိုဝ်ႏဒေႏသတောမ်ႏ ဖြဝ်ꩪကောင်ရွေꩪ လုဲင်းသားသီးတာႏ စမတ်စိုက်ပျိုးရေး အကူအညီႏ အွဉ်ႏလုမ်းလုမ်း ကြိုဆိုဩ"
    )
    val farmOverview get() = t("Farm Overview", "ခြံခြုံငုံသုံးသပ်ချက်")
    val activeFields get() = t("Active Fields", "လက်ရှိစိုက်ကွင်းများ")
    val fieldHealthIndex get() = t("Field Health Index", "စိုက်ခင်းကျန်းမာရေးညွှန်းကိန်း")
    val recentActivity get() = t("Recent Activity", "လတ်တလော စိုက်ခင်းလှုပ်ရှားမှုများ")
    val totalArea get() = t("Total Area", "စုစုပေါင်းဧရိယာ")
    val activeCropsCount get() = t("Crops", "စိုက်ပျိုးသီးနှံ")
    val activeCropsSubtitle get() = t("Active crops", "လက်ရှိစိုက်ပျိုးဆဲ")
    val fieldHealthLabel get() = t("Field Health", "စိုက်ခင်းကျန်းမာရေး")
    val estimatedYieldLabel get() = t("Estimated Yield", "ခန့်မှန်းအထွက်နှုန်း")
    val overviewTab get() = t("Overview", "ခြုံငုံသုံးသပ်ချက်")
    val irrigationTab get() = t("Irrigation", "ရေသွင်းခြင်း")
    val scoutingTab get() = t("Scouting", "ကွင်းဆင်းစစ်ဆေး")
    val taskTab get() = t("Task", "လုပ်ငန်းစဉ်")
}
