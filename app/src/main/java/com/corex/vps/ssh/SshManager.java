package com.corex.vps.ssh;

import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class SshManager {
    private Session session;

    public synchronized void connect(SshSession cfg) throws Exception {
        JSch jsch = new JSch();
        if (cfg.privateKey != null && !cfg.privateKey.isEmpty()) {
            jsch.addIdentity("corex-key", cfg.privateKey.getBytes(StandardCharsets.UTF_8), null, null);
        }
        session = jsch.getSession(cfg.username, cfg.host, cfg.port);
        if (cfg.password != null && !cfg.password.isEmpty()) session.setPassword(cfg.password);
        Properties props = new Properties();
        props.put("StrictHostKeyChecking", "no"); // verify fingerprint in production
        session.setConfig(props);
        session.setServerAliveInterval(15000);
        session.connect(20000);
    }

    /** Run a single command and return combined stdout. */
    public String exec(String command) throws Exception {
        if (session == null || !session.isConnected()) throw new IllegalStateException("Not connected");
        ChannelExec channel = (ChannelExec) session.openChannel("exec");
        channel.setCommand(command);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        channel.setOutputStream(out);
        channel.setErrStream(out);
        InputStream in = channel.getInputStream();
        channel.connect();
        byte[] buf = new byte[4096];
        while (true) {
            while (in.available() > 0) { int i = in.read(buf); if (i < 0) break; out.write(buf, 0, i); }
            if (channel.isClosed()) { if (in.available() > 0) continue; break; }
            Thread.sleep(50);
        }
        channel.disconnect();
        return out.toString(StandardCharsets.UTF_8.name());
    }

    public Session raw() { return session; }
    public boolean isConnected() { return session != null && session.isConnected(); }
    public void disconnect() { if (session != null) session.disconnect(); }
}