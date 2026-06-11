package com.corex.vps.repository;

import com.corex.vps.models.SystemStats;
import com.corex.vps.ssh.SshManager;
import com.corex.vps.utils.Constants;
import com.corex.vps.utils.StatsParser;

public class MonitoringRepository {
    private final SshManager ssh;
    public MonitoringRepository(SshManager ssh) { this.ssh = ssh; }

    public SystemStats fetchStats() throws Exception {
        return StatsParser.parse(ssh.exec(Constants.STATS_CMD));
    }
    public void reboot() throws Exception { ssh.exec("sudo reboot"); }
    public void shutdown() throws Exception { ssh.exec("sudo shutdown -h now"); }
}