package com.gel.cleaner;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.SystemClock;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Collects discharge evidence for one 14A run, independently of the UI and load threads. */
final class Lab14BatterySampler {
    private static final String SYSFS_CHARGE = "/sys/class/power_supply/battery/charge_now";

    private final Context context;
    private final BatteryManager battery;
    private final IntentFilter batteryChanged = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private final boolean useSysfs;
    private final Lab14DischargeTrace trace;
    final String counterSource;
    final long startRawUah;
    final long startMs;
    long endRawUah = -1;
    long endMs = -1;
    private boolean closed;

    Lab14BatterySampler(Context context, Lab14DischargeTrace trace) {
        this.context = context.getApplicationContext();
        this.trace = trace;
        battery = (BatteryManager) this.context.getSystemService(Context.BATTERY_SERVICE);
        long androidCounter = property(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER);
        long sysfsCounter = Lab14DischargeTrace.isPlausibleStressCharge(androidCounter) ? -1 : sysfsCharge();
        useSysfs = Lab14DischargeTrace.isPlausibleStressCharge(sysfsCounter);
        startRawUah = useSysfs ? sysfsCounter : androidCounter;
        counterSource = useSysfs ? "sysfs charge_now" : "Android CHARGE_COUNTER";
        startMs = SystemClock.elapsedRealtime();
        record(startMs, startRawUah);
        executor.scheduleWithFixedDelay(this::poll, 1, 1, TimeUnit.SECONDS);
    }

    private synchronized void poll() {
        if (closed) return;
        long charge = readCharge();
        record(SystemClock.elapsedRealtime(), charge);
    }

    synchronized void finish() {
        if (closed) return;
        endRawUah = readCharge();
        endMs = SystemClock.elapsedRealtime();
        record(endMs, endRawUah);
        close();
    }

    synchronized void close() {
        closed = true;
        executor.shutdownNow();
    }

    private long readCharge() {
        return useSysfs ? sysfsCharge() : property(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER);
    }

    private long property(int propertyId) {
        try {
            return battery == null ? Long.MIN_VALUE : battery.getLongProperty(propertyId);
        } catch (RuntimeException unavailable) {
            return Long.MIN_VALUE;
        }
    }

    private static long sysfsCharge() {
        try (BufferedReader reader = new BufferedReader(new FileReader(SYSFS_CHARGE))) {
            return Long.parseLong(reader.readLine().trim());
        } catch (IOException | RuntimeException unavailable) {
            return -1;
        }
    }

    private void record(long timestamp, long chargeUah) {
        Intent state;
        try {
            state = context.registerReceiver(null, batteryChanged);
        } catch (RuntimeException unavailable) {
            state = null;
        }
        int plugged = state == null ? -1 : state.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1);
        int status = state == null ? -1 : state.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean charging = plugged > 0 || status == BatteryManager.BATTERY_STATUS_CHARGING;
        long currentUa = property(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
        float dischargeMa = currentUa < 0 && currentUa != Long.MIN_VALUE
                ? currentUa / 1000f : Float.NaN;
        trace.addSample(timestamp, plugged == 0 ? Lab14DischargeTrace.stressChargeMah(chargeUah) : -1,
                plugged == 0 ? dischargeMa : Float.NaN, charging);
    }
}
