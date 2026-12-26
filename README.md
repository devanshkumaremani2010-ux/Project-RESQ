# ZeroSeconds

> **Smart Wearable AED & Continuous Cardiac Monitoring System**  
> Eliminating the critical latency gap in Sudden Cardiac Arrest (SCA) intervention through real-time embedded arrhythmia detection and automated defibrillation.

---

## Overview

Out-of-hospital Sudden Cardiac Arrest (SCA) survivability drops by **7% to 10% for every minute** of delay before defibrillation. While traditional Emergency Medical Services (EMS) average an **8–12 minute** response time, **ZeroSeconds** brings continuous monitoring and automated shock delivery directly to the patient—targeting shock execution in **under 30 seconds** from Ventricular Fibrillation (VFib) onset.

---

## System Architecture

ZeroSeconds uses an ergonomic chest-patch harness combining bio-sensing electrodes with high-energy discharge pads for continuous 24/7 wear and persistent EMS telemetry.

### Embedded Hardware & Sensing Pipeline
- **Processing Core:** ESP32-S3 dual-core microcontroller running lightweight tinyML neural network models for real-time **VFib** and **VTach** arrhythmia classification.
- **Bio-Sensing Front-End:** Multi-channel low-noise ECG Analog Front End (AFE) paired with a 3-axis accelerometer for motion artifact cancellation.
- **High-Voltage Galvanic Isolation:** Optical and magnetic isolation barriers separating the 3.3V sensing circuits from 1500V impulse discharge lines.
- **Hardware-Level BMS:** Dedicated Battery Management System guarding against over-discharge, thermal runaway, and voltage dropouts.

### Dual-Battery Subsystem
Separating continuous logic power from high-energy impulse storage ensures both long operating life and instant standby readiness:

| Subsystem | Chemistry | Role | Key Advantages |
| :--- | :--- | :--- | :--- |
| **Continuous Monitor** | `LiFePO4` | Powers ESP32-S3, ECG AFE, and BLE/LTE telemetry | Stable 3.2V nominal rail (no step-up needed), skin-safe thermal profile, 2,000+ charge cycles |
| **Emergency AED Shock** | `Li-MnO₂` | Rapid high-voltage defibrillator capacitor charging | Non-rechargeable primary cell, <1%/yr self-discharge, 5+ year standby shelf-life, up to 3.5A peak pulse |

---

## Key Performance Benchmarks

- **Time-to-Shock:** `< 30 seconds` from VFib onset
- **Capacitor Charge Time:** `< 8 seconds` to peak voltage
- **Standby Shelf-Life (AED Bank):** `5+ years` (zero maintenance)
- **Telemetry:** Continuous BLE / LTE connectivity for emergency alerts

---

## Development Roadmap

- [x] **Phase 1: Concept** — Dual-battery circuit modeling, BMS simulation, and ECG AFE validation on benchtop hardware.
- [ ] **Phase 2: Prototype** — High-voltage impulse circuit testing and tinyML arrhythmia detection model training on ESP32-S3.
- [ ] **Phase 3: Testing** — Pre-compliance verification against **IEC 60601-2-4** defibrillator standards and thermal safety checks.
- [ ] **Phase 4: IIT Delhi Demo** — Integrated wearable hardware demonstration and incubator pilot presentation.

---

## Safety Disclaimer

> **Note:** ZeroSeconds is an engineering prototype under active development and is **not** a certified medical device. It is intended for research, demonstration, and pre-compliance testing purposes only.

---

## Team

- **E Devansh Kumar** — Co-Lead Engineer
- **Abir Saidi Mazumder** — Co-Lead Engineer

---This project is currently proprietary / under development. Please contact the maintainers before using or redistributing any part of this repository.
TO Contact us 
phone no.-8130612404,7428505066
email id - devanshkumaremani2010@gmail.com

## License

This project is currently proprietary / under development. Please contact the maintainers before using or redistributing any part of this repository.
