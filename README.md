# 🛍️ Hasta-Kala Shop
### Micro-Sales Analytics App for Small Artisans

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Room](https://img.shields.io/badge/Database-Room-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![MVVM](https://img.shields.io/badge/Architecture-MVVM-FF6F00?style=for-the-badge)
![License](https://img.shields.io/badge/License-MindMatrix%20VTU%20Internship-blue?style=for-the-badge)

---

## 📱 About The App

**Hasta-Kala Shop** is a Micro-Sales Analytics Android app built for small-scale artisans — banana fiber bag makers, keychain artisans, and handloom weavers — to track sales, analyze best sellers, and grow their business using real data.

### 🎯 Problem Solved
Small artisans don't know which product or color sells the most. Without data, they keep making everything — resulting in **dead stock** and lost income.

### 💡 Solution
Log every sale in 3 taps. The app instantly shows:
- 📊 Which product sells the most (Pie Chart)
- 🎨 Which color is most popular (Bar Chart)
- ⚠️ Stock alerts when items run low
- 💰 Daily / Weekly / Monthly income tracking

---

## 📸 App Screenshots

<table>
  <tr>
    <td align="center">
      <img src="screenshots/Home_screen.png" width="200"/>
      <br/><b>🏠 Home Screen</b>
    </td>
    <td align="center">
      <img src="screenshots/new_sale.png" width="200"/>
      <br/><b>➕ New Sale</b>
    </td>
    <td align="center">
      <img src="screenshots/dashboard.png" width="200"/>
      <br/><b>📊 Sales Dashboard</b>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="screenshots/income_log.png" width="200"/>
      <br/><b>📋 Income Log</b>
    </td>
    <td align="center">
      <img src="screenshots/income_log_2.png" width="200"/>
      <br/><b>💬 WhatsApp Reminder</b>
    </td>
    <td align="center">
      <img src="screenshots/total_sale.png" width="200"/>
      <br/><b>💰 Total Sales</b>
    </td>
  </tr>
</table>

---

## 🎥 Demo Video

[![Demo Video](https://img.youtube.com/vi/q3kuYCvHWIQ/0.jpg)](https://youtube.com/shorts/q3kuYCvHWIQ)

> 📺 Click the image above to watch the full demo

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| ➕ **Quick Sale Log** | Log a sale in under 5 seconds — product, color, quantity, price |
| 📊 **Best Seller Dashboard** | Pie & Bar charts showing top products and colors |
| ⚠️ **Stock Alert** | Warning when inventory runs low |
| 📋 **Income Log** | Filter sales by Today / This Week / This Month |
| 💰 **Earnings Tracker** | Real-time total earnings display |
| 💬 **WhatsApp Reminder** | Send payment reminders directly via WhatsApp |
| 📱 **Offline First** | Works completely without internet |
| 🌙 **Dark Mode Ready** | Clean UI with light/dark support |

---

## 🛠️ Tech Stack

| Technology | Purpose |
|-----------|---------|
| **Kotlin** | Programming Language |
| **MVVM Architecture** | Clean, scalable code structure |
| **Room Database** | Local offline data storage |
| **LiveData** | Real-time UI updates |
| **MPAndroidChart** | Pie & Bar charts for analytics |
| **ViewBinding** | Safe and easy view access |
| **Coroutines** | Smooth async operations |
| **RecyclerView** | Sales list display |
| **WhatsApp API** | Payment reminder integration |

---

## 📁 Project Structure

```
com.sahana.hastakala
├── data/
│   ├── SaleEntity.kt          # Room Entity
│   ├── SaleDao.kt             # Database queries
│   └── AppDatabase.kt         # Room DB instance
├── repository/
│   └── SaleRepository.kt      # Data layer
├── viewmodel/
│   └── SaleViewModel.kt       # UI logic
├── ui/
│   ├── MainActivity.kt        # Home screen
│   ├── NewSaleActivity.kt     # Log new sale
│   ├── DashboardActivity.kt   # Charts & analytics
│   └── IncomeLogActivity.kt   # Sales history
└── utils/
    └── DateUtils.kt           # Date filtering helpers
```

---

## 🚀 Getting Started

### Prerequisites
- Android Studio (latest version)
- Android device or emulator (API 21+)

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/SAH389/HastaKalaShop.git
cd HastaKalaShop
```

2. **Open in Android Studio**
   - File → Open → Select the project folder

3. **Wait for Gradle sync** to complete

4. **Run the app**
   - Connect your Android device or start an emulator
   - Click ▶ **Run**

---

## 🎯 Impact Goals

- 💼 **Business Intelligence** — Data-driven decisions for micro entrepreneurs
- ♻️ **Waste Reduction** — Stop overproducing unsold items
- 📈 **Growth Tracking** — Monitor business progress weekly and monthly
- 🤝 **Artisan Empowerment** — Tech for the grassroots economy

---

## 👩‍💻 Developer

**Sahana A C**
- 🎓 B.E. CSE @ HKBK College of Engineering, Bangalore
- 💼 Android Intern @ MindMatrix.io (CL Infotech Pvt. Ltd.)
- 🌐 [LinkedIn](https://www.linkedin.com/in/sahana-a-c-0b1a22281/)
- 💻 [GitHub](https://github.com/SAH389)
- 📧 acsahanagowda@gmail.com

---

## 📄 License

Built as part of the **MindMatrix VTU Internship Program 2026**

---

<p align="center">Made with ❤️ for India's artisans | Sahana A C · MindMatrix VTU Internship 2026</p>
