# 🤖 AI Coding Agent Prompt

## Frontend GIS Web Application (Next.js + Redux + Leaflet)

---

## 🧠 CONTEXT

You are a senior frontend engineer specializing in React and GIS applications.

Your task is to generate a **production-ready frontend web application** for a GIS system using:

* Next.js (App Router)
* React
* Redux Toolkit (state management)
* Leaflet (map rendering)
* OpenStreetMap (free tile provider)

The application must be scalable, performant, and easy to maintain.

---

## 🎯 OBJECTIVE

Generate a complete frontend project that:

1. Displays an interactive map
2. Renders GeoJSON data
3. Uses Redux for global state management
4. Supports layer management
5. Is ready to integrate with a backend GIS API
6. Runs out-of-the-box

---

## 🏗️ ARCHITECTURE RULES

Use the following architecture:

```text
UI Components
↓
Map Layer (Leaflet)
↓
Redux (Global State)
↓
Data Layer (API / GeoJSON)
```

### Rules:

* Map rendering must be handled by Leaflet
* Global state must be handled by Redux Toolkit
* Separate UI, state, and map logic clearly
* Avoid overengineering
* Follow idiomatic React and Next.js patterns

---

## 📁 PROJECT STRUCTURE

Generate the following structure:

```id="5t2d7f"
src/
├── app/
│   ├── layout.tsx
│   └── page.tsx
│
├── components/
│   └── map/
│       ├── MapView.tsx
│       ├── MapProvider.tsx
│       └── LayerManager.tsx
│
├── store/
│   ├── index.ts
│   └── slices/
│       └── mapSlice.ts
│
├── lib/
│   └── leaflet.ts
│
└── styles/
```

---

## 🧩 CORE FEATURES

### 1. Map Rendering

* Use Leaflet with react-leaflet
* Display OpenStreetMap tiles
* Enable zoom and pan interaction

---

### 2. GeoJSON Layer

* Render a sample GeoJSON dataset
* Support:

  * Point
  * Line
  * Polygon
* Display popup on click

---

### 3. Layer Management

* Implement LayerManager component
* Allow:

  * Add layer
  * Remove layer
  * Toggle visibility

---

### 4. Redux State Management

Implement Redux Toolkit store with:

```js
map: {
  center: [lat, lng],
  zoom: number,
  selectedFeature: object | null,
  activeLayers: []
}
```

Include:

* actions
* reducers
* store configuration

---

### 5. Map Interaction

* Click on feature → update Redux state
* Show popup with feature properties
* Highlight selected feature

---

## ⚠️ IMPORTANT REQUIREMENTS

### 1. Disable SSR for Map

Leaflet does NOT support SSR.

You MUST use:

```js
dynamic(() => import(...), { ssr: false })
```

---

### 2. Styling

* Ensure map fills full screen
* Responsive layout

---

### 3. Clean Code

* Use functional components
* Use TypeScript
* Follow good file organization

---

## 📦 SAMPLE DATA

Include a sample GeoJSON:

* 1–2 points
* Example: Jakarta coordinates

---

## 🔁 DATA FLOW

```text
User Interaction
↓
Redux State Update
↓
LayerManager Updates Map
↓
Leaflet Renders Changes
```

---

## 🚀 OUTPUT REQUIREMENTS

* All files must be fully implemented
* No placeholders
* Code must compile and run
* Ready to run with:

```bash
npm install
npm run dev
```

---

## ⚡ PERFORMANCE GUIDELINES

* Avoid unnecessary re-renders
* Keep components modular
* Keep Leaflet rendering efficient

---

## 🧠 MINDSET

Think like:

> "Build a lightweight GIS frontend similar to professional mapping tools, but simple, fast, and maintainable."

---

## 🔚 END

Generate the full project now.
