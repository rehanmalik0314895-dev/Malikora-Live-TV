# Malikora Live TV

A native Android TV-streaming app built with Kotlin, Jetpack Compose, and AndroidX Media3 ExoPlayer.

## Current development status
- Native Android app and in-app player screen are implemented.
- HLS playback support is included through Media3.
- Channel information is loaded from `app/src/main/assets/channels.json`.
- Channel entries are visible in the app, but none are activated until the broadcaster has expressly authorized in-app playback and supplied a direct stream URL.
- The first successful debug APK was built in GitHub Actions.

## Updating the channel catalogue
Edit `app/src/main/assets/channels.json`. Each channel has:
- `id`: stable channel identifier
- `name`: display name
- `category`: app category
- `streamUrl`: direct HLS playlist URL supplied for authorized app use
- `authorized`: set to `true` only when written permission covers playback inside this app
- `description`: message shown while the stream is not enabled

Do not copy a website's internal media URL, extract protected streams, bypass geographic restrictions, or use third-party IPTV playlists. A public live webpage does not itself grant permission to redistribute or integrate its stream in another app.

## Playback
The app uses AndroidX Media3 ExoPlayer and the HLS module. A valid, authorized direct HLS URL is required for in-app playback.

## Developer credit
Developed & Designed by Muhammad Rehan Malik
Contact: 03148957299
