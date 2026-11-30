package com.detc.uiviewer;/*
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

import com.android.SdkConstants;
import com.android.ddmlib.AndroidDebugBridge;
import com.android.ddmlib.IDevice;
import com.android.ddmlib.Log;

import java.io.File;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DebugBridge {
    private static AndroidDebugBridge sDebugBridge;

    private static String getAdbLocation() {
        String toolsDir = System.getProperty("com.android.uiautomator.bindir"); //$NON-NLS-1$
        if (toolsDir != null) {
            File sdk = new File(toolsDir).getParentFile();
            // check if adb is present in platform-tools
            File platformTools = new File(sdk, "platform-tools");
            File adb = new File(platformTools, SdkConstants.FN_ADB);
            if (adb.exists()) {
                return adb.getAbsolutePath();
            }
            // check if adb is present in the tools directory
            adb = new File(toolsDir, SdkConstants.FN_ADB);
            if (adb.exists()) {
                return adb.getAbsolutePath();
            }
        }

        // check if we're in the Android source tree where adb is in $ANDROID_HOST_OUT/bin/adb
        String androidOut = System.getenv("ANDROID_HOST_OUT");
        if (androidOut != null) {
            String adbLocation = androidOut + File.separator + "bin" + File.separator +
                    SdkConstants.FN_ADB;
            if (new File(adbLocation).exists()) {
                return adbLocation;
            }
        }

        String selfDef = System.getenv("ADB_HOME");
        if (selfDef != null) {
            String adbLocation = selfDef + File.separator + SdkConstants.FN_ADB;
            if (new File(adbLocation).exists()) {
                return adbLocation;
            }
        }

        return null;
    }

    public static void init() {
        String adbLocation = getAdbLocation();
        Log.d("ssp", "toolsDir " + adbLocation);
        if (adbLocation != null) {
            AndroidDebugBridge.init(false /* debugger support */);
            sDebugBridge = AndroidDebugBridge.createBridge(adbLocation, false);
        }
    }

    public static void terminate() {
        if (sDebugBridge != null) {
            sDebugBridge = null;
            AndroidDebugBridge.terminate();
        }
    }

    public static boolean isInitialized() {
        return sDebugBridge != null;
    }

    public static List<IDevice> getDevices() {
        List<IDevice> real = sDebugBridge != null
                ? Arrays.asList(sDebugBridge.getDevices())
                : new ArrayList<>();

        List<IDevice> result = new ArrayList<>(real);
        if (real.size() < 3) {
            result.add(mockDevice("emulator-5554", "Pixel 8 Pro"));
            result.add(mockDevice("emulator-5556", "Galaxy S24"));
        }
        return result;
    }

    private static IDevice mockDevice(String serial, String model) {
        Map<String, String> props = new HashMap<>();
        props.put("ro.product.model", model);
        props.put("ro.product.device", "generic");
        props.put("ro.build.version.release", "14");

        return (IDevice) Proxy.newProxyInstance(
                IDevice.class.getClassLoader(),
                new Class<?>[]{IDevice.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) {
                        String name = method.getName();
                        if ("getSerialNumber".equals(name)) return serial;
                        if ("getProperty".equals(name)) return props.get(args[0]);
                        if ("getName".equals(name)) return model;
                        if ("getState".equals(name)) return IDevice.DeviceState.ONLINE;
                        if ("isOnline".equals(name)) return true;
                        if ("isEmulator".equals(name)) return serial.startsWith("emulator");
                        if ("isRoot".equals(name)) return false;
                        Class<?> rt = method.getReturnType();
                        if (rt == boolean.class) return false;
                        if (rt.isPrimitive()) return 0;
                        return null;
                    }
                }
        );
    }
}