package dev.ionmatica.client;

public final class IonmaticaState {
    private static boolean hudVisible = true;
    private static int completed;
    private static int total;
    private static String status = "Waiting for Litematica";

    private IonmaticaState() {}

    public static boolean isHudVisible() { return hudVisible; }
    public static void setHudVisible(boolean value) { hudVisible = value; }
    public static int getCompleted() { return completed; }
    public static int getTotal() { return total; }
    public static String getStatus() { return status; }
    public static int getPercent() { return total <= 0 ? 0 : Math.min(100, completed * 100 / total); }

    public static void setProgress(int done, int all, String newStatus) {
        completed = Math.max(0, done);
        total = Math.max(0, all);
        status = newStatus == null ? "Idle" : newStatus;
    }
}
