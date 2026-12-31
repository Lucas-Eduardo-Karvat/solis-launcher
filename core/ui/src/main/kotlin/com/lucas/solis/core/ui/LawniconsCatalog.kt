package com.lucas.solis.core.ui

import androidx.annotation.DrawableRes
import java.util.concurrent.ConcurrentHashMap

/**
 * Open-source Lawnicons (Apache 2.0) vector icon catalog with Solis
 * universal category fallback so 100% of installed apps get cohesive, razor-sharp icons.
 */
object LawniconsCatalog {
    private val resolvedCache = ConcurrentHashMap<String, Int>(256)
    private val packageMap: Map<String, Int> = mapOf(
        "com.lucas.solis" to R.drawable.ic_solis_sun,
        "br.com.bb.android" to R.drawable.ic_lawn_banco_do_brasil_bb,
        "br.com.brainweb.ifood" to R.drawable.ic_lawn_ifood,
        "br.com.btg.pactual.digital.mobile" to R.drawable.ic_lawn_google_wallet,
        "br.com.gabba.Caixa" to R.drawable.ic_lawn_caixa,
        "br.com.intermedium" to R.drawable.ic_lawn_inter,
        "br.com.xp.carteira" to R.drawable.ic_lawn_google_wallet,
        "br.gov.meugovbr" to R.drawable.ic_lawn_gov_br,
        "ch.protonmail.android" to R.drawable.ic_lawn_gmail,
        "com.Slack" to R.drawable.ic_lawn_slack,
        "com.adobe.lrmobile" to R.drawable.ic_lawn_lightroom,
        "com.agilebits.onepassword" to R.drawable.ic_lawn_1password,
        "com.alibaba.aliexpresshd" to R.drawable.ic_lawn_aliexpress,
        "com.amazon.avod.thirdpartyclient" to R.drawable.ic_lawn_amazon_prime_video,
        "com.amazon.mShop.android.shopping" to R.drawable.ic_lawn_amazon_shopping,
        "com.android.calculator2" to R.drawable.ic_lawn_generic_calculator_minus_multi_plus_equal,
        "com.android.calendar" to R.drawable.ic_lawn_google_calendar,
        "com.android.camera2" to R.drawable.ic_lawn_generic_camera,
        "com.android.chrome" to R.drawable.ic_lawn_google_chrome,
        "com.android.contacts" to R.drawable.ic_lawn_generic_dialer,
        "com.android.deskclock" to R.drawable.ic_lawn_generic_clock,
        "com.android.dialer" to R.drawable.ic_lawn_generic_dialer,
        "com.android.documentsui" to R.drawable.ic_lawn_generic_files,
        "com.android.gallery3d" to R.drawable.ic_lawn_generic_gallery,
        "com.android.mms" to R.drawable.ic_lawn_messages,
        "com.android.settings" to R.drawable.ic_lawn_generic_settings,
        "com.android.stk" to R.drawable.ic_lawn_sim_toolkit,
        "com.android.vending" to R.drawable.ic_lawn_google_play_store,
        "com.anthropic.claude" to R.drawable.ic_lawn_claude_by_anthropic,
        "com.azure.authenticator" to R.drawable.ic_lawn_google_authenticator,
        "com.bradesco" to R.drawable.ic_lawn_bradesco,
        "com.brave.browser" to R.drawable.ic_lawn_brave,
        "com.c6bank.app" to R.drawable.ic_lawn_google_wallet,
        "com.canva.editor" to R.drawable.ic_lawn_canva,
        "com.discord" to R.drawable.ic_lawn_discord,
        "com.disney.disneyplus" to R.drawable.ic_lawn_disney_plus,
        "com.duolingo" to R.drawable.ic_lawn_duolingo,
        "com.einnovation.temu" to R.drawable.ic_lawn_amazon_shopping,
        "com.facebook.katana" to R.drawable.ic_lawn_facebook,
        "com.facebook.orca" to R.drawable.ic_lawn_messenger,
        "com.github.android" to R.drawable.ic_lawn_github,
        "com.globo.globotv" to R.drawable.ic_lawn_youtube,
        "com.hbo.hbonow" to R.drawable.ic_lawn_youtube,
        "com.wbd.stream" to R.drawable.ic_lawn_youtube,
        "com.soundcloud.android" to R.drawable.ic_lawn_spotify,
        "com.ticktick.task" to R.drawable.ic_lawn_todoist,
        "com.zzkko" to R.drawable.ic_lawn_amazon_shopping,
        "deezer.android.app" to R.drawable.ic_lawn_spotify,
        "dev.imranr.obtainium" to R.drawable.ic_lawn_google_play_store,
        "org.fdroid.fdroid" to R.drawable.ic_lawn_google_play_store,
        "org.thoughtcrime.securesms" to R.drawable.ic_lawn_google_messages,
        "com.google.android.GoogleCamera" to R.drawable.ic_lawn_generic_camera,
        "com.google.android.apps.authenticator2" to R.drawable.ic_lawn_google_authenticator,
        "com.google.android.apps.bard" to R.drawable.ic_lawn_google_gemini,
        "com.google.android.apps.docs" to R.drawable.ic_lawn_google_drive,
        "com.google.android.apps.docs.editors.docs" to R.drawable.ic_lawn_google_docs,
        "com.google.android.apps.docs.editors.sheets" to R.drawable.ic_lawn_google_sheets,
        "com.google.android.apps.maps" to R.drawable.ic_lawn_google_maps,
        "com.google.android.apps.messaging" to R.drawable.ic_lawn_google_messages,
        "com.google.android.apps.nbu.files" to R.drawable.ic_lawn_files_by_google,
        "com.google.android.apps.photos" to R.drawable.ic_lawn_google_photos,
        "com.google.android.apps.recorder" to R.drawable.ic_lawn_generic_voice_recorder_waves,
        "com.google.android.apps.safetyhub" to R.drawable.ic_lawn_personal_safety,
        "com.google.android.apps.tachyon" to R.drawable.ic_lawn_google_meet,
        "com.google.android.apps.translate" to R.drawable.ic_lawn_google_translate,
        "com.google.android.apps.walletnfcrel" to R.drawable.ic_lawn_google_wallet,
        "com.google.android.apps.youtube.music" to R.drawable.ic_lawn_generic_player,
        "com.google.android.calculator" to R.drawable.ic_lawn_generic_calculator_minus_multi_plus_equal,
        "com.google.android.calendar" to R.drawable.ic_lawn_google_calendar,
        "com.google.android.contacts" to R.drawable.ic_lawn_google_contacts,
        "com.google.android.deskclock" to R.drawable.ic_lawn_generic_clock,
        "com.google.android.dialer" to R.drawable.ic_lawn_google_phone,
        "com.google.android.documentsui" to R.drawable.ic_lawn_generic_files,
        "com.google.android.gm" to R.drawable.ic_lawn_gmail,
        "com.google.android.googlequicksearchbox" to R.drawable.ic_lawn_google,
        "com.google.android.keep" to R.drawable.ic_lawn_google_keep,
        "com.google.android.youtube" to R.drawable.ic_lawn_youtube,
        "com.instagram.android" to R.drawable.ic_lawn_instagram,
        "com.instagram.barcelona" to R.drawable.ic_lawn_threads,
        "com.itau" to R.drawable.ic_lawn_itau,
        "com.lemon.lvoverseas" to R.drawable.ic_lawn_capcut,
        "com.linkedin.android" to R.drawable.ic_lawn_linkedin,
        "com.luizalabs.mlapp" to R.drawable.ic_lawn_magalu,
        "com.mercadolibre" to R.drawable.ic_lawn_mercado_libre,
        "com.mercadopago.wallet" to R.drawable.ic_lawn_mercado_pago,
        "com.microsoft.emmx" to R.drawable.ic_lawn_microsoft_edge,
        "com.microsoft.office.excel" to R.drawable.ic_lawn_microsoft_excel,
        "com.microsoft.office.outlook" to R.drawable.ic_lawn_microsoft_outlook,
        "com.microsoft.office.word" to R.drawable.ic_lawn_microsoft_word,
        "com.microsoft.skydrive" to R.drawable.ic_lawn_microsoft_onedrive,
        "com.microsoft.teams" to R.drawable.ic_lawn_microsoft_teams,
        "com.microsoft.xboxone.smartglass" to R.drawable.ic_lawn_xbox,
        "com.miui.gallery" to R.drawable.ic_lawn_generic_gallery,
        "com.motorola.camera3" to R.drawable.ic_lawn_generic_camera,
        "com.netflix.mediaclient" to R.drawable.ic_lawn_netflix,
        "com.niksoftware.snapseed" to R.drawable.ic_lawn_snapseed,
        "com.nu.production" to R.drawable.ic_lawn_nubank,
        "com.openai.chatgpt" to R.drawable.ic_lawn_chatgpt,
        "com.opera.browser" to R.drawable.ic_lawn_opera,
        "com.picpay" to R.drawable.ic_lawn_picpay,
        "com.pinterest" to R.drawable.ic_lawn_pinterest,
        "com.reddit.frontpage" to R.drawable.ic_lawn_reddit,
        "com.roblox.client" to R.drawable.ic_lawn_roblox,
        "com.samsung.android.app.contacts" to R.drawable.ic_lawn_samsung_contacts,
        "com.samsung.android.calendar" to R.drawable.ic_lawn_google_calendar,
        "com.samsung.android.dialer" to R.drawable.ic_lawn_generic_dialer,
        "com.samsung.android.messaging" to R.drawable.ic_lawn_samsung_messages,
        "com.santander.app" to R.drawable.ic_lawn_santander,
        "com.scee.psxandroid" to R.drawable.ic_lawn_playstation_ps,
        "com.sec.android.app.camera" to R.drawable.ic_lawn_generic_camera,
        "com.sec.android.app.clockpackage" to R.drawable.ic_lawn_generic_clock,
        "com.sec.android.app.myfiles" to R.drawable.ic_lawn_generic_files,
        "com.sec.android.app.popupcalculator" to R.drawable.ic_lawn_generic_calculator_minus_multi_plus_equal,
        "com.sec.android.gallery3d" to R.drawable.ic_lawn_generic_gallery,
        "com.shazam.android" to R.drawable.ic_lawn_shazam,
        "com.shopee.br" to R.drawable.ic_lawn_shopee,
        "com.snapchat.android" to R.drawable.ic_lawn_snapchat,
        "com.spotify.music" to R.drawable.ic_lawn_metrolist,
        "com.ss.android.ugc.trill" to R.drawable.ic_lawn_tiktok,
        "com.strava" to R.drawable.ic_lawn_strava,
        "com.taxis99" to R.drawable.ic_lawn_99,
        "com.todoist" to R.drawable.ic_lawn_todoist,
        "com.trello" to R.drawable.ic_lawn_trello,
        "com.twitter.android" to R.drawable.ic_lawn_x,
        "com.ubercab" to R.drawable.ic_lawn_uber,
        "com.valvesoftware.android.steam.community" to R.drawable.ic_lawn_steam,
        "com.waze" to R.drawable.ic_lawn_waze,
        "com.whatsapp" to R.drawable.ic_lawn_whatsapp,
        "com.whatsapp.w4b" to R.drawable.ic_lawn_whatsapp_business,
        "com.x8bit.bitwarden" to R.drawable.ic_lawn_bitwarden,
        "com.zhiliaoapp.musically" to R.drawable.ic_lawn_tiktok,
        "md.obsidian" to R.drawable.ic_lawn_obsidian,
        "notion.id" to R.drawable.ic_lawn_notion,
        "org.mozilla.firefox" to R.drawable.ic_lawn_firefox,
        "org.telegram.messenger" to R.drawable.ic_lawn_exteragram,
        "org.videolan.vlc" to R.drawable.ic_lawn_vlc,
        "tv.twitch.android.app" to R.drawable.ic_lawn_twitch,
    )

