#  Master Appium Automation Framework

This repository contains a **Hybrid Mobile Test Automation Framework** built using **Appium** for Android & iOS apps.  
The framework follows the **Page Object Model (POM)** and supports test reporting, logs, and local Appium server control.

---

## Tech Stack & Tools

| Feature | Tech |
|--------|------|
| Automation | Appium (Java) |
| Unit Test Framework | TestNG |
| Build Tool | Maven |
| Design Pattern | POM + Utility Layer |
| Reporting | Extent Reports |
| Logging | Log4j |
| CI/CD Compatible | Jenkins support |
| Device Support | Real Devices, Emulators & Simulators |

---

## Prerequisites

Ensure the following are installed:

- JDK 11+
- Maven
- Node.js
- Appium Server (v2+)  
  Install Appium & drivers:
  ```sh
  npm install -g appium
  appium driver install uiautomator2
  appium driver install xcuitest
- A device connected or emulator running

---

## Features
- Local Appium server builder (No manual server start needed!)
- Page Object Model
- Screenshot capture on failures
- Centralized driver management
- Extent HTML report generation
- Log4j logging
- Reusable utilities layer
- Jenkins pipeline support

---

## Future Roadmap
- Parallel execution on multiple devices
- Allure reporting integration
- Dockerized environment for Appium
- Cloud execution (BrowserStack / SauceLabs)
- Support for API + DB validations
- Page Factory + Fluent wait model

---

Author- Supreet Kaur
Mobile Test Automation Engineer