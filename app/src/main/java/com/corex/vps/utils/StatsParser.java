package com.corex.vps.utils;

import com.corex.vps.models.SystemStats;

public class StatsParser {
    public static SystemStats parse(String raw) {
        SystemStats s = new SystemStats();
        for (String line : raw.split("\\n")) {
            int eq = line.indexOf('=');
            if (eq < 0) continue;
            String k = line.substring(0, eq).trim();
            String v = line.substring(eq + 1).trim();
            switch (k) {
                case "HOST": s.hostname = v; break;
                case "IP": s.ip = v; break;
                case "OS": s.os = v; break;
                case "KERNEL": s.kernel = v; break;
                case "UPTIME": s.uptime = v; break;
                case "LOAD": s.loadAvg = v; break;
                case "CPU": s.cpuPercent = safe(v); break;
                case "MEM": s.ramPercent = safe(v); break;
                case "DISK": s.diskPercent = safe(v); break;
            }
        }
        return s;
    }
    private static double safe(String v) { try { return Double.parseDouble(v); } catch (Exception e) { return 0; } }
}