    @DrawableRes
    fun resolve(packageName: String, label: String = ""): Int {
        packageMap[packageName]?.let { return it }
        if (packageName.isNotEmpty()) {
            resolvedCache[packageName]?.let { return it }
        }
        val hint = "$packageName $label".lowercase()
        val resolved = when {
            hint.containsAny("camera", "cam", "foto") -> R.drawable.ic_lawn_generic_camera
            hint.containsAny("clock", "alarm", "timer", "relogio", "relógio") -> R.drawable.ic_lawn_generic_clock
            hint.containsAny("calendar", "agenda") -> R.drawable.ic_lawn_google_calendar
            hint.containsAny("dialer", "phone", "telefone", "call") -> R.drawable.ic_lawn_google_phone
            hint.containsAny("messag", "mms", "sms", "chat", "whats", "telegram") -> R.drawable.ic_lawn_google_messages
            hint.containsAny("contact", "people", "contato") -> R.drawable.ic_lawn_google_contacts
            hint.containsAny("mail", "outlook", "inbox") -> R.drawable.ic_lawn_gmail
            hint.containsAny("browser", "chrome", "firefox", "brave", "opera", "web") -> R.drawable.ic_lawn_firefox
            hint.containsAny("music", "audio", "spotify", "podcast", "sound", "música") -> R.drawable.ic_lawn_spotify
            hint.containsAny("video", "youtube", "netflix", "player", "tv", "stream") -> R.drawable.ic_lawn_youtube
            hint.containsAny("photo", "gallery", "galeria", "image") -> R.drawable.ic_lawn_google_photos
            hint.containsAny("map", "nav", "waze", "uber", "99", "gps") -> R.drawable.ic_lawn_google_maps
            hint.containsAny("bank", "banco", "pay", "wallet", "fin", "pix", "inter", "itau", "bradesco", "caixa", "nubank") -> R.drawable.ic_lawn_google_wallet
            hint.containsAny("shop", "store", "vending", "mercado", "amazon", "ifood", "delivery") -> R.drawable.ic_lawn_google_play_store
            hint.containsAny("file", "doc", "drive", "pdf", "arquiv") -> R.drawable.ic_lawn_files_by_google
            hint.containsAny("note", "keep", "nota", "todo", "task") -> R.drawable.ic_lawn_google_keep
            hint.containsAny("setting", "config", "ajust") -> R.drawable.ic_lawn_generic_settings
            hint.containsAny("game", "jogo", "play", "steam", "xbox", "roblox") -> R.drawable.ic_lawn_google_play_games
            else -> R.drawable.ic_lawn_generic_app
        }
        if (packageName.isNotEmpty()) {
            resolvedCache[packageName] = resolved
        }
        return resolved
    }

    private fun String.containsAny(vararg tokens: String): Boolean = tokens.any { this.contains(it) }
}
