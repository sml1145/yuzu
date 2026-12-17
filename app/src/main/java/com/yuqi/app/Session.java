package com.yuqi.app;

import android.content.Context;
import android.content.SharedPreferences;

/** 登录态本地持久化：已登录用户再次进入直接进 APP 内部。 */
public class Session {
    private static final String PREFS = "yuqi_session";

    public static void save(Context c, String username, boolean isPlanner) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("username", username)
                .putBoolean("planner", isPlanner)
                .apply();
    }

    public static String username(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("username", null);
    }

    public static boolean isPlanner(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("planner", false);
    }

    public static void setPlanner(Context c, boolean v) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("planner", v).apply();
    }

    public static boolean isLoggedIn(Context c) {
        return username(c) != null && !username(c).isEmpty();
    }

    public static void clear(Context c) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply();
    }
}
