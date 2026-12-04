package com.malikora.livetv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject

private val PageBg = Color(0xFF090D12)
private val CardBg = Color(0xFF151D25)
private val Accent = Color(0xFFE53935)
private val Green = Color(0xFF20B56B)
private val TextMain = Color(0xFFF5F7FA)
private val TextMuted = Color(0xFF9BA8B5)

data class TvChannel(
    val id: String,
    val name: String,
    val category: String,
    val streamUrl: String,
    val authorized: Boolean,
    val description: String,
    val youtubeVideoId: String = ""
) {
    val isPlayable: Boolean get() = authorized && streamUrl.isNotBlank()
    val isYouTubePlayable: Boolean
        get() = youtubeVideoId.matches(Regex("[A-Za-z0-9_-]{11}"))
}

private fun loadChannelCatalog(context: android.content.Context): List<TvChannel> {
    return try {
        val json = context.assets.open("channels.json").bufferedReader().use { it.readText() }
        val entries = JSONObject(json).getJSONArray("channels")
        List(entries.length()) { index ->
            val item = entries.getJSONObject(index)
            TvChannel(
                id = item.getString("id"),
                name = item.getString("name"),
                category = item.getString("category"),
                streamUrl = item.optString("streamUrl", ""),
                authorized = item.optBoolean("authorized", false),
                description = item.optString("description", "Official stream permission is pending."),
                youtubeVideoId = item.optString("youtubeVideoId", "")
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MalikoraApp() }
    }
}

@Composable
fun MalikoraApp() {
    var showIntro by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<TvChannel?>(null) }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("All") }
    val context = LocalContext.current
    val channels = remember { loadChannelCatalog(context) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = PageBg, surface = CardBg, primary = Accent,
        secondary = Green, onBackground = TextMain, onSurface = TextMain
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = PageBg) {
            when {
                showIntro -> IntroScreen { showIntro = false }
                selected != null -> PlayerScreen(channel = selected!!, onBack = { selected = null })
                else -> {
                    val filtered = channels.filter {
                        (category == "All" || it.category == category) &&
                            it.name.contains(query, ignoreCase = true)
                    }
                    HomeScreen(
                        query = query,
                        onQuery = { query = it },
                        category = category,
                        onCategory = { category = it },
                        channels = filtered,
                        onSelect = { selected = it }
                    )
                }
            }
        }
    }
}

