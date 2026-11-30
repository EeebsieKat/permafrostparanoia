package net.mcreator.permafrostparanoia.skating;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;

public final class SkateData {

    public final Deque<Double> yawWindow = new ArrayDeque<>();
    public double yawSum = 0.0;
    public float yawPrev = 0.0f;
    public int driftCooldown = 0;

    public int driftTicksLeft = 0;
    public Vec3 driftVec = Vec3.ZERO;
    public Vec3 lookAtDrift = Vec3.ZERO;

    public Vec3 lastPos = Vec3.ZERO;
    public boolean posInitialized = false;

    public int dustTick = 0;

    public void clearWindow() {
        yawWindow.clear();
        yawSum = 0.0;
    }

    public void pushYawDelta(double deltaDegrees) {
        yawWindow.addLast(deltaDegrees);
        yawSum += deltaDegrees;
        if (yawWindow.size() > SkateTuning.DRIFT_WINDOW_TICKS) {
            yawSum -= yawWindow.pollFirst();
        }
    }
}