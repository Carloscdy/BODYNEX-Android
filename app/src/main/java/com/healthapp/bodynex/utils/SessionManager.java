package com.healthapp.bodynex.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF = "bodynex_session";
    private static final String KEY_TOKEN = "token";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";
    private static final String KEY_PROFILE = "profile_complete";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void saveSession(String token, String name, String email,
                            String role, boolean profileComplete) {
        prefs.edit()
                .putString(KEY_TOKEN, token)
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .putString(KEY_ROLE, role)
                .putBoolean(KEY_PROFILE, profileComplete)
                .apply();
    }

    /** Keeps the drawer header in sync after the user edits their name. */
    public void saveName(String name) {
        prefs.edit().putString(KEY_NAME, name).apply();
    }

    public void setProfileComplete(boolean complete) {
        prefs.edit().putBoolean(KEY_PROFILE, complete).apply();
    }

    public String getToken()           { return prefs.getString(KEY_TOKEN, null); }
    public String getName()            { return prefs.getString(KEY_NAME, ""); }
    public String getEmail()           { return prefs.getString(KEY_EMAIL, ""); }
    public String getRole()            { return prefs.getString(KEY_ROLE, "USER"); }
    public boolean isLoggedIn()        { return getToken() != null; }
    public boolean isProfileComplete() { return prefs.getBoolean(KEY_PROFILE, false); }
    public void logout()               { prefs.edit().clear().apply(); }
}