# Glass Lock & Home Screen

A frosted-glass lock screen and home screen in vanilla HTML, CSS and JavaScript. No build step, no dependencies.

## Run it
Open `index.html` in a browser, or serve the folder:
```bash
python3 -m http.server 8000   # then visit http://localhost:8000
```

## Structure
```
index.html     markup for both modes, mode pill, settings drawer
css/style.css  tokens, glass utility, layouts, breakpoints
js/app.js      clock, gauges, battery, media player, settings, persistence
```

## Features
- Stacked 24h/12h hero clock in tinted glass, updating every second
- Live date, editable weather, activity rings with editable stats
- Two arc gauges; the device gauge follows `navigator.getBattery()` where supported, otherwise a slider
- Simulated media player: 4 tracks, previous/play/next, progress bar
- Swipe up (or tap) on the lock screen to open the home screen with its app grid
- Settings drawer: 3 built-in wallpapers or an upload, blur 0–30px, accent colour, clock format
- All settings persist in `localStorage`; uploaded wallpapers are saved when they fit the browser quota
- Responsive at under 480px, 768px and over 1024px; honours `prefers-reduced-motion`

## Notes
- Safari needs `-webkit-backdrop-filter`, which is already included.
- Built-in wallpapers are CSS gradients, so no image files are needed.
- Google Fonts (Outfit) loads online and falls back to system sans-serif offline.

## Deploy to GitHub Pages
1. Push this folder to a GitHub repository.
2. Go to **Settings → Pages**.
3. Under **Build and deployment**, choose **Deploy from a branch**, then `main` and `/ (root)`.
4. Save. The site appears at `https://<user>.github.io/<repo>/` within a minute or two.

## Install on Android (PWA)
1. Open the GitHub Pages link in **Chrome** on the phone.
2. Tap **⋮ → Install app** (or **Add to Home screen**).
3. Launch it from the home screen. It runs full-screen and works offline after the first load.

## Build an APK
1. Go to [pwabuilder.com](https://www.pwabuilder.com), paste your GitHub Pages URL and press **Start**.
2. Choose **Package for stores → Android** and download the package.
3. Upload the `.apk` to a GitHub **Release** so people can download it, and enable "Install unknown apps" on the phone to sideload it.
