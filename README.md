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
- Containerize Appium and emulator infrastructure using Docker.
- Run tests on cloud device providers (BrowserStack / SauceLabs).
- Integrate performance monitoring for CPU, memory, battery & network usage.
- Add mobile app security scanning with OWASP MASVS & MobSF.
- Provide advanced reporting with execution trends and dashboards. 
- Add AI-based self-healing locators to reduce flaky tests. 
- Integrate code quality and vulnerability checks via SonarQube.
- Automate API & database validations as part of end-to-end flows

---

Author- Supreet Kaur
Mobile Test Automation Engineer