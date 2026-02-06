# PWA Setup Guide

## Overview
This guide explains how to set up and configure the Progressive Web App (PWA) features for MyBuz CRM.

## Prerequisites
- Node.js and npm installed
- Angular CLI installed
- @angular/service-worker package installed

## Installation

### 1. Install Dependencies
```bash
npm install @angular/service-worker
```

### 2. Build Icons
You need to create the following icon sizes for the PWA:

- 72x72px
- 96x96px
- 128x128px
- 144x144px
- 152x152px
- 192x192px
- 384x384px
- 512x512px

Place these icons in `src/assets/icons/` directory.

### 3. Generate Icons
You can use online tools like:
- [PWA Asset Generator](https://github.com/onderceylan/pwa-asset-generator)
- [RealFaviconGenerator](https://realfavicongenerator.net/)

Or use ImageMagick to generate from a master icon:
```bash
# Create icons directory
mkdir -p src/assets/icons

# Generate icons (requires ImageMagick)
convert master-icon.png -resize 72x72 src/assets/icons/icon-72x72.png
convert master-icon.png -resize 96x96 src/assets/icons/icon-96x96.png
convert master-icon.png -resize 128x128 src/assets/icons/icon-128x128.png
convert master-icon.png -resize 144x144 src/assets/icons/icon-144x144.png
convert master-icon.png -resize 152x152 src/assets/icons/icon-152x152.png
convert master-icon.png -resize 192x192 src/assets/icons/icon-192x192.png
convert master-icon.png -resize 384x384 src/assets/icons/icon-384x384.png
convert master-icon.png -resize 512x512 src/assets/icons/icon-512x512.png
```

## Configuration

### 1. Service Worker Configuration
The service worker is configured in `src/ngsw-config.json`. This file defines:
- Which files to cache
- Cache strategies for API calls
- Update strategies

### 2. Web App Manifest
The manifest is defined in `src/manifest.webmanifest` and includes:
- App name and description
- Icons
- Theme colors
- Display mode
- Shortcuts

### 3. Angular Configuration
Service worker is enabled in `angular.json`:
```json
"serviceWorker": true,
"ngswConfigPath": "ngsw-config.json"
```

## Building for Production

### 1. Build the Application
```bash
ng build --configuration production
```

The service worker will be automatically generated during the production build.

### 2. Serve the Application
```bash
# Using a simple HTTP server
npx http-server -p 8080 -c-1 dist/mybuz-crm

# Or using Angular CLI
ng serve --configuration production
```

**Note**: Service workers only work over HTTPS (or localhost for development).

## Testing PWA Features

### 1. Install Prompt
- The install prompt will appear automatically when the app meets PWA criteria
- Users can install the app to their home screen

### 2. Offline Support
- The app will cache resources for offline use
- API calls use freshness strategy (check network first)
- List endpoints use performance strategy (cache first)

### 3. Update Notifications
- The app checks for updates every 6 hours
- Users are prompted when a new version is available

## Features

### 1. Install Prompt Component
- Automatically shows when app can be installed
- Allows users to install the app to home screen
- Dismissible with session storage

### 2. Offline Indicator
- Shows when device is offline
- Provides visual feedback to users
- Appears at top of screen

### 3. Service Worker
- Caches app assets
- Caches API responses
- Provides offline functionality
- Handles updates

### 4. Push Notifications
- Service ready for push notifications
- Requires notification permission
- Can be extended for real-time updates

## Browser Support

PWA features are supported in:
- Chrome/Edge (Android & Desktop)
- Safari (iOS 11.3+)
- Firefox (Android)
- Samsung Internet

## Troubleshooting

### Service Worker Not Registering
1. Ensure you're using HTTPS or localhost
2. Check browser console for errors
3. Verify service worker is enabled in production build

### Icons Not Showing
1. Verify icons exist in `src/assets/icons/`
2. Check manifest.webmanifest paths
3. Clear browser cache

### Install Prompt Not Showing
1. App must meet PWA criteria (HTTPS, manifest, service worker)
2. User must visit site multiple times
3. Check browser support

## Next Steps

1. Generate and add app icons
2. Test on mobile devices
3. Configure push notifications (if needed)
4. Test offline functionality
5. Submit to app stores (using PWA Builder or similar)

## Additional Resources

- [Angular Service Worker](https://angular.io/guide/service-worker-intro)
- [Web App Manifest](https://web.dev/add-manifest/)
- [PWA Checklist](https://web.dev/pwa-checklist/)

