package com.ubai.veilpanel.ui;

import android.content.Context;

/** Fixed-look experiment; switching it off leaves the previous material intact. */
public final class IsleGlassOptions {
 private IsleGlassOptions(){}
 public static boolean enabled(Context context){return context.getSharedPreferences("veil_panel",0).getBoolean("isle_glass",false);}
 static final int BLUR=28; // Existing software blur maps 28 to the reference's radius 14.
}
