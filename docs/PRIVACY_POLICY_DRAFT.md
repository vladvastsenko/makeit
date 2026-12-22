# MakeIt — Release privacy policy (draft; verify before public deployment)
Developer: Vladi MTV, Finland. Contact: info@vladi.fi. Android package: fi.vladi.makeit.

MakeIt is a family-oriented creative tool for creating printable patterns, coloring pages and slot-assembled models. There is no MakeIt account or registration. An Android-validated internet connection is currently required.

## Your creative content
Your selected images, drawings, project names, optional greeting name, settings and saved drafts are handled locally in the app. Image analysis and PDF generation are executed on your device. The app does not intentionally send them to our servers or to advertising providers. Images are selected through the Android picker; when you export a PDF or a project backup, you select the destination (which may be controlled by another provider). That provider's privacy terms then apply. Delete projects through My Projects, clear the greeting name in settings, or clear app storage/uninstall to delete local in-app data. Exported files and original gallery images remain under your control.

## Age and advertisements
This draft release implements a neutral age-range selection before the ad SDK is enabled. The selected age group is held only in the current app process (not stored on disk); no date of birth or exact age is requested. To change it, close the app using the age-range setting and reopen it. Children, teenagers and users who choose not to answer do not receive ad requests from the app. Adults may receive family-rated advertising, controlled by Google consent settings. The Android advertising ID permission is removed in the app manifest. Device and network information such as IP address (which can estimate general location), SDK interactions, performance/diagnostics and device identifiers other than the advertising ID may be processed by Google when adult advertising is enabled; exact SDK disclosure and merged release manifest must be checked before publishing. Google uses this information for advertising, measurement, security and abuse prevention. See https://policies.google.com/privacy and https://developers.google.com/admob/android/privacy/play-data-disclosure.
Adult users can manage applicable advertising consent via Privacy options in Settings. Users do not need to grant advertising consent to create projects.

## Requests
For questions about this notice, children's privacy or exercise of personal data rights, contact info@vladi.fi. Contact messages are processed only to respond to the request and retained as needed to resolve it and meet applicable obligations. Users in the EU/EEA may contact their competent data protection authority; in Finland, https://tietosuoja.fi/en/.

## Publication checklist
- Confirm final Android build has no app-triggered UMP or ad requests for under-18/unknown age; the CI UI smoke checks explicit request entry points, not Google Play Services network traffic. Verify network behavior in release testing and confirm no third-party mediation.
- Confirm merged manifest removes AD_ID and phone permissions, exact SDK version and certified status, and that no third-party mediation is enabled for MakeIt.
- Confirm official Data Safety disclosures (Google SDK data categories, collection/sharing, encryption in transit, retention/deletion).
- Publish a final localized policy at https://vladi.fi/makeit/privacy/ and verify it opens from Settings and publicly; update Play Console.
- Declare both child and older audiences honestly; complete Families/ads and content-rating forms. Do not send public release until all checks pass.
