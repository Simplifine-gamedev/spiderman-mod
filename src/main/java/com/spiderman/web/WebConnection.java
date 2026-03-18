package com.spiderman.web;

import net.minecraft.util.math.Vec3d;

public class WebConnection {
    private final Vec3d attachmentPoint;
    private double webLength;
    private final double initialWebLength;
    private Vec3d velocity;
    private long startTime;
    private boolean isSwinging;
    private boolean isGrapplePull; // For double-K pull mode
    private boolean isZipGun; // For double-click zip gun
    private boolean isWallZip; // For wall-mounted zip (right-click while climbing)
    private int ticksExisted;

    public WebConnection(Vec3d attachmentPoint, Vec3d playerPos) {
        this.attachmentPoint = attachmentPoint;
        this.webLength = attachmentPoint.distanceTo(playerPos);
        this.initialWebLength = this.webLength;
        this.velocity = Vec3d.ZERO;
        this.startTime = System.currentTimeMillis();
        this.isSwinging = false;
        this.isGrapplePull = false;
        this.isZipGun = false;
        this.isWallZip = false;
        this.ticksExisted = 0;
    }

    public Vec3d getAttachmentPoint() {
        return attachmentPoint;
    }

    public double getWebLength() {
        return webLength;
    }

    public Vec3d getVelocity() {
        return velocity;
    }

    public void setVelocity(Vec3d velocity) {
        this.velocity = velocity;
    }

    public long getStartTime() {
        return startTime;
    }

    public boolean isSwinging() {
        return isSwinging;
    }

    public void setSwinging(boolean swinging) {
        this.isSwinging = swinging;
    }

    public float getSwingProgress() {
        // Returns 0-1 based on how long we've been connected (for animation)
        long elapsed = System.currentTimeMillis() - startTime;
        return Math.min(1.0f, elapsed / 200.0f); // 200ms to full extension
    }

    public boolean isGrapplePull() {
        return isGrapplePull;
    }

    public void setGrapplePull(boolean grapplePull) {
        this.isGrapplePull = grapplePull;
    }

    public boolean isZipGun() {
        return isZipGun;
    }

    public void setZipGun(boolean zipGun) {
        this.isZipGun = zipGun;
    }

    public boolean isWallZip() {
        return isWallZip;
    }

    public void setWallZip(boolean wallZip) {
        this.isWallZip = wallZip;
    }

    public void shortenWeb(double amount) {
        this.webLength = Math.max(3.0, this.webLength - amount);
    }

    public double getInitialWebLength() {
        return initialWebLength;
    }

    public void tick() {
        ticksExisted++;
    }

    public int getTicksExisted() {
        return ticksExisted;
    }
}
