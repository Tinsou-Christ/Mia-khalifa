package com.corex.vps.utils;

public final class Constants {
    private Constants() {}
    public static final String KEY_ACTIVE_SERVER = "active_server_id";
    public static final int MONITOR_INTERVAL_SEC = 5;
    public static final String CH_ALERTS = "corex_alerts";
    // One-shot command that prints all dashboard stats in a parseable form.
    public static final String STATS_CMD = String.join(" && ",
        "echo HOST=$(hostname)",
        "echo IP=$(hostname -I | awk '{print $1}')",
        "echo OS=$(. /etc/os-release; echo $PRETTY_NAME)",
        "echo KERNEL=$(uname -r)",
        "echo UPTIME=$(uptime -p)",
        "echo LOAD=$(cat /proc/loadavg | awk '{print $1\",\"$2\",\"$3}')",
        "echo CPU=$(top -bn1 | grep 'Cpu(s)' | awk '{print $2+$4}')",
        "echo MEM=$(free | awk '/Mem:/{printf \"%.1f\", $3/$2*100}')",
        "echo DISK=$(df / | awk 'NR==2{print $5}' | tr -d %)");
}