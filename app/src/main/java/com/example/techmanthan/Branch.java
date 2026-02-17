package com.example.techmanthan;

public class Branch {
    private String name;
    private int icon; // Ab ye image ka resource ID (int) store karega

    public Branch() {} // Firebase ke liye zaroori hai

    public Branch(String name, int icon) {
        this.name = name;
        this.icon = icon;
    }

    public String getName() { return name; }
    public int getIcon() { return icon; }

    public void setName(String name) { this.name = name; }
    public void setIcon(int icon) { this.icon = icon; }
}