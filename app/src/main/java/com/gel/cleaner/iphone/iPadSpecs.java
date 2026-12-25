// GDiolitsis Engine Lab (GEL) — Author & Developer
// ============================================================
// iPadSpecs.java — LOCKED KNOWLEDGE BASE (PRODUCTION)
// Covers modern iPad models only (2018+)
// ============================================================

package com.gel.cleaner.iphone;

import java.util.HashMap;
import java.util.Map;

public final class iPadSpecs {

    // =========================================================
    // INTERNAL MAP
    // =========================================================
    private static final Map<String, AppleDeviceSpec> MAP = new HashMap<>();

    // =========================================================
    // STATIC INIT
    // =========================================================
    static {



// -----------------------------------------------------
// 📱 iPad Pro 12.9" (M2)
// -----------------------------------------------------
AppleDeviceSpec ipadPro129M2 = new AppleDeviceSpec();
ipadPro129M2.type = "ipad";
ipadPro129M2.model = "iPad Pro 12.9 (M2)";
ipadPro129M2.year = "2022";
ipadPro129M2.identifier = "iPad14,6 / iPad14,5";
ipadPro129M2.modelNumber = "A2436 / A2437 / A2764";

// =====================================================
// OS / PLATFORM
// =====================================================
ipadPro129M2.os = "iPadOS";

// =====================================================
// SOC / CPU / GPU
// =====================================================
ipadPro129M2.soc = "Apple M2";
ipadPro129M2.chipset = "M2";
ipadPro129M2.processNode = "5 nm";
ipadPro129M2.cpu = "Apple CPU";
ipadPro129M2.cpuCores = 8;
ipadPro129M2.gpu = "Apple GPU";
ipadPro129M2.gpuCores = 10;
ipadPro129M2.metalFeatureSet = "Metal 3";

// =====================================================
// MEMORY / STORAGE
// =====================================================
ipadPro129M2.ram = "8 GB / 16 GB";
ipadPro129M2.ramType = "Unified Memory";
ipadPro129M2.storageBase = "128 GB";
ipadPro129M2.storageOptions =
        "128 / 256 / 512 GB / 1 TB / 2 TB";
ipadPro129M2.storageVariants =
        "16 GB RAM available with 1 TB / 2 TB models";

// =====================================================
// DISPLAY
// =====================================================
ipadPro129M2.screen = "12.9\"";
ipadPro129M2.display = "Liquid Retina XDR (mini-LED)";
ipadPro129M2.resolution = "2732 × 2048";
ipadPro129M2.refreshRate = "ProMotion 120 Hz";
ipadPro129M2.displayOut = "Thunderbolt / USB-C DisplayPort";
ipadPro129M2.displayVariants =
        "mini-LED backlight with high sustained brightness";

// =====================================================
// NETWORK / WIRELESS
// =====================================================
ipadPro129M2.has5G = true;
ipadPro129M2.hasLTE = true;
ipadPro129M2.cellular = "5G / LTE (cellular models)";
ipadPro129M2.modem = "Apple / Qualcomm";
ipadPro129M2.wifi = "Wi-Fi 6E";
ipadPro129M2.bluetooth = "Bluetooth 5.3";
ipadPro129M2.hasNFC = false;
ipadPro129M2.hasAirDrop = true;
ipadPro129M2.hasAirPlay = true;
ipadPro129M2.gps = "GPS / GNSS (cellular models)";
ipadPro129M2.hasCompass = true;
ipadPro129M2.hasGyro = true;
ipadPro129M2.hasAccel = true;
ipadPro129M2.hasBarometer = true;

// =====================================================
// SIM / PORTS
// =====================================================
ipadPro129M2.simSlots = "Nano-SIM + eSIM (cellular models)";
ipadPro129M2.hasESim = true;
ipadPro129M2.port = "USB-C / Thunderbolt";
ipadPro129M2.usbStandard = "Thunderbolt 4";

// =====================================================
// AUDIO
// =====================================================
ipadPro129M2.speakers = "4-speaker audio system";
ipadPro129M2.microphones = "Studio-quality microphones";
ipadPro129M2.hasDolby = true;
ipadPro129M2.hasJack = false;

// =====================================================
// CAMERA
// =====================================================
ipadPro129M2.cameraMain =
        "12 MP Wide + 10 MP Ultra-Wide + LiDAR";
ipadPro129M2.cameraFront =
        "12 MP Ultra-Wide (Center Stage)";
ipadPro129M2.cameraVideo =
        "4K@60fps HDR";
ipadPro129M2.cameraVariants =
        "Pro camera system with LiDAR for AR and depth mapping";

// =====================================================
// BIOMETRICS
// =====================================================
ipadPro129M2.hasFaceID = true;
ipadPro129M2.hasTouchID = false;
ipadPro129M2.biometrics = "Face ID";

// =====================================================
// POWER
// =====================================================
ipadPro129M2.hasFastCharge = true;
ipadPro129M2.hasWirelessCharge = false;

// =====================================================
// 🔋 BATTERY — SERVICE / REFERENCE DATA
// =====================================================
ipadPro129M2.batteryMah          = 10758;   // reference (≈ 40.9 Wh)
ipadPro129M2.batteryVoltage      = 3.80f;
ipadPro129M2.batteryWh           =
        (ipadPro129M2.batteryMah * ipadPro129M2.batteryVoltage) / 1000f;
ipadPro129M2.batteryChemistry    = "Lithium-Polymer";
ipadPro129M2.batteryDesignCycles = 1000;
ipadPro129M2.batteryCharging     =
        "USB-C fast charging (Thunderbolt port)";
ipadPro129M2.batteryNotes        =
        "Large-capacity battery; Apple rates up to 10 hours web/video usage";

// =====================================================
// THERMAL / NOTES
// =====================================================
ipadPro129M2.thermalNote =
        "No public access to thermal sensors (Apple restriction)";
ipadPro129M2.notes =
        "Desktop-class M2 performance; thermal and power data limited by iPadOS sandboxing";

MAP.put("ipad pro 12.9 m2", ipadPro129M2);

// -----------------------------------------------------
// 📱 iPad Pro 11" (M2)
// -----------------------------------------------------
AppleDeviceSpec ipadPro11M2 = new AppleDeviceSpec();
ipadPro11M2.type = "ipad";
ipadPro11M2.model = "iPad Pro 11 (M2)";
ipadPro11M2.year = "2022";
ipadPro11M2.identifier = "iPad14,4 / iPad14,3";
ipadPro11M2.modelNumber = "A2435 / A2759 / A2761";

// =====================================================
// OS / PLATFORM
// =====================================================
ipadPro11M2.os = "iPadOS";

// =====================================================
// SOC / CPU / GPU
// =====================================================
ipadPro11M2.soc = "Apple M2";
ipadPro11M2.chipset = "M2";
ipadPro11M2.processNode = "5 nm";
ipadPro11M2.cpu = "Apple CPU";
ipadPro11M2.cpuCores = 8;
ipadPro11M2.gpu = "Apple GPU";
ipadPro11M2.gpuCores = 10;
ipadPro11M2.metalFeatureSet = "Metal 3";

// =====================================================
// MEMORY / STORAGE
// =====================================================
ipadPro11M2.ram = "8 GB / 16 GB";
ipadPro11M2.ramType = "Unified Memory";
ipadPro11M2.storageBase = "128 GB";
ipadPro11M2.storageOptions =
        "128 / 256 / 512 GB / 1 TB / 2 TB";
ipadPro11M2.storageVariants =
        "16 GB RAM available with 1 TB / 2 TB models";

// =====================================================
// DISPLAY
// =====================================================
ipadPro11M2.screen = "11\"";
ipadPro11M2.display = "Liquid Retina (IPS)";
ipadPro11M2.resolution = "2388 × 1668";
ipadPro11M2.refreshRate = "ProMotion 120 Hz";
ipadPro11M2.displayOut = "Thunderbolt / USB-C DisplayPort";
ipadPro11M2.displayVariants =
        "IPS panel (no mini-LED on 11-inch model)";

// =====================================================
// NETWORK / WIRELESS
// =====================================================
ipadPro11M2.has5G = true;
ipadPro11M2.hasLTE = true;
ipadPro11M2.cellular = "5G / LTE (cellular models)";
ipadPro11M2.modem = "Apple / Qualcomm";
ipadPro11M2.wifi = "Wi-Fi 6E";
ipadPro11M2.bluetooth = "Bluetooth 5.3";
ipadPro11M2.hasNFC = false;
ipadPro11M2.hasAirDrop = true;
ipadPro11M2.hasAirPlay = true;
ipadPro11M2.gps = "GPS / GNSS (cellular models)";
ipadPro11M2.hasCompass = true;
ipadPro11M2.hasGyro = true;
ipadPro11M2.hasAccel = true;
ipadPro11M2.hasBarometer = true;

// =====================================================
// SIM / PORTS
// =====================================================
ipadPro11M2.simSlots = "Nano-SIM + eSIM (cellular models)";
ipadPro11M2.hasESim = true;
ipadPro11M2.port = "USB-C / Thunderbolt";
ipadPro11M2.usbStandard = "Thunderbolt 4";

// =====================================================
// AUDIO
// =====================================================
ipadPro11M2.speakers = "4-speaker audio system";
ipadPro11M2.microphones = "Studio-quality microphones";
ipadPro11M2.hasDolby = true;
ipadPro11M2.hasJack = false;

// =====================================================
// CAMERA
// =====================================================
ipadPro11M2.cameraMain =
        "12 MP Wide + 10 MP Ultra-Wide + LiDAR";
ipadPro11M2.cameraFront =
        "12 MP Ultra-Wide (Center Stage)";
ipadPro11M2.cameraVideo =
        "4K@60fps HDR";
ipadPro11M2.cameraVariants =
        "Pro camera system with LiDAR for AR and depth mapping";

// =====================================================
// BIOMETRICS
// =====================================================
ipadPro11M2.hasFaceID = true;
ipadPro11M2.hasTouchID = false;
ipadPro11M2.biometrics = "Face ID";

// =====================================================
// POWER
// =====================================================
ipadPro11M2.hasFastCharge = true;
ipadPro11M2.hasWirelessCharge = false;

// =====================================================
// 🔋 BATTERY — SERVICE / REFERENCE DATA
// =====================================================
ipadPro11M2.batteryMah          = 7538;   // ≈ 28.65 Wh reference
ipadPro11M2.batteryVoltage      = 3.80f;
ipadPro11M2.batteryWh           =
        (ipadPro11M2.batteryMah * ipadPro11M2.batteryVoltage) / 1000f;
ipadPro11M2.batteryChemistry    = "Lithium-Polymer";
ipadPro11M2.batteryDesignCycles = 1000;
ipadPro11M2.batteryCharging     =
        "USB-C fast charging (Thunderbolt port)";
ipadPro11M2.batteryNotes        =
        "Apple rates up to 10 hours web/video usage";

// =====================================================
// THERMAL / NOTES
// =====================================================
ipadPro11M2.thermalNote =
        "No public access to thermal sensors (Apple restriction)";
ipadPro11M2.notes =
        "Compact Pro tablet with M2 performance; IPS display instead of mini-LED";

MAP.put("ipad pro 11 m2", ipadPro11M2);

// -----------------------------------------------------
// 📱 iPad Pro 11" (M1)
// -----------------------------------------------------
AppleDeviceSpec ipadPro11M1 = new AppleDeviceSpec();
ipadPro11M1.type = "ipad";
ipadPro11M1.model = "iPad Pro 11 (M1)";
ipadPro11M1.year = "2021";
ipadPro11M1.identifier =
        "iPad13,4 / iPad13,5 / iPad13,6 / iPad13,7";
ipadPro11M1.modelNumber =
        "A2377 / A2459 / A2301 / A2460";

// =====================================================
// OS / PLATFORM
// =====================================================
ipadPro11M1.os = "iPadOS";

// =====================================================
// SOC / CPU / GPU
// =====================================================
ipadPro11M1.soc = "Apple M1";
ipadPro11M1.chipset = "M1";
ipadPro11M1.processNode = "5 nm";
ipadPro11M1.cpu = "Apple CPU";
ipadPro11M1.cpuCores = 8;
ipadPro11M1.gpu = "Apple GPU";
ipadPro11M1.gpuCores = 8;
ipadPro11M1.metalFeatureSet = "Metal 3";

// =====================================================
// MEMORY / STORAGE
// =====================================================
ipadPro11M1.ram = "8 GB / 16 GB";
ipadPro11M1.ramType = "Unified Memory";
ipadPro11M1.storageBase = "128 GB";
ipadPro11M1.storageOptions =
        "128 / 256 / 512 GB / 1 TB / 2 TB";
ipadPro11M1.storageVariants =
        "16 GB RAM available with 1 TB / 2 TB models";

// =====================================================
// DISPLAY
// =====================================================
ipadPro11M1.screen = "11\"";
ipadPro11M1.display = "Liquid Retina (IPS)";
ipadPro11M1.resolution = "2388 × 1668";
ipadPro11M1.refreshRate = "ProMotion 120 Hz";
ipadPro11M1.displayOut = "USB-C DisplayPort";
ipadPro11M1.displayVariants =
        "IPS panel (mini-LED not available on 11-inch models)";

// =====================================================
// NETWORK / WIRELESS
// =====================================================
ipadPro11M1.has5G = true;
ipadPro11M1.hasLTE = true;
ipadPro11M1.cellular = "5G / LTE (cellular models)";
ipadPro11M1.modem = "Qualcomm Snapdragon X55";
ipadPro11M1.wifi = "Wi-Fi 6";
ipadPro11M1.bluetooth = "Bluetooth 5.0";
ipadPro11M1.hasNFC = false;
ipadPro11M1.hasAirDrop = true;
ipadPro11M1.hasAirPlay = true;
ipadPro11M1.gps = "GPS / GNSS (cellular models)";
ipadPro11M1.hasCompass = true;
ipadPro11M1.hasGyro = true;
ipadPro11M1.hasAccel = true;
ipadPro11M1.hasBarometer = true;

// =====================================================
// SIM / PORTS
// =====================================================
ipadPro11M1.simSlots =
        "Nano-SIM + eSIM (cellular models)";
ipadPro11M1.hasESim = true;
ipadPro11M1.port = "USB-C";
ipadPro11M1.usbStandard =
        "USB 4 (hardware capable, iPadOS-limited)";

// =====================================================
// AUDIO
// =====================================================
ipadPro11M1.speakers = "4-speaker audio system";
ipadPro11M1.microphones = "5 microphones";
ipadPro11M1.hasDolby = true;
ipadPro11M1.hasJack = false;

// =====================================================
// CAMERA
// =====================================================
ipadPro11M1.cameraMain =
        "12 MP Wide + 10 MP Ultra-Wide + LiDAR";
ipadPro11M1.cameraFront =
        "12 MP Ultra-Wide (Center Stage)";
ipadPro11M1.cameraVideo =
        "4K@60fps HDR";
ipadPro11M1.cameraVariants =
        "Pro camera system with LiDAR for AR and depth mapping";

// =====================================================
// BIOMETRICS
// =====================================================
ipadPro11M1.hasFaceID = true;
ipadPro11M1.hasTouchID = false;
ipadPro11M1.biometrics = "Face ID";

// =====================================================
// POWER
// =====================================================
ipadPro11M1.hasFastCharge = true;
ipadPro11M1.hasWirelessCharge = false;

// =====================================================
// 🔋 BATTERY — SERVICE / REFERENCE DATA
// =====================================================
ipadPro11M1.batteryMah          = 7538;   // ≈ 28.65 Wh
ipadPro11M1.batteryVoltage      = 3.80f;
ipadPro11M1.batteryWh           =
        (ipadPro11M1.batteryMah * ipadPro11M1.batteryVoltage) / 1000f;
ipadPro11M1.batteryChemistry    = "Lithium-Polymer";
ipadPro11M1.batteryDesignCycles = 1000;
ipadPro11M1.batteryCharging     =
        "USB-C fast charging";
ipadPro11M1.batteryNotes        =
        "Apple rates up to 10 hours web/video usage";

// =====================================================
// THERMAL / NOTES
// =====================================================
ipadPro11M1.thermalNote =
        "Thermal sensors not accessible to apps (Apple restriction)";
ipadPro11M1.notes =
        "First iPad Pro with Apple Silicon (M1); desktop-class performance constrained by iPadOS";

MAP.put("ipad pro 11 m1", ipadPro11M1);

// -----------------------------------------------------
// 📱 iPad Pro 12.9" (M1)
// -----------------------------------------------------
AppleDeviceSpec ipadPro129M1 = new AppleDeviceSpec();
ipadPro129M1.type = "ipad";
ipadPro129M1.model = "iPad Pro 12.9 (M1)";
ipadPro129M1.year = "2021";
ipadPro129M1.identifier =
        "iPad13,8 / iPad13,9 / iPad13,10 / iPad13,11";
ipadPro129M1.modelNumber =
        "A2378 / A2461 / A2379 / A2462";

// =====================================================
// OS / PLATFORM
// =====================================================
ipadPro129M1.os = "iPadOS";

// =====================================================
// SOC / CPU / GPU
// =====================================================
ipadPro129M1.soc = "Apple M1";
ipadPro129M1.chipset = "M1";
ipadPro129M1.processNode = "5 nm";
ipadPro129M1.cpu = "Apple CPU";
ipadPro129M1.cpuCores = 8;
ipadPro129M1.gpu = "Apple GPU";
ipadPro129M1.gpuCores = 8;
ipadPro129M1.metalFeatureSet = "Metal 3";

// =====================================================
// MEMORY / STORAGE
// =====================================================
ipadPro129M1.ram = "8 GB / 16 GB";
ipadPro129M1.ramType = "Unified Memory";
ipadPro129M1.storageBase = "128 GB";
ipadPro129M1.storageOptions =
        "128 / 256 / 512 GB / 1 TB / 2 TB";
ipadPro129M1.storageVariants =
        "16 GB RAM available with 1 TB / 2 TB models";

// =====================================================
// DISPLAY
// =====================================================
ipadPro129M1.screen = "12.9\"";
ipadPro129M1.display = "Liquid Retina XDR (mini-LED)";
ipadPro129M1.resolution = "2732 × 2048";
ipadPro129M1.refreshRate = "ProMotion 120 Hz";
ipadPro129M1.displayOut = "USB-C DisplayPort";
ipadPro129M1.displayVariants =
        "mini-LED backlight with high sustained brightness and local dimming";

// =====================================================
// NETWORK / WIRELESS
// =====================================================
ipadPro129M1.has5G = true;
ipadPro129M1.hasLTE = true;
ipadPro129M1.cellular = "5G / LTE (cellular models)";
ipadPro129M1.modem = "Qualcomm Snapdragon X55";
ipadPro129M1.wifi = "Wi-Fi 6";
ipadPro129M1.bluetooth = "Bluetooth 5.0";
ipadPro129M1.hasNFC = false;
ipadPro129M1.hasAirDrop = true;
ipadPro129M1.hasAirPlay = true;
ipadPro129M1.gps = "GPS / GNSS (cellular models)";
ipadPro129M1.hasCompass = true;
ipadPro129M1.hasGyro = true;
ipadPro129M1.hasAccel = true;
ipadPro129M1.hasBarometer = true;

// =====================================================
// SIM / PORTS
// =====================================================
ipadPro129M1.simSlots =
        "Nano-SIM + eSIM (cellular models)";
ipadPro129M1.hasESim = true;
ipadPro129M1.port = "USB-C";
ipadPro129M1.usbStandard =
        "USB 4 (hardware capable, iPadOS-limited)";

// =====================================================
// AUDIO
// =====================================================
ipadPro129M1.speakers = "4-speaker audio system";
ipadPro129M1.microphones = "5 microphones";
ipadPro129M1.hasDolby = true;
ipadPro129M1.hasJack = false;

// =====================================================
// CAMERA
// =====================================================
ipadPro129M1.cameraMain =
        "12 MP Wide + 10 MP Ultra-Wide + LiDAR";
ipadPro129M1.cameraFront =
        "12 MP Ultra-Wide (Center Stage)";
ipadPro129M1.cameraVideo =
        "4K@60fps HDR";
ipadPro129M1.cameraVariants =
        "Pro camera system with LiDAR for AR and depth mapping";

// =====================================================
// BIOMETRICS
// =====================================================
ipadPro129M1.hasFaceID = true;
ipadPro129M1.hasTouchID = false;
ipadPro129M1.biometrics = "Face ID";

// =====================================================
// POWER
// =====================================================
ipadPro129M1.hasFastCharge = true;
ipadPro129M1.hasWirelessCharge = false;

// =====================================================
// 🔋 BATTERY — SERVICE / REFERENCE DATA
// =====================================================
ipadPro129M1.batteryMah          = 10758;  // ≈ 40.88 Wh
ipadPro129M1.batteryVoltage      = 3.80f;
ipadPro129M1.batteryWh           =
        (ipadPro129M1.batteryMah * ipadPro129M1.batteryVoltage) / 1000f;
ipadPro129M1.batteryChemistry    = "Lithium-Polymer";
ipadPro129M1.batteryDesignCycles = 1000;
ipadPro129M1.batteryCharging     =
        "USB-C fast charging";
ipadPro129M1.batteryNotes        =
        "Apple rates up to 10 hours web/video usage";

// =====================================================
// THERMAL / NOTES
// =====================================================
ipadPro129M1.thermalNote =
        "Mini-LED display introduces localized thermal zones; sensors not accessible to apps";
ipadPro129M1.notes =
        "First 12.9-inch iPad Pro with Apple Silicon (M1) and Liquid Retina XDR; performance constrained by iPadOS";

MAP.put("ipad pro 12.9 m1", ipadPro129M1);

// -----------------------------------------------------
// 📱 iPad Air (M1)
// -----------------------------------------------------
AppleDeviceSpec ipadAirM1 = new AppleDeviceSpec();
ipadAirM1.type = "ipad";
ipadAirM1.model = "iPad Air (M1)";
ipadAirM1.year = "2022";
ipadAirM1.identifier =
        "iPad13,16 / iPad13,17";
ipadAirM1.modelNumber =
        "A2588 / A2589 / A2591";

// =====================================================
// OS / PLATFORM
// =====================================================
ipadAirM1.os = "iPadOS";

// =====================================================
// SOC / CPU / GPU
// =====================================================
ipadAirM1.soc = "Apple M1";
ipadAirM1.chipset = "M1";
ipadAirM1.processNode = "5 nm";
ipadAirM1.cpu = "Apple CPU";
ipadAirM1.cpuCores = 8;
ipadAirM1.gpu = "Apple GPU";
ipadAirM1.gpuCores = 8;
ipadAirM1.metalFeatureSet = "Metal 3";

// =====================================================
// MEMORY / STORAGE
// =====================================================
ipadAirM1.ram = "8 GB";
ipadAirM1.ramType = "Unified Memory";
ipadAirM1.storageBase = "64 GB";
ipadAirM1.storageOptions = "64 / 256 GB";
ipadAirM1.storageVariants =
        "Single RAM tier across all storage options";

// =====================================================
// DISPLAY
// =====================================================
ipadAirM1.screen = "10.9\"";
ipadAirM1.display = "Liquid Retina (IPS)";
ipadAirM1.resolution = "2360 × 1640";
ipadAirM1.refreshRate = "60 Hz";
ipadAirM1.displayOut = "USB-C DisplayPort";
ipadAirM1.displayVariants =
        "Non-ProMotion IPS panel; laminated display with P3 color";

// =====================================================
// NETWORK / WIRELESS
// =====================================================
ipadAirM1.has5G = true;
ipadAirM1.hasLTE = true;
ipadAirM1.cellular = "5G / LTE (cellular models)";
ipadAirM1.modem = "Qualcomm Snapdragon X55";
ipadAirM1.wifi = "Wi-Fi 6";
ipadAirM1.bluetooth = "Bluetooth 5.0";
ipadAirM1.hasNFC = false;
ipadAirM1.hasAirDrop = true;
ipadAirM1.hasAirPlay = true;
ipadAirM1.gps = "GPS / GNSS (cellular models)";
ipadAirM1.hasCompass = true;
ipadAirM1.hasGyro = true;
ipadAirM1.hasAccel = true;
ipadAirM1.hasBarometer = true;

// =====================================================
// SIM / PORTS
// =====================================================
ipadAirM1.simSlots =
        "Nano-SIM + eSIM (cellular models)";
ipadAirM1.hasESim = true;
ipadAirM1.port = "USB-C";
ipadAirM1.usbStandard = "USB 3.1 Gen 1";

// =====================================================
// AUDIO
// =====================================================
ipadAirM1.speakers = "Stereo speakers (landscape)";
ipadAirM1.microphones = "Dual microphones";
ipadAirM1.hasDolby = true;
ipadAirM1.hasJack = false;

// =====================================================
// CAMERA
// =====================================================
ipadAirM1.cameraMain = "12 MP Wide";
ipadAirM1.cameraFront =
        "12 MP Ultra-Wide (Center Stage)";
ipadAirM1.cameraVideo =
        "4K@60fps";
ipadAirM1.cameraVariants =
        "Single rear camera; Center Stage front camera";

// =====================================================
// BIOMETRICS
// =====================================================
ipadAirM1.hasFaceID = false;
ipadAirM1.hasTouchID = true;
ipadAirM1.biometrics =
        "Touch ID (Top Button)";

// =====================================================
// POWER
// =====================================================
ipadAirM1.hasFastCharge = true;
ipadAirM1.hasWirelessCharge = false;

// =====================================================
// 🔋 BATTERY — SERVICE / REFERENCE DATA
// =====================================================
ipadAirM1.batteryMah          = 7606;   // ≈ 28.6 Wh
ipadAirM1.batteryVoltage      = 3.76f;
ipadAirM1.batteryWh           =
        (ipadAirM1.batteryMah * ipadAirM1.batteryVoltage) / 1000f;
ipadAirM1.batteryChemistry    = "Lithium-Polymer";
ipadAirM1.batteryDesignCycles = 1000;
ipadAirM1.batteryCharging     =
        "USB-C fast charging";
ipadAirM1.batteryNotes        =
        "Apple rates up to 10 hours web/video usage";

// =====================================================
// THERMAL / NOTES
// =====================================================
ipadAirM1.thermalNote =
        "Thermal sensors not accessible to applications (Apple restriction)";
ipadAirM1.notes =
        "M1-class performance in thin Air chassis; sustained loads limited vs iPad Pro";

MAP.put("ipad air m1", ipadAirM1);

// -----------------------------------------------------
// 📱 iPad Air 11" (M2)
// -----------------------------------------------------
AppleDeviceSpec ipadAir11M2 = new AppleDeviceSpec();
ipadAir11M2.type = "ipad";
ipadAir11M2.model = "iPad Air 11 (M2)";
ipadAir11M2.year = "2024";
ipadAir11M2.identifier =
        "iPad14,8 / iPad14,9";
ipadAir11M2.modelNumber =
        "A2902 / A2903";

// =====================================================
// OS / PLATFORM
// =====================================================
ipadAir11M2.os = "iPadOS";

// =====================================================
// SOC / CPU / GPU
// =====================================================
ipadAir11M2.soc = "Apple M2";
ipadAir11M2.chipset = "M2";
ipadAir11M2.processNode = "5 nm";
ipadAir11M2.cpu = "Apple CPU";
ipadAir11M2.cpuCores = 8;
ipadAir11M2.gpu = "Apple GPU";
ipadAir11M2.gpuCores = 9;
ipadAir11M2.metalFeatureSet = "Metal 3";

// =====================================================
// MEMORY / STORAGE
// =====================================================
ipadAir11M2.ram = "8 GB";
ipadAir11M2.ramType = "Unified Memory";
ipadAir11M2.storageBase = "128 GB";
ipadAir11M2.storageOptions =
        "128 / 256 / 512 GB / 1 TB";
ipadAir11M2.storageVariants =
        "Single RAM tier across all storage configurations";

// =====================================================
// DISPLAY
// =====================================================
ipadAir11M2.screen = "11\"";
ipadAir11M2.display = "Liquid Retina (IPS)";
ipadAir11M2.resolution = "2360 × 1640";
ipadAir11M2.refreshRate = "60 Hz";
ipadAir11M2.displayOut = "USB-C DisplayPort";
ipadAir11M2.displayVariants =
        "Non-ProMotion IPS panel; laminated display with P3 color";

// =====================================================
// NETWORK / WIRELESS
// =====================================================
ipadAir11M2.has5G = true;
ipadAir11M2.hasLTE = true;
ipadAir11M2.cellular = "5G / LTE (cellular models)";
ipadAir11M2.modem = "Qualcomm Snapdragon X65";
ipadAir11M2.wifi = "Wi-Fi 6E";
ipadAir11M2.bluetooth = "Bluetooth 5.3";
ipadAir11M2.hasNFC = false;
ipadAir11M2.hasAirDrop = true;
ipadAir11M2.hasAirPlay = true;
ipadAir11M2.gps = "GPS / GNSS (cellular models)";
ipadAir11M2.hasCompass = true;
ipadAir11M2.hasGyro = true;
ipadAir11M2.hasAccel = true;
ipadAir11M2.hasBarometer = true;

// =====================================================
// SIM / PORTS
// =====================================================
ipadAir11M2.simSlots = "eSIM only (cellular models)";
ipadAir11M2.hasESim = true;
ipadAir11M2.port = "USB-C";
ipadAir11M2.usbStandard = "USB 3.1 Gen 2";

// =====================================================
// AUDIO
// =====================================================
ipadAir11M2.speakers = "Stereo speakers (landscape)";
ipadAir11M2.microphones = "Dual microphones";
ipadAir11M2.hasDolby = true;
ipadAir11M2.hasJack = false;

// =====================================================
// CAMERA
// =====================================================
ipadAir11M2.cameraMain = "12 MP Wide";
ipadAir11M2.cameraFront =
        "12 MP Landscape Ultra-Wide (Center Stage)";
ipadAir11M2.cameraVideo = "4K@60fps";
ipadAir11M2.cameraVariants =
        "Landscape-oriented front camera optimized for video calls";

// =====================================================
// BIOMETRICS
// =====================================================
ipadAir11M2.hasFaceID = false;
ipadAir11M2.hasTouchID = true;
ipadAir11M2.biometrics =
        "Touch ID (Top Button)";

// =====================================================
// POWER
// =====================================================
ipadAir11M2.charging = "USB-C fast charging";
ipadAir11M2.hasWirelessCharge = false;

// =====================================================
// 🔋 BATTERY — SERVICE / REFERENCE DATA
// =====================================================
ipadAir11M2.batteryMah          = 7606;   // ≈ 28.6 Wh (Air class)
ipadAir11M2.batteryVoltage      = 3.76f;
ipadAir11M2.batteryWh           =
        (ipadAir11M2.batteryMah * ipadAir11M2.batteryVoltage) / 1000f;
ipadAir11M2.batteryChemistry    = "Lithium-Polymer";
ipadAir11M2.batteryDesignCycles = 1000;
ipadAir11M2.batteryCharging     =
        "USB-C fast charging";
ipadAir11M2.batteryNotes        =
        "Apple rates up to 10 hours web/video usage";

// =====================================================
// THERMAL / NOTES
// =====================================================
ipadAir11M2.thermalNote =
        "Thermal sensors not accessible to applications (Apple restriction)";
ipadAir11M2.notes =
        "M2 performance tier without ProMotion or LiDAR; lighter chassis vs iPad Pro, sustained loads OS-limited";

MAP.put("ipad air 11 m2", ipadAir11M2);

// -----------------------------------------------------
// 📱 iPad Air 13" (M2)
// -----------------------------------------------------
AppleDeviceSpec ipadAir13M2 = new AppleDeviceSpec();
ipadAir13M2.type = "ipad";
ipadAir13M2.model = "iPad Air 13 (M2)";
ipadAir13M2.year = "2024";
ipadAir13M2.identifier =
        "iPad14,10 / iPad14,11";
ipadAir13M2.modelNumber =
        "A2904 / A2905";

// =====================================================
// OS / PLATFORM
// =====================================================
ipadAir13M2.os = "iPadOS";

// =====================================================
// SOC / CPU / GPU
// =====================================================
ipadAir13M2.soc = "Apple M2";
ipadAir13M2.chipset = "M2";
ipadAir13M2.processNode = "5 nm";
ipadAir13M2.cpu = "Apple CPU";
ipadAir13M2.cpuCores = 8;
ipadAir13M2.gpu = "Apple GPU";
ipadAir13M2.gpuCores = 9;
ipadAir13M2.metalFeatureSet = "Metal 3";

// =====================================================
// MEMORY / STORAGE
// =====================================================
ipadAir13M2.ram = "8 GB";
ipadAir13M2.ramType = "Unified Memory";
ipadAir13M2.storageBase = "128 GB";
ipadAir13M2.storageOptions =
        "128 / 256 / 512 GB / 1 TB";
ipadAir13M2.storageVariants =
        "Single RAM tier across all storage configurations";

// =====================================================
// DISPLAY
// =====================================================
ipadAir13M2.screen = "13\"";
ipadAir13M2.display = "Liquid Retina (IPS)";
ipadAir13M2.resolution = "2732 × 2048";
ipadAir13M2.refreshRate = "60 Hz";
ipadAir13M2.displayOut = "USB-C DisplayPort";
ipadAir13M2.displayVariants =
        "Large IPS panel; non-ProMotion, laminated display with P3 color";

// =====================================================
// NETWORK / WIRELESS
// =====================================================
ipadAir13M2.has5G = true;
ipadAir13M2.hasLTE = true;
ipadAir13M2.cellular = "5G / LTE (cellular models)";
ipadAir13M2.modem = "Qualcomm Snapdragon X65";
ipadAir13M2.wifi = "Wi-Fi 6E";
ipadAir13M2.bluetooth = "Bluetooth 5.3";
ipadAir13M2.hasNFC = false;
ipadAir13M2.hasAirDrop = true;
ipadAir13M2.hasAirPlay = true;
ipadAir13M2.gps = "GPS / GNSS (cellular models)";
ipadAir13M2.hasCompass = true;
ipadAir13M2.hasGyro = true;
ipadAir13M2.hasAccel = true;
ipadAir13M2.hasBarometer = true;

// =====================================================
// SIM / PORTS
// =====================================================
ipadAir13M2.simSlots = "eSIM only (cellular models)";
ipadAir13M2.hasESim = true;
ipadAir13M2.port = "USB-C";
ipadAir13M2.usbStandard = "USB 3.1 Gen 2";

// =====================================================
// AUDIO
// =====================================================
ipadAir13M2.speakers = "Stereo speakers (landscape)";
ipadAir13M2.microphones = "Dual microphones";
ipadAir13M2.hasDolby = true;
ipadAir13M2.hasJack = false;

// =====================================================
// CAMERA
// =====================================================
ipadAir13M2.cameraMain = "12 MP Wide";
ipadAir13M2.cameraFront =
        "12 MP Landscape Ultra-Wide (Center Stage)";
ipadAir13M2.cameraVideo = "4K@60fps";
ipadAir13M2.cameraVariants =
        "Landscape front camera optimized for video conferencing";

// =====================================================
// BIOMETRICS
// =====================================================
ipadAir13M2.hasFaceID = false;
ipadAir13M2.hasTouchID = true;
ipadAir13M2.biometrics =
        "Touch ID (Top Button)";

// =====================================================
// POWER
// =====================================================
ipadAir13M2.charging = "USB-C fast charging";
ipadAir13M2.hasWirelessCharge = false;

// =====================================================
// 🔋 BATTERY — SERVICE / REFERENCE DATA
// =====================================================
ipadAir13M2.batteryMah          = 9705;   // ≈ 36.6 Wh
ipadAir13M2.batteryVoltage      = 3.77f;
ipadAir13M2.batteryWh           =
        (ipadAir13M2.batteryMah * ipadAir13M2.batteryVoltage) / 1000f;
ipadAir13M2.batteryChemistry    = "Lithium-Polymer";
ipadAir13M2.batteryDesignCycles = 1000;
ipadAir13M2.batteryCharging     =
        "USB-C fast charging";
ipadAir13M2.batteryNotes        =
        "Larger battery to support 13-inch display; Apple rates up to 10 hours usage";

// =====================================================
// THERMAL / NOTES
// =====================================================
ipadAir13M2.thermalNote =
        "Thermal sensors not accessible to applications (Apple restriction)";
ipadAir13M2.notes =
        "13-inch Air bridges Air and Pro; large display without ProMotion or LiDAR, OS-limited sustained workloads";

MAP.put("ipad air 13 m2", ipadAir13M2);

// -----------------------------------------------------
// 📱 iPad Pro 11" (M4)
// -----------------------------------------------------
AppleDeviceSpec ipadPro11M4 = new AppleDeviceSpec();
ipadPro11M4.type = "ipad";
ipadPro11M4.model = "iPad Pro 11 (M4)";
ipadPro11M4.year = "2024";
ipadPro11M4.identifier = "iPad16,3 / iPad16,4";
ipadPro11M4.modelNumber = "A2836 / A2837 / A3006";

// =====================================================
// OS / PLATFORM
// =====================================================
ipadPro11M4.os = "iPadOS";

// =====================================================
// SOC / CPU / GPU
// =====================================================
ipadPro11M4.soc = "Apple M4";
ipadPro11M4.chipset = "M4";
ipadPro11M4.processNode = "3 nm";
ipadPro11M4.cpu = "Apple CPU";
ipadPro11M4.cpuCores = 9; // 3 performance + 6 efficiency
ipadPro11M4.gpu = "Apple GPU";
ipadPro11M4.gpuCores = 10;
ipadPro11M4.metalFeatureSet = "Metal 3";

// =====================================================
// MEMORY / STORAGE
// =====================================================
ipadPro11M4.ram = "8 GB / 16 GB";
ipadPro11M4.ramType = "Unified Memory";
ipadPro11M4.storageBase = "256 GB";
ipadPro11M4.storageOptions = "256 / 512 GB / 1 TB / 2 TB";
ipadPro11M4.storageVariants =
        "16 GB RAM available with 1 TB / 2 TB models";

// =====================================================
// DISPLAY
// =====================================================
ipadPro11M4.screen = "11\"";
ipadPro11M4.display = "Ultra Retina XDR (OLED)";
ipadPro11M4.resolution = "2420 × 1668";
ipadPro11M4.refreshRate = "ProMotion 120 Hz";
ipadPro11M4.displayOut = "Thunderbolt / USB-C DisplayPort";
ipadPro11M4.displayVariants =
        "Tandem OLED panel with high brightness and contrast";

// =====================================================
// NETWORK / WIRELESS
// =====================================================
ipadPro11M4.has5G = true;
ipadPro11M4.hasLTE = true;
ipadPro11M4.cellular = "5G / LTE (cellular models)";
ipadPro11M4.modem = "Qualcomm Snapdragon X75";
ipadPro11M4.wifi = "Wi-Fi 6E";
ipadPro11M4.bluetooth = "Bluetooth 5.3";
ipadPro11M4.hasNFC = false;
ipadPro11M4.hasAirDrop = true;
ipadPro11M4.hasAirPlay = true;
ipadPro11M4.gps = "GPS / GNSS (cellular models)";
ipadPro11M4.hasCompass = true;
ipadPro11M4.hasGyro = true;
ipadPro11M4.hasAccel = true;
ipadPro11M4.hasBarometer = true;

// =====================================================
// SIM / PORTS
// =====================================================
ipadPro11M4.simSlots = "eSIM only (cellular models)";
ipadPro11M4.hasESim = true;
ipadPro11M4.port = "USB-C / Thunderbolt";
ipadPro11M4.usbStandard = "Thunderbolt 4";

// =====================================================
// AUDIO
// =====================================================
ipadPro11M4.speakers = "4-speaker audio system";
ipadPro11M4.microphones = "Studio-quality microphones";
ipadPro11M4.hasDolby = true;
ipadPro11M4.hasJack = false;

// =====================================================
// CAMERA
// =====================================================
ipadPro11M4.cameraMain = "12 MP Wide";
ipadPro11M4.cameraFront = "12 MP Landscape Ultra-Wide (Center Stage)";
ipadPro11M4.cameraVideo = "4K@60fps HDR";
ipadPro11M4.cameraVariants =
        "Single rear camera; landscape front camera";

// =====================================================
// BIOMETRICS
// =====================================================
ipadPro11M4.hasFaceID = true;
ipadPro11M4.hasTouchID = false;
ipadPro11M4.biometrics = "Face ID";

// =====================================================
// POWER
// =====================================================
ipadPro11M4.hasFastCharge = true;
ipadPro11M4.hasWirelessCharge = false;

// =====================================================
// 🔋 BATTERY
// =====================================================
ipadPro11M4.batteryMah = 8160; // approx reference
ipadPro11M4.batteryVoltage = 3.80f;
ipadPro11M4.batteryWh =
        (ipadPro11M4.batteryMah * ipadPro11M4.batteryVoltage) / 1000f;
ipadPro11M4.batteryChemistry = "Lithium-Polymer";
ipadPro11M4.batteryDesignCycles = 1000;
ipadPro11M4.batteryCharging =
        "USB-C fast charging (Thunderbolt port)";
ipadPro11M4.batteryNotes =
        "OLED panel; Apple rates up to 10 hours usage";

// =====================================================
ipadPro11M4.thermalNote =
        "Thermal sensors not accessible to apps (Apple restriction)";
ipadPro11M4.notes =
        "First OLED 11-inch iPad Pro; ultra-thin chassis with M4 silicon";

MAP.put("ipad pro 11 m4", ipadPro11M4);

// -----------------------------------------------------
// 📱 iPad Pro 13" (M4)
// -----------------------------------------------------
AppleDeviceSpec ipadPro13M4 = new AppleDeviceSpec();
ipadPro13M4.type = "ipad";
ipadPro13M4.model = "iPad Pro 13 (M4)";
ipadPro13M4.year = "2024";
ipadPro13M4.identifier = "iPad16,1 / iPad16,2";
ipadPro13M4.modelNumber = "A2925 / A2926 / A3007";

// =====================================================
ipadPro13M4.os = "iPadOS";

// SOC
ipadPro13M4.soc = "Apple M4";
ipadPro13M4.chipset = "M4";
ipadPro13M4.processNode = "3 nm";
ipadPro13M4.cpu = "Apple CPU";
ipadPro13M4.cpuCores = 10; // 4 performance + 6 efficiency
ipadPro13M4.gpu = "Apple GPU";
ipadPro13M4.gpuCores = 10;
ipadPro13M4.metalFeatureSet = "Metal 3";

// MEMORY
ipadPro13M4.ram = "8 GB / 16 GB";
ipadPro13M4.ramType = "Unified Memory";
ipadPro13M4.storageBase = "256 GB";
ipadPro13M4.storageOptions = "256 / 512 GB / 1 TB / 2 TB";
ipadPro13M4.storageVariants =
        "16 GB RAM available with 1 TB / 2 TB models";

// DISPLAY
ipadPro13M4.screen = "13\"";
ipadPro13M4.display = "Ultra Retina XDR (OLED)";
ipadPro13M4.resolution = "2752 × 2064";
ipadPro13M4.refreshRate = "ProMotion 120 Hz";
ipadPro13M4.displayOut = "Thunderbolt / USB-C DisplayPort";
ipadPro13M4.displayVariants =
        "Tandem OLED panel; high brightness and contrast";

// NETWORK
ipadPro13M4.has5G = true;
ipadPro13M4.hasLTE = true;
ipadPro13M4.cellular = "5G / LTE (cellular models)";
ipadPro13M4.modem = "Qualcomm Snapdragon X75";
ipadPro13M4.wifi = "Wi-Fi 6E";
ipadPro13M4.bluetooth = "Bluetooth 5.3";
ipadPro13M4.hasNFC = false;
ipadPro13M4.hasAirDrop = true;
ipadPro13M4.hasAirPlay = true;
ipadPro13M4.gps = "GPS / GNSS (cellular models)";
ipadPro13M4.hasCompass = true;
ipadPro13M4.hasGyro = true;
ipadPro13M4.hasAccel = true;
ipadPro13M4.hasBarometer = true;

// PORTS
ipadPro13M4.simSlots = "eSIM only (cellular models)";
ipadPro13M4.hasESim = true;
ipadPro13M4.port = "USB-C / Thunderbolt";
ipadPro13M4.usbStandard = "Thunderbolt 4";

// AUDIO
ipadPro13M4.speakers = "4-speaker audio system";
ipadPro13M4.microphones = "Studio-quality microphones";
ipadPro13M4.hasDolby = true;
ipadPro13M4.hasJack = false;

// CAMERA
ipadPro13M4.cameraMain = "12 MP Wide";
ipadPro13M4.cameraFront = "12 MP Landscape Ultra-Wide (Center Stage)";
ipadPro13M4.cameraVideo = "4K@60fps HDR";
ipadPro13M4.cameraVariants =
        "Single rear camera; landscape front camera";

// BIOMETRICS
ipadPro13M4.hasFaceID = true;
ipadPro13M4.hasTouchID = false;
ipadPro13M4.biometrics = "Face ID";

// POWER
ipadPro13M4.hasFastCharge = true;
ipadPro13M4.hasWirelessCharge = false;

// BATTERY
ipadPro13M4.batteryMah = 10290; // approx reference
ipadPro13M4.batteryVoltage = 3.80f;
ipadPro13M4.batteryWh =
        (ipadPro13M4.batteryMah * ipadPro13M4.batteryVoltage) / 1000f;
ipadPro13M4.batteryChemistry = "Lithium-Polymer";
ipadPro13M4.batteryDesignCycles = 1000;
ipadPro13M4.batteryCharging =
        "USB-C fast charging (Thunderbolt port)";
ipadPro13M4.batteryNotes =
        "Large OLED panel; Apple rates up to 10 hours usage";

// NOTES
ipadPro13M4.thermalNote =
        "Thermal sensors not accessible to apps (Apple restriction)";
ipadPro13M4.notes =
        "Thinnest iPad ever released; M4-class performance with OLED display";

MAP.put("ipad pro 13 m4", ipadPro13M4);
        
// -----------------------------------------------------
// 📱 iPad mini (6th generation)
// -----------------------------------------------------
AppleDeviceSpec ipadMini6 = new AppleDeviceSpec("ipad", "iPad mini 6");

ipadMini6.year        = "2021";
ipadMini6.identifier  =
        "iPad14,1 / iPad14,2";
ipadMini6.modelNumber =
        "A2567 / A2568 / A2569";

// =====================================================
// OS / PLATFORM
// =====================================================
ipadMini6.os       = "iPadOS";
ipadMini6.charging = "USB-C (20W fast charge)";

// =====================================================
// SOC / CPU / GPU
// =====================================================
ipadMini6.soc           = "A15 Bionic";
ipadMini6.chipset       = "A15 Bionic";
ipadMini6.arch          = "ARMv8.5-A";
ipadMini6.processNode   = "5 nm";
ipadMini6.cpu           = "Apple CPU";
ipadMini6.cpuCores      = 6;
ipadMini6.gpu           = "Apple GPU";
ipadMini6.gpuCores      = 5;
ipadMini6.metalFeatureSet = "Metal 3";

// =====================================================
// MEMORY / STORAGE
// =====================================================
ipadMini6.ram            = "4 GB";
ipadMini6.ramType        = "LPDDR4X";
ipadMini6.storageBase    = "64 GB";
ipadMini6.storageOptions = "64 / 256 GB";
ipadMini6.storageVariants =
        "Single RAM tier across all storage configurations";

// =====================================================
// DISPLAY
// =====================================================
ipadMini6.screen      = "8.3\"";
ipadMini6.display     = "Liquid Retina (IPS LCD)";
ipadMini6.resolution  = "2266 × 1488";
ipadMini6.refreshRate = "60 Hz";
ipadMini6.displayOut  = "USB-C DisplayPort";
ipadMini6.displayVariants =
        "Compact laminated IPS panel with P3 color; no ProMotion";

// =====================================================
// NETWORK / WIRELESS
// =====================================================
ipadMini6.has5G      = true;
ipadMini6.hasLTE     = true;
ipadMini6.cellular   = "5G (sub-6 GHz), LTE";
ipadMini6.modem      = "Qualcomm Snapdragon X60";
ipadMini6.wifi       = "Wi-Fi 6 (802.11ax)";
ipadMini6.bluetooth  = "Bluetooth 5.0";
ipadMini6.hasNFC     = false;
ipadMini6.hasAirDrop = true;
ipadMini6.hasAirPlay = true;
ipadMini6.gps        = "GPS / GNSS (cellular models)";
ipadMini6.hasCompass = true;
ipadMini6.hasGyro    = true;
ipadMini6.hasAccel   = true;
ipadMini6.hasBarometer = true;

// =====================================================
// SIM / PORTS
// =====================================================
ipadMini6.simSlots =
        "eSIM only (cellular models)";
ipadMini6.hasESim    = true;
ipadMini6.port       = "USB-C";
ipadMini6.usbStandard =
        "USB-C 3.1 Gen 1";

// =====================================================
// AUDIO
// =====================================================
ipadMini6.speakers    = "Stereo speakers (landscape)";
ipadMini6.microphones = "Dual microphones";
ipadMini6.hasDolby    = true;
ipadMini6.hasJack     = false;

// =====================================================
// CAMERA
// =====================================================
ipadMini6.cameraMain  = "12 MP Wide";
ipadMini6.cameraUltraWide = null;
ipadMini6.cameraTele  = null;
ipadMini6.cameraFront =
        "12 MP Ultra-Wide (Center Stage)";
ipadMini6.cameraVideo =
        "4K@60fps HDR";
ipadMini6.cameraVariants =
        "Single rear camera; Center Stage front camera";

// =====================================================
// BIOMETRICS
// =====================================================
ipadMini6.hasFaceID  = false;
ipadMini6.hasTouchID = true;
ipadMini6.biometrics =
        "Touch ID (Power button)";

// =====================================================
// POWER
// =====================================================
ipadMini6.hasFastCharge      = true;
ipadMini6.hasWirelessCharge = false;

// =====================================================
// 🔋 BATTERY — SERVICE / REFERENCE DATA
// =====================================================
ipadMini6.batteryMah          = 5124;   // ≈ 19.3 Wh
ipadMini6.batteryVoltage      = 3.77f;
ipadMini6.batteryWh           =
        (ipadMini6.batteryMah * ipadMini6.batteryVoltage) / 1000f;
ipadMini6.batteryChemistry    = "Lithium-Polymer";
ipadMini6.batteryDesignCycles = 1000;
ipadMini6.batteryCharging     =
        "USB-C fast charging (20W)";
ipadMini6.batteryNotes        =
        "Apple rates up to 10 hours web/video usage";

// =====================================================
// THERMAL / NOTES
// =====================================================
ipadMini6.thermalNote =
        "No public thermal sensors (Apple restriction)";
ipadMini6.notes =
        "First modern iPad mini with flat-edge design, USB-C, and Apple Pencil 2 support";

MAP.put("ipad mini 6", ipadMini6);
    }

public static AppleDeviceSpec get(String modelName) {

    if (modelName == null)
        return AppleDeviceSpec.unknown();

    String m = modelName.trim().toLowerCase();

    // =====================================================
    // EXACT MODEL RESOLUTION — LOCKED
    // =====================================================

    // iPad Pro
    if (m.contains("ipad pro") && m.contains("12.9") && m.contains("m2"))
        return MAP.get("ipad pro 12.9 m2");

    if (m.contains("ipad pro") && m.contains("12.9") && m.contains("m1"))
        return MAP.get("ipad pro 12.9 m1");

    if (m.contains("ipad pro") && m.contains("11") && m.contains("m2"))
        return MAP.get("ipad pro 11 m2");

    if (m.contains("ipad pro") && m.contains("11") && m.contains("m1"))
        return MAP.get("ipad pro 11 m1");

    // iPad Air
    if (m.contains("ipad air") && m.contains("13") && m.contains("m2"))
        return MAP.get("ipad air 13 m2");

    if (m.contains("ipad air") && m.contains("11") && m.contains("m2"))
        return MAP.get("ipad air 11 m2");

    if (m.contains("ipad air") && m.contains("m1"))
        return MAP.get("ipad air m1");

    if (m.contains("ipad pro") && m.contains("13") && m.contains("m4"))
        return MAP.get("ipad pro 13 m4");

    if (m.contains("ipad pro") && m.contains("11") && m.contains("m4"))
        return MAP.get("ipad pro 11 m4");

    // iPad mini
    if (m.equals("ipad mini 6"))
        return MAP.get("ipad mini 6");

    // =====================================================
    // FINAL FALLBACK
    // =====================================================
    AppleDeviceSpec d = MAP.get(m);
    return d != null ? d : AppleDeviceSpec.unknown();
}
}
