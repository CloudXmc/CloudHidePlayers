package com.cloudxmc.hideplayers.util;

public final class PlatformSupport {
    private static Boolean folia;
    private PlatformSupport() { }

    public static synchronized boolean detectFolia() {
        if (folia == null) {
            try {
                Class.forName("io.papermc.paper.threadedregions.RegionizedServer", false,
                        PlatformSupport.class.getClassLoader());
                folia = true;
            } catch (ClassNotFoundException exception) {
                folia = false;
            }
        }
        return folia;
    }
}
