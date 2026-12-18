# What tracker companies say their kits collect

Used by `App/Sources/Report/TrackerProfiles.swift` (Tracker page, "What X says it collects").
Read 2026-12-19. Only facts from each company's own Apple privacy manifest (PrivacyInfo.xcprivacy) or own
disclosure page are used, in our own words. A company with no published list gets none in the app.
"Tracks" is set only where the company's own declaration says the data is used for tracking or
cross-site/app ad targeting.

No app on the device can see what another app actually sends: connections are encrypted (App Transport
Security), and Apple's App Privacy Report records only the domain, times, hit count, who started it and the
domain owner (https://developer.apple.com/documentation/network/inspecting-app-activity-data ;
https://support.apple.com/en-us/102188). The app's own App Store "App Privacy" section is the developer's
declaration, including its SDKs (https://developer.apple.com/app-store/app-privacy-details/).
After "Ask App Not to Track" the ad ID reads as zeros
(https://developer.apple.com/documentation/adsupport/asidentifiermanager/advertisingidentifier).

| Company (app name) | Source |
|---|---|
| Google Ads | https://developers.google.com/admob/ios/privacy/data-disclosure |
| Meta Ads | https://developers.facebook.com/blog/post/2022/07/18/resources-for-completing-app-store-data-practice-questionnaires-apps-facebook-or-audience-network-sdk |
| Unity Ads | https://docs.unity.com/en-us/grow/ads/privacy/apple-privacy-survey |
| ironSource | https://docs.unity.com/en-us/grow/levelplay/sdk/ios/apple-privacy-questionnaire |
| Chartboost | https://docs.chartboost.com/en/monetization/integrate/ios/privacy-manifest/ (tracking flag left off: Chartboost's pages disagree) |
| AdColony | https://docs.digitalturbine.com/dt-fairbid/privacy/apples-app-privacy-details |
| TikTok Ads (Pangle) | https://github.com/bytedance/AdsGlobalPackage (PAGAdSDK.bundle/PrivacyInfo.xcprivacy) ; https://www.pangleglobal.com/integration/app-privacy-details |
| X Ads / X | https://docs.x.com/x-ads-api/measurement/app-conversions |
| Smaato | https://developers-brand.verve.com/docs/ios17-privacy-manifest-file-3 ; https://smaato.com/privacy/ |
| Criteo | https://www.criteo.com/privacy/corporate-privacy-policy/ |
| Taboola | https://policies.taboola.com/privacy-policy/ |
| Outbrain | https://www.outbrain.com/privacy/ |
| Magnite | https://www.magnite.com/legal/advertising-technology-privacy-policy/ |
| Moat | Oracle ended its advertising business, Moat included, 2024-09-30 |
| Google Analytics | https://support.google.com/analytics/answer/10285841 ; https://support.google.com/analytics/answer/11582702 |
| Google Firebase | https://firebase.google.com/docs/ios/app-store-data-collection |
| Google Tag Manager | https://support.google.com/tagmanager/answer/9323295 |
| Meta | https://github.com/facebook/facebook-ios-sdk (FBSDKCoreKit/PrivacyInfo.xcprivacy) ; https://developers.facebook.com/docs/app-events/automatic-event-collection-detail/ |
| Adjust | https://github.com/adjust/ios_sdk (Adjust/PrivacyInfo.xcprivacy) ; https://help.adjust.com/en/article/submit-privacy-details-to-apple |
| AppsFlyer | https://github.com/AppsFlyerSDK/AppsFlyerFramework (Resources/PrivacyInfo.xcprivacy) ; https://support.appsflyer.com/hc/en-us/articles/207032086 |
| Branch | https://github.com/BranchMetrics/ios-branch-deep-linking-attribution (Sources/Resources/PrivacyInfo.xcprivacy) |
| Kochava | https://github.com/Kochava/Apple-SwiftPackage-KochavaTracking-XCFramework |
| Singular | https://github.com/singular-labs/Singular-iOS-SDK (Sources/Singular/PrivacyInfo.xcprivacy) |
| OneSignal | https://github.com/OneSignal/OneSignal-iOS-SDK |
| Amplitude | https://github.com/amplitude/Amplitude-Swift (PrivacyInfo.xcprivacy) ; https://amplitude.com/docs/sdks/analytics/ios/ios-swift-sdk/instrument-and-configure |
| Mixpanel | https://docs.mixpanel.com/docs/data-structure/property-reference/default-properties |
| Segment | https://github.com/segmentio/analytics-swift (Sources/Segment/Resources/PrivacyInfo.xcprivacy) |
| Braze | https://github.com/braze-inc/braze-swift-sdk (BrazeKitResources/Resources/PrivacyInfo.xcprivacy) |
| TikTok | https://github.com/tiktok/tiktok-business-ios-sdk (README.md, TikTokDeviceInfo.m) |
| Comscore | https://www.comscore.com/About/Privacy-Policy |
| Flurry | https://flurry.com/blog/flurry-guidance-apple-app-privacy-details (2020) |
| Snap | https://businesshelp.snapchat.com/s/article/app-privacy-labels ; https://developers.snap.com/api/marketing-api/Conversions-API/Parameters |
| Email click tracking (Amazon SES) | https://docs.aws.amazon.com/ses/latest/dg/faqs-metrics.html |

No usable published list (the app says so instead of guessing): AppLovin, Vungle, InMobi, Xandr, PubMatic.
Re-check each source when the tables change, and at least every six months.
