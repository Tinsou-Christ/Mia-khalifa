package com.corex.vps.models;

public class FileItem {
    public final String name, parentPath, permissions;
    public final boolean directory;
    public final long size, mtime;
    public FileItem(String name, String parentPath, boolean directory, long size, String permissions, long mtime) {
        this.name = name; this.parentPath = parentPath; this.directory = directory;
        this.size = size; this.permissions = permissions; this.mtime = mtime;
    }
    public String fullPath() {
        return parentPath.endsWith("/") ? parentPath + name : parentPath + "/" + name;
    }
}