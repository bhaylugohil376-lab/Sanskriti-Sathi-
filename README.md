Sanskriti Sathi🇮🇳


Sanskriti Sathi — Instagram-style final project
This project is a Firebase-free Android app shell aligned to the approved 24-screen Instagram-style reference.
Approved 24-screen reference
INSTAGRAM_STYLE_FINAL_REFERENCE.png
Screens covered:
Splash / Welcome
Login
Home Feed
Reels
Create Reel
Reel Editor
Profile
Professional Dashboard
Edit Profile
Messages / keyboard-resize chat
Chat List
Explore / Categories
Reel Upload Options
Audio Selection
Filters
Profile Posts/Reels/Tagged tabs
Notifications
Settings
Create Post
Search
Like / Comment / Share
Bottom Navigation
Dark Mode
About / App Info
Backend
Supabase authentication/database remains configured through SupabaseConfig.
Firebase dependencies and Firebase-backed Java code are not present in this project snapshot.
All app media is stored in Supabase Storage. Reels use the public `reels` bucket, profile photos use `avatars`, and Posts/Stories use their dedicated Supabase Storage buckets. No Backblaze B2 integration is used.
Reels
Vertical RecyclerView + PagerSnapHelper.
Media3 / ExoPlayer.
texture_view PlayerView.
Player pause/release lifecycle handling.
Detailed playback errors in Logcat.
Like, comment, share and delete actions.
Build note
The supplied project does not include the Gradle wrapper executable/JAR. Open it in Android Studio and let Android Studio regenerate/sync the Gradle wrapper before building.
Media storage notes
Reel.java uses Gson @SerializedName; Gson is included in app/build.gradle.
Reel videos are uploaded directly to Supabase Storage and public Storage URLs are stored in `public.reels.video_url`.
Profile photos are uploaded to the `avatars` bucket; Posts and Stories use their Supabase Storage buckets.
SupabaseConfig is intentionally unchanged.
Android Studio can import the project and sync Gradle normally.
