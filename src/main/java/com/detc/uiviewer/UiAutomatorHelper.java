package com.detc.uiviewer;
/*
 * Copyright (C) 2012 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import com.android.ddmlib.CollectingOutputReceiver;
import com.android.ddmlib.IDevice;
import com.android.ddmlib.RawImage;
import com.android.ddmlib.SyncService;
import com.detc.uiviewer.ui.progressMonitor.IProgressMonitor;
import com.detc.uiviewer.ui.progressMonitor.NullProgressMonitor;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class  UiAutomatorHelper {
    public static final int UI_AUTOMATOR_MIN_API_LEVEL = 16;

    private static final String UI_AUTOMATOR = "/system/bin/uiautomator";
    private static final String UI_AUTOMATOR_DUMP_COMMAND = "dump";
    private static final String UI_DUMP_DEVICE_PATH = "/data/local/tmp/ui_dump.xml";
    private static final int XML_CAPTURE_TIMEOUT_SEC = 40;
    private static final int FILE_WAIT_TIMEOUT_SEC = 10;
    private static final int FILE_WAIT_INTERVAL_MS = 200;
    private static final int PULL_RETRY_COUNT = 3;

    private static boolean supportsUiAutomator(IDevice device) {
        String apiLevelString = device.getProperty(IDevice.PROP_BUILD_API_LEVEL);
        int apiLevel;
        try {
            apiLevel = Integer.parseInt(apiLevelString);
        } catch (NumberFormatException e) {
            apiLevel = UI_AUTOMATOR_MIN_API_LEVEL;
        }
        return apiLevel >= UI_AUTOMATOR_MIN_API_LEVEL;
    }

    private static String runShell(IDevice device, String cmd, int timeoutSec) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        CollectingOutputReceiver receiver = new CollectingOutputReceiver(latch);
        device.executeShellCommand(cmd, receiver, timeoutSec * 1000);
        latch.await(timeoutSec, TimeUnit.SECONDS);
        return receiver.getOutput();
    }

    private static boolean waitForRemoteFile(IDevice device, String path) {
        long deadline = System.currentTimeMillis() + FILE_WAIT_TIMEOUT_SEC * 1000L;
        while (System.currentTimeMillis() < deadline) {
            try {
                String out = runShell(device, "[ -f " + path + " ] && echo EXISTS || echo MISSING", 2);
                if (out.trim().contains("EXISTS")) {
                    String sizeOut = runShell(device, "stat -c %s " + path, 2).trim();
                    try {
                        long size = Long.parseLong(sizeOut);
                        if (size > 0) return true;
                    } catch (NumberFormatException ignored) {
                    }
                }
            } catch (Exception ignored) {}
            try { Thread.sleep(FILE_WAIT_INTERVAL_MS); } catch (InterruptedException ignored) {}
        }
        return false;
    }

    private static boolean tryPullFile(IDevice device, String remote, String local) {
        for (int attempt = 0; attempt < PULL_RETRY_COUNT; attempt++) {
            try {
                SyncService sync = device.getSyncService();
                sync.pullFile(remote, local, SyncService.getNullProgressMonitor());
                File f = new File(local);
                if (f.exists() && f.length() > 0) return true;
            } catch (Exception ignored) {}
            if (attempt < PULL_RETRY_COUNT - 1) {
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            }
        }
        return false;
    }

    private static void killStaleUiAutomator(IDevice device) {
        try {
            runShell(device, "pkill -9 uiautomator 2>/dev/null; killall uiautomator 2>/dev/null; pkill -9 uiat 2>/dev/null", 3);
        } catch (Exception ignored) {}
        try { Thread.sleep(400); } catch (InterruptedException ignored) {}
    }

    private static void getUiHierarchyFile(IDevice device, File dst,
                                           IProgressMonitor monitor, boolean compressed) {
        if (monitor == null) {
            monitor = new NullProgressMonitor();
        }

        monitor.subTask("Preparing device...");
        killStaleUiAutomator(device);
        try {
            runShell(device, "rm -f " + UI_DUMP_DEVICE_PATH, 3);
        } catch (Exception ignored) {}

        monitor.subTask("Taking UI XML snapshot...");
        String dumpCmd;
        if (compressed) {
            dumpCmd = String.format("%s %s --compressed %s", UI_AUTOMATOR,
                    UI_AUTOMATOR_DUMP_COMMAND, UI_DUMP_DEVICE_PATH);
        } else {
            dumpCmd = String.format("%s %s %s", UI_AUTOMATOR,
                    UI_AUTOMATOR_DUMP_COMMAND, UI_DUMP_DEVICE_PATH);
        }

        String dumpOutput;
        try {
            dumpOutput = runShell(device, dumpCmd, XML_CAPTURE_TIMEOUT_SEC);
        } catch (Exception e) {
            throw new RuntimeException("uiautomator dump command failed: " + e.getMessage(), e);
        }

        if (dumpOutput.contains("dumped")) {
            // success — proceed
        } else if (dumpOutput.contains("ERROR")) {
            throw new RuntimeException("UI is busy, cannot dump");
        } else {
            throw new RuntimeException("uiautomator dump failed: " + dumpOutput.trim());
        }

        try {
            runShell(device, "sync", 3);
        } catch (Exception ignored) {}

        if (!waitForRemoteFile(device, UI_DUMP_DEVICE_PATH)) {
            throw new RuntimeException("dump finished but file not ready on device (path="
                    + UI_DUMP_DEVICE_PATH + ", dump output=" + dumpOutput.trim() + ")");
        }

        monitor.subTask("Pull UI XML snapshot from device...");
        if (!tryPullFile(device, UI_DUMP_DEVICE_PATH, dst.getAbsolutePath())) {
            throw new RuntimeException("Failed to pull XML after " + PULL_RETRY_COUNT + " retries");
        }
    }

    public static UiAutomatorResult takeSnapshot(IProgressMonitor monitor)
            throws UiAutomatorException {
        List<IDevice> devices = DebugBridge.getDevices();
        if (devices.isEmpty()) {
            return null;
        }
        return takeSnapshot(devices.get(0), monitor, false);
    }

    public static UiAutomatorResult takeSnapshot(IDevice device, IProgressMonitor monitor)
            throws UiAutomatorException {
        return takeSnapshot(device, monitor, false);
    }

    public static UiAutomatorResult takeSnapshot(IDevice device, IProgressMonitor monitor,
           boolean compressed) throws UiAutomatorException {
        if (monitor == null) {
            monitor = new NullProgressMonitor();
        }

        monitor.subTask("Checking if device support UI Automator");
        if (!supportsUiAutomator(device)) {
            String msg = "UI Automator requires a device with API Level "
                                + UI_AUTOMATOR_MIN_API_LEVEL;
            throw new UiAutomatorException(msg, null);
        }

        monitor.subTask("Creating temporary files for uiautomator results.");
        File tmpDir = null;
        File xmlDumpFile = null;
        File screenshotFile = null;
        try {
            tmpDir = File.createTempFile("uiautomatorviewer_", "");
            tmpDir.delete();
            if (!tmpDir.mkdirs())
                throw new IOException("Failed to mkdir");
            xmlDumpFile = File.createTempFile("dump_", ".uix", tmpDir);
            screenshotFile = File.createTempFile("screenshot_", ".png", tmpDir);
        } catch (Exception e) {
            String msg = "Error while creating temporary file to save snapshot: "
                    + e.getMessage();
            throw new UiAutomatorException(msg, e);
        }

        tmpDir.deleteOnExit();
        xmlDumpFile.deleteOnExit();
        screenshotFile.deleteOnExit();

        monitor.subTask("Obtaining UI hierarchy");
        try {
            getUiHierarchyFile(device, xmlDumpFile, monitor, compressed);
        } catch (Exception e) {
            String msg = "Error while obtaining UI hierarchy XML file: " + e.getMessage();
            throw new UiAutomatorException(msg, e);
        }

        UiAutomatorModel model;
        monitor.subTask("Parsing UI hierarchy file");
        try {
            model = new UiAutomatorModel(xmlDumpFile);
        } catch (Exception e) {
            String msg = "Error while parsing UI hierarchy XML file: " + e.getMessage();
            throw new UiAutomatorException(msg, e);
        }

        monitor.subTask("Obtaining device screenshot");
        RawImage rawImage;
        try {
            rawImage = device.getScreenshot();
        } catch (Exception e) {
            String msg = "Error taking device screenshot: " + e.getMessage();
            throw new UiAutomatorException(msg, e);
        }

        monitor.subTask("Writing out the screenshot");
        BufferedImage screenshot = rawImage.asBufferedImage();
        try {
            ImageIO.write(screenshot, "png", screenshotFile);
        } catch (IOException ignored) {}

        monitor.subTask("Task done!");
        return new UiAutomatorResult(xmlDumpFile, model, screenshot);
    }

    @SuppressWarnings("serial")
    public static class UiAutomatorException extends Exception {
        public UiAutomatorException(String msg, Throwable t) {
            super(msg, t);
        }
    }

    public static class UiAutomatorResult {
        public final File uiHierarchy;
        public final UiAutomatorModel model;
        public final BufferedImage screenshot;

        public UiAutomatorResult(File uiXml, UiAutomatorModel m, BufferedImage s) {
            uiHierarchy = uiXml;
            model = m;
            screenshot = s;
        }
    }
}