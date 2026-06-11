package com.corex.vps.models;

public class SystemStats {
    public String hostname, os, kernel, ip, uptime, loadAvg;
    public double cpuPercent, ramPercent, diskPercent;
    public long rxBytes, txBytes;
}