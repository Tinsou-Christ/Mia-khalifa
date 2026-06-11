package com.corex.vps.ssh;

public class SshSession {
    public final String host;
    public final int port;
    public final String username;
    public final String password;     // optional
    public final String privateKey;   // optional PEM

    public SshSession(String host, int port, String username, String password, String privateKey) {
        this.host = host; this.port = port; this.username = username;
        this.password = password; this.privateKey = privateKey;
    }
}