# 🏠 Boardr – CDO Boarding House Finder

A JavaFX desktop application for finding boarding houses in **Cagayan de Oro City**.
Built as an OOP Java final project.

---

## 📦 Project Structure

```
Boardr/
├── src/main/java/com/boardr/
│   ├── Main.java                     ← App entry point
│   ├── model/
│   │   ├── User.java                 ← User model (OOP: Encapsulation)
│   │   ├── Listing.java              ← Listing model (OOP: Encapsulation)
│   │   └── Message.java              ← Message model (OOP: Encapsulation)
│   ├── controller/
│   │   ├── LoginController.java      ← Login screen logic
│   │   ├── RegisterController.java   ← Register screen logic
│   │   ├── TenantController.java     ← Tenant dashboard + map + filters
│   │   ├── LandlordController.java   ← Landlord dashboard (CRUD listings)
│   │   └── ChatController.java       ← Messaging system
│   └── util/
│       ├── Session.java              ← Login session (OOP: Single Responsibility)
│       ├── DataManager.java          ← CSV read/write (OOP: Abstraction)
│       └── SceneManager.java         ← Scene switching utility
├── src/main/resources/
│   ├── fxml/                         ← UI layout files
│   ├── css/style.css                 ← Ultramarine Blue + Mindaro theme
│   └── images/                       ← Listing photos, profiles, logo
├── data/                             ← CSV files (auto-created on first run)
│   ├── users.csv
│   ├── listings.csv
│   └── messages.csv
└── pom.xml                           ← Maven build configuration
```

---

## 🚀 How to Run in VS Code

### Prerequisites
1. **Java 17+** – [Download](https://adoptium.net/)
2. **Maven** – [Download](https://maven.apache.org/download.cgi) or use VS Code extension
3. **VS Code Extensions:**
   - Extension Pack for Java (Microsoft)
   - Maven for Java

### Steps

1. **Open the folder** in VS Code:
   ```
   File → Open Folder → select the `Boardr` folder
   ```

2. **Run the app:**
   ```bash
   mvn javafx:run
   ```
   Or right-click `Main.java` → **Run Java**

3. **Alternative (if Maven isn't set up):**
   - Press `F5` or click the Run button in VS Code
   - Select `Java` as the environment

---

## 🔑 Test Accounts

### Landlords
| Name | Email | Password |
|------|-------|----------|
| Kenneth Gwapo | kenneth@boardr.com | password123 |
| Matoy Tubal | matoy@boardr.com | password123 |
| Inday Sara | inday@boardr.com | password123 |

### Tenants
| Name | Email | Password |
|------|-------|----------|
| Oni Chan | oni@boardr.com | password123 |
| Khafoi Nhakou | khafoi@boardr.com | password123 |
| Almo Rhanas | almo@boardr.com | password123 |

---

## 🖼️ Adding Your Own Photos

### Listing Photos
1. Put your `.jpg` or `.png` image in: `images/listings/`
2. When adding/editing a listing, set the **Image Path** to: `listings/yourphoto.jpg`

### Profile Photos
1. Put your profile image in: `images/profiles/`
2. Name it: `profiles/yourname.png`

### Logo
- Replace `src/main/resources/images/logo.png` with your own 128×128 logo

> **Note:** The `images/` folder is in the **project root** (same level as `pom.xml`).
> The app looks there first, then falls back to bundled images in `src/main/resources/images/`.

---

## 🏘️ Pre-loaded Listings

| Listing | Barangay | Landlord | Type | Price |
|---------|----------|----------|------|-------|
| Jabien's Boarding House | Carmen | Kenneth | Single Room | ₱3,500/mo |
| Moneva's Lodge | Puntod | Kenneth | Bedspace | ₱2,500/mo |
| Roble Transient Home | Lapasan | Matoy | Studio | ₱6,500/mo |
| Gerong Apartment | Nazareth | Matoy | Self-contained | ₱5,000/mo |
| Estoque Boarding House | Kauswagan | Inday | Bedspace | ₱2,800/mo |

---

## 📚 OOP Concepts Applied

| Concept | Where |
|---------|-------|
| **Encapsulation** | `User`, `Listing`, `Message` models – private fields with getters/setters |
| **Abstraction** | `DataManager` – hides CSV file handling behind clean methods |
| **Inheritance** | All controllers extend implicit JavaFX `Initializable` contract |
| **Polymorphism** | `ChatController.openConversation()` works for both Tenant and Landlord views |
| **Single Responsibility** | `Session`, `SceneManager`, `DataManager` each do one job |
| **MVC Pattern** | Models (model/), Views (fxml/), Controllers (controller/) separated |

---

## 💾 Data Storage (CSV)

All data is stored in plain CSV files in the `data/` folder:
- `data/users.csv` – user accounts
- `data/listings.csv` – boarding house listings
- `data/messages.csv` – chat messages (appended on send)

---

## 🗺️ Map

The map uses **Leaflet.js** loaded via JavaFX `WebView`.
- Requires internet connection to load map tiles (OpenStreetMap)
- Each listing has a pin at its coordinates
- Click a pin to see the listing name and price
- Works offline if tiles are cached

---

## 🎨 Color Palette

| Color | Hex | Usage |
|-------|-----|-------|
| Ultramarine Blue | `#4A52EB` | Primary actions, navbar, prices |
| Mindaro | `#D1F577` | Accent, Inquire button, highlights |
| Background | `#F7F6FF` | App background |
| Surface | `#FFFFFF` | Cards, panels |
| Text | `#19191D` | Main text |
| Muted | `#5E5E6E` | Secondary text |
