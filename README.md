# Slash — Social Media Agency App (Android)

**CUT THROUGH THE NOISE.**
Innovation · Strategy · Progress · Impact

Slash is the Android app for the Slash social media agency: a premium
black-and-white, mobile-first app to run the agency from your phone.

## Features

- **Accounts** — create an account (full name, email or phone, password,
  work sector/role) and log in/out. Multiple accounts can exist on the same
  phone (e.g. the 3 core team members), each with its own separate app data.
  Passwords are stored hashed (salted SHA-256), never in plain text. You stay
  logged in across restarts until you log out from the **Me** (profile) tab.
- **Home dashboard** — premium hero with personal greeting, key-number
  cards (active clients, open tasks, content planned, pending payments,
  agency balance), quick actions, today's focus (open tasks + planned
  content), platform performance with growth, core team preview and a
  finance snapshot.
- **Platform categories** — Facebook, YouTube, TikTok and Instagram, each
  tracking **views, likes, comments and shares** (YouTube **subscribers**,
  followers on the others). Add page/channel accounts, record dated metric
  entries, and see totals, growth and full history.
- **Core Team** — 3 editable core-member slots (name + work sector).
- **Clients** — brand, contact, platform, package, monthly fee, status.
- **Work** — task board (To Do → In Progress → Done, assigned to a core
  member) and a content pipeline (Idea → In Production → Scheduled →
  Published).
- **Auto-update** — on launch (and via **Me → Check for Updates**) the app
  checks the latest GitHub Release of this repository; if a newer version
  exists it offers an in-app Update button that downloads the release APK
  and installs it over the current app, keeping accounts and data. This is
  the only feature that uses the internet (INTERNET permission); everything
  else works fully offline.
- **Finance** — income, expenses, balance and pending payments
  (mark pending as received when paid).

All data is stored **on-device only** (WebView localStorage). The app starts
empty — no demo business data.

> **Accounts are stored on-device only** — there is no cloud/server yet, so
> each phone has its own accounts and data. An account created on one phone
> does not exist on another phone, and uninstalling the app removes its
> accounts and data. Cloud sync would need a backend in a future version.

## Install

Download `Slash.apk` (from GitHub Releases, once published) and open it on
an Android phone (Android 7.0 / API 24 or newer). Allow "install from this
source" if Android asks. The APK is debug-signed, which is fine for direct
install; it is not a Play Store build.

## Build from source

Requirements: **JDK 17** and the **Android SDK** with
`platforms;android-34` and `build-tools;34.0.0`. No Gradle needed.

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./build.sh                 # writes build/Slash.apk
./build.sh path/to/out.apk # or choose the output path
```

The script compiles resources with `aapt2`, compiles the single Java
activity, dexes with `d8`, zipaligns, and signs with a locally generated
debug keystore (`build/debug.keystore`, gitignored).

## Project layout

```
app/src/main/AndroidManifest.xml          package com.slash.agency
app/src/main/java/com/slash/agency/       MainActivity (WebView shell)
app/src/main/assets/index.html            full app UI + logic
app/src/main/assets/logo.png              Slash brand logo
app/src/main/res/                         theme, strings, launcher icons
build.sh                                  one-command APK build
```

## Notes

- Package id: `com.slash.agency`, version 1.2 (code 3), minSdk 24,
  targetSdk 34. Version 1.1 added the account system (sign up / log in /
  profile / log out, per-account data); version 1.2 redesigns the Home
  screen (premium hero with greeting, key-number cards, quick actions,
  today's focus, platform performance with growth, core team preview and
  finance snapshot). Updates install over earlier versions and keep
  accounts and data.
- To publish updates that install over this build, keep signing with the
  same keystore. For the Play Store, create a proper release keystore and
  an AAB build.
