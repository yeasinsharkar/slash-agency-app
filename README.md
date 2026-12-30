# SLASH — Social Media Growth Agency App (Android)

**CUT THROUGH THE NOISE.** · Innovation · Strategy · Progress · Impact

Premium black & white (silver accent) agency operating system for Android:
Client Portal + Team Workspace + Super Admin Control, in one standalone app.

## Features (v1.3)

- **Accounts & roles** — first account becomes **Super Admin**; **Core Team**
  (Admin 02 / Admin 03) join with a Super Admin invite code; **Clients** sign
  up freely. Login, create account, forgot/reset password with a one-time
  recovery code, remember me, secure logout, profile setup, password change,
  connected social accounts, billing info, account security, delete account.
  Google Login / Email Verification / 2FA are shown as coming soon (they need
  external provider credentials). Passwords are salted + hashed, never plain.
- **The 3 Main — Core Team** — dedicated prominent section for the 3 main
  people who run and work on SLASH (Super Admin, Admin 02, Admin 03).
  Name and work sector slots are kept **blank and editable** until the team
  fills them in; also bio, contact, avatar style, permissions, assigned
  orders/tasks and workload, internal notes. Previewed on Home.
- **Client dashboard** — total/active/pending/completed orders, total
  spending, wallet balance, recent orders/activity, notifications, quick
  service access, total growth chart and platform grid (real data only).
- **Service catalog** — Facebook (Page/Post Likes, Comments, Shares, Video
  Views, Page Followers, Engagement), YouTube (Likes, Comments, Shares,
  Views, Subscribers, Engagement), TikTok (Likes, Comments, Shares, Views,
  Followers), Instagram (Post Likes, Comments, Shares, Reel Views, Followers,
  Profile Engagement). Presented as legitimate, platform-compliant marketing
  services with eligibility, requirements, delivery terms and packages in BDT
  (admin-editable). No artificial engagement or prohibited automation.
- **Orders** — create order (platform, service, public URL, package,
  requirements, reference link, coupon), order IDs (`SLS-####`), filters,
  details, timeline, progress updates, client/admin messages, refund requests.
  Status flow: NEW → PENDING → APPROVED → PROCESSING → IN PROGRESS →
  COMPLETED, plus ON HOLD / CANCELLED / REJECTED / REFUND REQUESTED / REFUNDED.
- **Payments & wallet** — **bKash** and **Nagad** manual merchant flow: admin
  sets receiving numbers; client pays, submits sender number + Transaction ID;
  payment stays VERIFYING until an admin verifies it (never auto-confirmed
  from a client-submitted TrxID; duplicate TrxIDs blocked; PIN/OTP never
  asked or stored). **Binance is shown as currently unavailable** (Bangladesh
  compliance). Wallet is internal order credit only — not withdrawable or
  transferable. Payment history, receipts, invoices, pending payments,
  refund requests, coupons/promo codes.
- **Admin panel** — sidebar-style dashboard (light overview cards, monthly
  revenue + daily sales charts, top platforms), payment verification queue +
  merchant settings, service management (add/edit/delete/enable, pricing,
  packages), client management/CRM (create/edit/suspend/activate, notes,
  spending), order management (assign, status, delivery proof, refunds),
  financial management (revenue/expenses/net profit, ledger, CSV export),
  marketing (coupons, announcements/campaigns, referrals), support tickets,
  analytics & reports, activity logs, app management (banner, about, contact,
  FAQ, privacy/terms, maintenance mode, announcement), backup export/restore.
- **Team workspace** — tasks, content pipeline, projects, social metrics
  tracking (FB/YT/TikTok/IG accounts + dated views/likes/comments/shares,
  subscribers/followers, growth), finance ledger.
- **Notifications & support** — in-app notification center (order, payment,
  support, announcements), live-chat style tickets, FAQ, contact agency.
- **Auto-update** — checks GitHub Releases on launch and via
  Profile → Check for Updates; installs the new APK over the current app,
  keeping accounts and data.

All data is stored **on-device only** (WebView localStorage) in modules
mirroring the blueprint tables (users, team, clients, services, orders,
payments, transactions, wallets, invoices, coupons, notifications, tickets,
projects, tasks, activity logs, settings). v1.2 accounts/data migrate
automatically. There is no cloud/server yet: each phone has its own accounts
and data, live bKash/Nagad gateway APIs need merchant credentials, and
uninstalling removes local data.

## Install

Download `Slash.apk` from GitHub Releases and open it on an Android phone
(Android 7.0 / API 24 or newer). Allow "install from this source" if Android
asks. The APK is debug-signed for direct install; it is not a Play Store build.
Updates install over the previous version and keep accounts/data.

## Build from source

Requirements: **JDK 17** and the **Android SDK** with
`platforms;android-34` and `build-tools;34.0.0`. No Gradle needed.

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./build.sh            # writes build/Slash.apk
./build.sh /path/to/Slash.apk
```

Keep `build/debug.keystore` safe: future updates must be signed with the same
key to install over existing installs. It is gitignored and never uploaded.