@Composable
private fun IntroScreen(onContinue: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(PageBg).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("MALIKORA", color = TextMain, fontSize = 34.sp, fontWeight = FontWeight.Black)
        Text("LIVE TV", color = Accent, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(38.dp))
        Text("Developed & Designed by", color = TextMuted, fontSize = 15.sp)
        Text("Muhammad Rehan Malik", color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("03148957299", color = Green, fontSize = 17.sp)
        Spacer(Modifier.height(42.dp))
        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(containerColor = Accent),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("CONTINUE", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun HomeScreen(
    query: String,
    onQuery: (String) -> Unit,
    category: String,
    onCategory: (String) -> Unit,
    channels: List<TvChannel>,
    onSelect: (TvChannel) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("MALIKORA", color = TextMain, fontSize = 25.sp, fontWeight = FontWeight.Black)
                Text("LIVE TV", color = Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Surface(color = Color(0xFF153426), shape = RoundedCornerShape(20.dp)) {
                Text("● LIVE", color = Green, modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search channels", color = TextMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Accent, unfocusedBorderColor = CardBg,
                focusedTextColor = TextMain, unfocusedTextColor = TextMain
            )
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "News", "Entertainment", "Sports", "Kids").forEach { item ->
                FilterChip(
                    selected = category == item,
                    onClick = { onCategory(item) },
                    label = { Text(item, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Accent,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("TV CHANNELS", color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text("Choose a channel to open its in-app player.", color = TextMuted, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
            items(channels) { channel ->
                Row(
                    modifier = Modifier.fillMaxWidth().background(CardBg, RoundedCornerShape(14.dp))
                        .clickable { onSelect(channel) }.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(46.dp).background(Color(0xFF263442), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) { Text(channel.name.take(2).uppercase(), color = Green, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(channel.name, color = TextMain, fontWeight = FontWeight.SemiBold)
                        Text(channel.category, color = TextMuted, fontSize = 12.sp)
                    }
                    Text("OPEN  ›", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PlayerScreen(channel: TvChannel, onBack: () -> Unit) {
    val context = LocalContext.current
    var playerError by remember { mutableStateOf<String?>(null) }
    val player = remember(channel) {
        ExoPlayer.Builder(context).build().apply {
            if (channel.isPlayable && !channel.isYouTubePlayable) {
                setMediaItem(MediaItem.fromUri(channel.streamUrl))
                prepare()
                playWhenReady = true
            }
            addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    playerError = error.localizedMessage ?: "Unable to play this stream."
                }
            })
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }

    Column(Modifier.fillMaxSize().background(PageBg)) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextMain) }
            Text(channel.name, color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            when {
                channel.isYouTubePlayable -> {
                    YouTubeEmbed(
                        videoId = channel.youtubeVideoId,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                channel.isPlayable -> {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { viewContext -> PlayerView(viewContext).apply { this.player = player } },
                        update = { it.player = player }
                    )
                }
                else -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text("OFFICIAL LIVE STREAM NOT CONFIGURED", color = Accent, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(channel.description, color = TextMuted, fontSize = 13.sp)
                    }
                }
            }
        }
        Column(Modifier.padding(20.dp)) {
            Text(channel.name, color = TextMain, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(channel.category, color = Green, fontSize = 13.sp)
            if (playerError != null) {
                Spacer(Modifier.height(12.dp))
                Text("Playback error: $playerError", color = Accent, fontSize = 13.sp)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                when {
                    channel.isYouTubePlayable -> "Playing through the official YouTube embedded player. YouTube controls, branding and ads remain available."
                    channel.isPlayable -> "Playing with the built-in Android player."
                    else -> "Add a verified official YouTube live video ID (with embedding enabled), or an authorized direct stream, to activate this channel."
                },
                color = TextMuted, fontSize = 13.sp
            )
        }
    }
}



private fun android.content.Context.findActivity(): android.app.Activity? {
    var current: android.content.Context = this
    while (current is android.content.ContextWrapper) {
        if (current is android.app.Activity) return current
        current = current.baseContext
    }
    return current as? android.app.Activity
}

@Composable
private fun YouTubeEmbed(videoId: String, modifier: Modifier = Modifier) {
    val safeId = remember(videoId) {
        if (videoId.matches(Regex("[A-Za-z0-9_-]{11}"))) videoId else ""
    }

    AndroidView(
        modifier = modifier,
        factory = { viewContext ->
            WebView(viewContext).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = true
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                webViewClient = WebViewClient()
                webChromeClient = object : WebChromeClient() {
                    private var fullscreenView: View? = null
                    private var fullscreenCallback: CustomViewCallback? = null
                    private var previousSystemUiVisibility: Int = 0

                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                        if (view == null) return
                        if (fullscreenView != null) {
                            callback?.onCustomViewHidden()
                            return
                        }
                        val activity = viewContext.findActivity()
                        val decor = activity?.window?.decorView as? android.widget.FrameLayout
                        if (decor == null) {
                            callback?.onCustomViewHidden()
                            return
                        }
                        fullscreenView = view
                        fullscreenCallback = callback
                        previousSystemUiVisibility = decor.systemUiVisibility
                        decor.addView(
                            view,
                            android.widget.FrameLayout.LayoutParams(
                                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                                android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                            )
                        )
                        decor.systemUiVisibility = (
                            View.SYSTEM_UI_FLAG_FULLSCREEN or
                                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            )
                    }

                    override fun onHideCustomView() {
                        val activity = viewContext.findActivity()
                        val decor = activity?.window?.decorView as? android.widget.FrameLayout
                        fullscreenView?.let { decor?.removeView(it) }
                        fullscreenView = null
                        fullscreenCallback?.onCustomViewHidden()
                        fullscreenCallback = null
                        decor?.systemUiVisibility = previousSystemUiVisibility
                    }
                }
                setBackgroundColor(android.graphics.Color.BLACK)
                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                // YouTube requires an HTTP Referer from Android WebView.
                // Send the app package identity explicitly on the top-level embed request.
                val embedUrl = "https://www.youtube.com/embed/$safeId?autoplay=0&controls=1&playsinline=1&rel=0&fs=1"
                val headers = mapOf("Referer" to "https://com.malikora.livetv")
                loadUrl(embedUrl, headers)
            }
        },
        update = { webView ->
            // The WebView is created for this selected channel; no external URL is accepted here.
        },
        onRelease = { webView ->
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.removeAllViews()
            webView.destroy()
        }
    )
}
