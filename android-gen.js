// Generates the Android (TWA) project in ./android from twa-manifest settings, without bubblewrap's prompts.
const path = require("path");
const core = require("C:/Users/User/tools/npm-global/node_modules/@bubblewrap/cli/node_modules/@bubblewrap/core");
(async () => {
  const dir = path.join(__dirname, "android");
  const m = new core.TwaManifest({
    packageId: "io.github.kostakhrizman.maosim",
    host: "kostakhrizman.github.io",
    name: "Ma Osim",
    launcherName: "Ma Osim",
    display: "standalone",
    orientation: "portrait",
    themeColor: "#FFFFFF",
    themeColorDark: "#FFFFFF",
    navigationColor: "#FFFFFF",
    navigationColorDark: "#000000",
    navigationDividerColor: "#FFFFFF",
    navigationDividerColorDark: "#000000",
    backgroundColor: "#FFFFFF",
    enableNotifications: false,
    startUrl: "/ma-osim/?app=2",
    iconUrl: "https://kostakhrizman.github.io/ma-osim/icon-512.png",
    maskableIconUrl: "https://kostakhrizman.github.io/ma-osim/icon-maskable-512.png",
    webManifestUrl: "https://kostakhrizman.github.io/ma-osim/manifest.webmanifest",
    fullScopeUrl: "https://kostakhrizman.github.io/ma-osim/",
    splashScreenFadeOutDuration: 300,
    signingKey: { path: path.join(dir, "release.keystore").replace(/\\/g, "/"), alias: "maosim" },
    appVersionCode: 2,
    appVersion: "2",
    shortcuts: [],
    generatorApp: "bubblewrap-cli",
    fallbackType: "customtabs",
    features: {},
    enableSiteSettingsShortcut: true,
    isChromeOSOnly: false,
    isMetaQuest: false,
    minSdkVersion: 21,
    fingerprints: [],
    additionalTrustedOrigins: [],
    retainedBundles: [],
    protocolHandlers: [],
    fileHandlers: []
  });
  const errs = m.validate && m.validate();
  if (errs) { console.error("invalid:", errs); process.exit(1); }
  await new core.TwaGenerator().createTwaProject(dir, m, new core.ConsoleLog("gen"));
  await m.saveToFile(path.join(dir, "twa-manifest.json"));
  console.log("generated", dir);
})().catch(e => { console.error(e); process.exit(1); });
