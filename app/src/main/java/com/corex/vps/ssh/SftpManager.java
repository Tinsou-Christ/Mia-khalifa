package com.corex.vps.ssh;

import com.corex.vps.models.FileItem;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.SftpATTRS;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

public class SftpManager {
    private final SshManager ssh;
    public SftpManager(SshManager ssh) { this.ssh = ssh; }

    public List<FileItem> list(String path) throws Exception {
        ChannelSftp ch = (ChannelSftp) ssh.raw().openChannel("sftp");
        ch.connect();
        try {
            List<FileItem> items = new ArrayList<>();
            Vector<ChannelSftp.LsEntry> entries = ch.ls(path);
            for (ChannelSftp.LsEntry e : entries) {
                String name = e.getFilename();
                if (name.equals(".") || name.equals("..")) continue;
                SftpATTRS a = e.getAttrs();
                items.add(new FileItem(name, path, a.isDir(), a.getSize(),
                        a.getPermissionsString(), a.getMTime() * 1000L));
            }
            return items;
        } finally { ch.disconnect(); }
    }

    public void upload(String localPath, String remotePath) throws Exception {
        ChannelSftp ch = (ChannelSftp) ssh.raw().openChannel("sftp");
        ch.connect();
        try { ch.put(localPath, remotePath); } finally { ch.disconnect(); }
    }

    public void download(String remotePath, String localPath) throws Exception {
        ChannelSftp ch = (ChannelSftp) ssh.raw().openChannel("sftp");
        ch.connect();
        try { ch.get(remotePath, localPath); } finally { ch.disconnect(); }
    }

    public void mkdir(String path) throws Exception { op(c -> c.mkdir(path)); }
    public void rm(String path) throws Exception { op(c -> c.rm(path)); }
    public void rename(String from, String to) throws Exception { op(c -> c.rename(from, to)); }

    private interface SftpOp { void run(ChannelSftp c) throws Exception; }
    private void op(SftpOp o) throws Exception {
        ChannelSftp ch = (ChannelSftp) ssh.raw().openChannel("sftp");
        ch.connect();
        try { o.run(ch); } finally { ch.disconnect(); }
    }
}