# cordova-background-geolocation-katasterjam

Vendored fork of [haylltd/cordova-background-geolocation-plugin](https://github.com/haylltd/cordova-background-geolocation-plugin) version `2.0.8`, in turn derived from `mauron85/cordova-plugin-background-geolocation`. The upstream plugin has been unmaintained since early 2023 and silently breaks on Android 13/14 because the location foreground service no longer satisfies modern OS requirements.

This fork lives under `src-cordova/local-plugins/` and is wired into Cordova via `file:./local-plugins/cordova-background-geolocation-katasterjam` in `src-cordova/package.json`. The original `plugins/` directory is gitignored, so vendored sources live here.

## Patches applied

### Android 14 (API 34) — foreground service type
- `plugin.xml`: add `FOREGROUND_SERVICE_LOCATION` permission. The bundled `<service>` declaration already had `android:foregroundServiceType="location"`, but without the matching permission the service throws `SecurityException: Starting FGS with type location requires permission FOREGROUND_SERVICE_LOCATION`.
- `LocationServiceImpl.java`: `startForeground(id, notification)` calls now go through `ServiceCompat.startForeground(this, id, notification, FOREGROUND_SERVICE_TYPE_LOCATION)` so the type is asserted at runtime on Android 10+.

### Android 13 (API 33) — runtime notification permission
- `plugin.xml`: add `POST_NOTIFICATIONS`. Without it the foreground-service notification is silently suppressed and the service is killed within seconds.
- App-side: `location-store.js` requests this at runtime via `cordova-plugin-diagnostic` before calling `BackgroundGeolocation.start()`.

### Android 13 — exported broadcast receivers
- All `registerReceiver(...)` call sites that do not explicitly pass `Context.RECEIVER_NOT_EXPORTED` (or `RECEIVER_EXPORTED`) crash on API 33+ targeting `targetSdk >= 33`.
- Patched: location-status receiver, sync receiver, notification action receiver.

### Android 10 (API 29) — background location & activity recognition
- `plugin.xml`: add `ACCESS_BACKGROUND_LOCATION` and `android.permission.ACTIVITY_RECOGNITION` (replaces the old `com.google.android.gms.permission.ACTIVITY_RECOGNITION` which is now ignored).
- App-side: `ACCESS_BACKGROUND_LOCATION` is requested in a separate runtime prompt **after** `ACCESS_FINE_LOCATION` is granted, per Android's "Allow all the time" flow.

### Misc cleanup
- Drop the bogus `<uses-permission android:name="android.hardware.location" />` line from the upstream config — that should be `<uses-feature>`, not `<uses-permission>`.

### Kotlin stdlib unification (cordova-android 13 / AGP 8)
- AGP 8 + cordova-android 13 ship Kotlin stdlib 1.8.22, which absorbed the old `kotlin-stdlib-jdk7` / `-jdk8` artefacts. Other plugins still pull `kotlin-stdlib-jdk{7,8}:1.6.0`, which collides with the unified jar (`Duplicate class kotlin.collections.jdk8.CollectionsJDK8Kt`).
- `android/dependencies.gradle` excludes the old splits via `configurations.configureEach { exclude ... }`. We tried `resolutionStrategy.eachDependency { useTarget ... }` first — under AGP 8's variant-aware resolver it didn't fire reliably. Outright exclusion works because Kotlin 1.8+ subsumed the jdk7/jdk8 split classes into the main stdlib.

### Android 14 (UPSIDE_DOWN_CAKE) — implicit-intent + FLAG_MUTABLE PendingIntents
- targetSdk 34 throws `IllegalArgumentException: Targeting U+ disallows creating or retrieving a PendingIntent with FLAG_MUTABLE, an implicit Intent` when the plugin's stationary alarm / activity-recognition / single-update PendingIntents are constructed.
- All five PendingIntent.getBroadcast call sites (4 in `DistanceFilterLocationProvider`, 1 in `ActivityRecognitionLocationProvider`) now `.setPackage(mContext.getPackageName())` on their Intent so the PI is explicit, which is what Android 14 requires when keeping FLAG_MUTABLE.

### Notification "Stop" action button
- Added a `Stop` action to the foreground-service notification so the user can stop tracking without unlocking the phone.
- `LocationServiceIntentBuilder.@interface CommandId` was made `public` so `NotificationHelper` (different package) can reference `CommandId.STOP`.
- The action's `PendingIntent` is `getService` with `FLAG_IMMUTABLE`, routed to `LocationServiceImpl` via the existing intent builder. The service's `processCommand(STOP)` then drives the normal shutdown path; the JS-side `'stop'` event listener finalizes the track as `completed`.
- Label is loaded from string resource `plugin_bgloc_stop_label` (defaults to "Ustavi" — Slovenian for Stop).

## Versioning

`2.0.8-katasterjam.<n>` where `<n>` increments per substantive patch round. Bump it when you change Java source or `plugin.xml`; that forces Cordova to rebuild rather than reuse a stale `platforms/` cache.

## Reinstall after editing

```bash
cd src-cordova
cordova plugin rm cordova-background-geolocation-katasterjam || true
cordova plugin add ./local-plugins/cordova-background-geolocation-katasterjam --link
# --link symlinks (when supported); on Windows you may need to drop --link
```

If the platform cache misbehaves, nuke and rebuild:

```bash
rm -rf platforms/android plugins
cordova platform add android
```

## Upstream sync

Should the upstream plugin ever revive, diff against this folder and re-apply patches. The patch boundaries are deliberately surgical (manifest entries, `startForeground` call sites, `registerReceiver` flags) to make rebasing tractable.
