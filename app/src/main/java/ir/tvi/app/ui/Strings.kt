package ir.tvi.app.ui

data class AppStrings(
    val navExplore: String,
    val navWatchlist: String,
    val navProfile: String,
    val searchPlaceholder: String,
    val minCharsHint: String,
    val quotaExceeded: String,
    val noResults: String,
    val signInForWatchlist: String,
    val emptyWatchlist: String,
    val accountTitle: String,
    val signOut: String,
    val identifierLabel: String,
    val otpCodeLabel: String,
    val sendOtp: String,
    val verifyOtp: String,
    val otpSent: String,
    val welcome: String,
    val invalidCode: String,
    val detailsFallback: String,
    val noOverview: String,
    val episodesLabel: String,
    val languageLabel: String
)

fun stringsFor(lang: String): AppStrings = if (lang == "en") {
    AppStrings(
        navExplore = "Explore",
        navWatchlist = "Watchlist",
        navProfile = "Profile",
        searchPlaceholder = "Search movies & shows (EN / فارسی)...",
        minCharsHint = "Type at least 2 characters",
        quotaExceeded = "Daily new-title search limit reached.",
        noResults = "No results found.",
        signInForWatchlist = "Sign in to view your watchlist",
        emptyWatchlist = "Your watchlist is empty",
        accountTitle = "TVI Account",
        signOut = "Sign Out",
        identifierLabel = "Email or Mobile Number",
        otpCodeLabel = "Verification Code",
        sendOtp = "Send Code",
        verifyOtp = "Verify & Sign In",
        otpSent = "Verification code sent",
        welcome = "Welcome!",
        invalidCode = "Invalid code",
        detailsFallback = "Details",
        noOverview = "No overview available.",
        episodesLabel = "Episodes",
        languageLabel = "Language / زبان"
    )
} else {
    AppStrings(
        navExplore = "جستجو",
        navWatchlist = "لیست من",
        navProfile = "پروفایل",
        searchPlaceholder = "جستجوی فیلم و سریال (فارسی / English)...",
        minCharsHint = "حداقل ۲ کاراکتر وارد کنید",
        quotaExceeded = "محدودیت روزانه سرچ جدید پر شده است",
        noResults = "نتیجه‌ای پیدا نشد",
        signInForWatchlist = "برای مشاهده لیست تماشا وارد حساب کاربری شوید",
        emptyWatchlist = "لیست تماشای شما هنوز خالی است",
        accountTitle = "حساب کاربری TVI",
        signOut = "خروج از حساب",
        identifierLabel = "ایمیل یا شماره موبایل",
        otpCodeLabel = "کد تایید",
        sendOtp = "ارسال کد ورود",
        verifyOtp = "تایید و ورود",
        otpSent = "کد تایید ارسال شد",
        welcome = "خوش آمدید!",
        invalidCode = "کد نامعتبر است",
        detailsFallback = "جزئیات",
        noOverview = "بدون توضیحات",
        episodesLabel = "اپیزودها",
        languageLabel = "زبان / Language"
    )
}
