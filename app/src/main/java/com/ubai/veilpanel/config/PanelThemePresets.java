package com.ubai.veilpanel.config;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.LinkedHashMap;
import java.util.Map;
import org.json.JSONObject;

/** Portable visual profiles. No device-specific settings, routing, permissions,
 * wallpaper files, recovery behavior, or saved font files are changed. */
public final class PanelThemePresets {
    private PanelThemePresets(){}
    public static final String[] IDS={"demo","minimal","frosted","glass","readable","orbit","editorial","slate","air","nocturne"};
    public static final String[] NAMES={"Demo","Minimal","Frosted","Glass","Readable","Orbit","Editorial","Slate","Air","Nocturne"};
    public static final String[] DESCRIPTIONS={"Clear Liquid Glass cards and a large centered clock","Compact, clean cards","Soft frost and rounded cards","Translucent, iOS-inspired glass","Larger text and stronger contrast","Sculpted clock and generous rounded cards","Serif text, small corners and wide margins","Compact cards, small corners and a bold clock","Lightweight type and spacious frosted cards","Bold right-aligned clock above solid cards"};
    private static Map<String,Object> base(){
        Map<String,Object> values=new LinkedHashMap<>();
        for(PanelAppearance.Option option:PanelAppearance.OPTIONS)values.put(option.key,option.initial);
        values.put("font_family","system");values.put("dynamic",true);
        values.put("card_blur",0);values.put("blur",24);values.put("glass_opacity",72);
        values.put("isle_glass",false);values.put("reference_glass",false);values.put("kyant_liquid_glass",false);values.put("experimental_glass",false);
        values.put("description_brightness",30);
        values.put("header_clock_visible",true);values.put("header_date_visible",true);
        values.put("header_battery_visible",false);values.put("header_settings_visible",true);values.put("header_close_visible",true);
        values.put("header_clock_alignment","start");values.put("header_date_alignment","start");
        values.put("header_clock_style","plain");values.put("header_clock_leading_zero",false);
        values.put("header_clock_weight",500);values.put("header_clock_spacing",40);
        values.put("header_clock_top_space",0);values.put("header_clock_bottom_space",20);
        values.put("header_date_size",17);values.put("header_date_weight",400);
        values.put("prism_clock_brightness",35);values.put("clock_glass_frost",60);values.put("clock_glass_highlight",65);values.put("clock_glass_refraction",6);values.put("clock_glass_bevel",2);
        values.put("liquid_refraction",10);values.put("liquid_edge",16);values.put("liquid_blur",20);
        values.put("liquid_tint",28);values.put("liquid_highlight",65);values.put("liquid_dispersion",false);values.put("liquid_depth",true);
        return values;
    }
    public static Map<String,Object> values(String id){
        Map<String,Object> v=base();
        switch(id){
            case "minimal":
                v.put("blur",12);v.put("glass_opacity",94);v.put("card_radius",18);v.put("card_padding",12);v.put("card_gap",8);v.put("icon_size",36);v.put("clock_size",32);break;
            case "frosted":
                v.put("reference_glass",true);v.put("card_radius",28);v.put("clock_size",48);v.put("header_clock_alignment","center");v.put("header_date_alignment","center");break;
            case "glass":
                v.put("reference_glass",true);v.put("kyant_liquid_glass",true);v.put("card_radius",28);v.put("glass_opacity",66);
                v.put("clock_size",88);v.put("header_clock_style","liquid");v.put("header_clock_weight",600);
                v.put("header_clock_top_space",-20);v.put("header_clock_alignment","center");v.put("header_date_alignment","center");break;
            case "readable":
                v.put("glass_opacity",98);v.put("headline_size",20);v.put("body_size",18);v.put("time_size",14);v.put("icon_size",48);
                v.put("card_height",104);v.put("card_padding",18);v.put("card_gap",12);v.put("clock_size",48);v.put("description_brightness",85);break;
            case "orbit":
                v.put("reference_glass",true);v.put("blur",28);v.put("glass_opacity",82);
                v.put("clock_size",104);v.put("header_clock_style","sculpted");v.put("header_clock_weight",400);
                v.put("header_clock_alignment","center");v.put("header_date_alignment","center");v.put("header_clock_top_space",-12);v.put("header_clock_bottom_space",28);
                v.put("card_radius",40);v.put("card_padding",18);v.put("card_gap",16);v.put("side_margin",22);v.put("card_height",96);v.put("icon_size",40);break;
            case "editorial":
                v.put("font_family","serif");v.put("glass_opacity",98);v.put("blur",8);
                v.put("clock_size",80);v.put("header_clock_weight",400);v.put("header_clock_spacing",20);v.put("header_date_size",15);v.put("header_date_weight",600);
                v.put("card_radius",8);v.put("card_padding",20);v.put("card_gap",14);v.put("side_margin",28);v.put("icon_size",32);v.put("headline_size",18);v.put("body_size",16);v.put("time_size",12);v.put("preview_lines",2);break;
            case "slate":
                v.put("blur",0);v.put("glass_opacity",100);v.put("clock_size",44);v.put("header_clock_weight",700);v.put("header_clock_bottom_space",12);v.put("header_date_size",14);
                v.put("card_radius",10);v.put("card_height",64);v.put("card_padding",10);v.put("card_gap",4);v.put("side_margin",16);v.put("icon_size",30);v.put("headline_size",14);v.put("body_size",14);v.put("time_size",11);v.put("preview_lines",2);v.put("header_gap",12);break;
            case "air":
                v.put("reference_glass",true);v.put("blur",36);v.put("glass_opacity",76);v.put("clock_size",64);v.put("header_clock_weight",300);v.put("header_date_size",14);
                v.put("header_clock_bottom_space",32);v.put("card_radius",32);v.put("card_padding",18);v.put("card_gap",18);v.put("side_margin",20);v.put("card_height",96);v.put("icon_size",36);v.put("font_weight",400);v.put("description_brightness",60);break;
            case "nocturne":
                v.put("glass_opacity",98);v.put("blur",20);v.put("clock_size",104);v.put("header_clock_style","liquid");v.put("header_clock_weight",900);v.put("header_clock_spacing",15);
                v.put("header_clock_alignment","end");v.put("header_date_alignment","end");v.put("header_date_weight",600);v.put("header_clock_top_space",-20);v.put("header_clock_bottom_space",24);
                v.put("clock_glass_frost",85);v.put("clock_glass_refraction",4);v.put("clock_glass_highlight",50);v.put("card_radius",20);v.put("card_padding",16);v.put("card_gap",10);v.put("side_margin",24);v.put("icon_size",36);v.put("description_brightness",65);break;
            case "demo":
                v.put("blur",0);
                v.put("body_size",15);
                v.put("bottom_action_bottom",48);
                v.put("bottom_actions_fade",true);
                v.put("card_blur",3);
                v.put("card_gap",7);
                v.put("card_height",75);
                v.put("card_padding",10);
                v.put("card_radius",15);
                v.put("card_width",100);
                v.put("clock_glass_bevel",3);
                v.put("clock_glass_frost",40);
                v.put("clock_glass_highlight",44);
                v.put("clock_glass_refraction",0);
                v.put("clock_size",120);
                v.put("control_borders",false);
                v.put("control_icon_size",18);
                v.put("control_surface_size",29);
                v.put("description_brightness",67);
                v.put("dynamic",false);
                v.put("expanded_preview_lines",10);
                v.put("experimental_glass",false);
                v.put("font_family","custom");
                v.put("font_weight",600);
                v.put("glass_opacity",0);
                v.put("header_battery_visible",true);
                v.put("header_clock_alignment","center");
                v.put("header_clock_bottom_space",41);
                v.put("header_clock_leading_zero",true);
                v.put("header_clock_spacing",0);
                v.put("header_clock_style","liquid");
                v.put("header_clock_top_space",-38);
                v.put("header_clock_visible",true);
                v.put("header_clock_weight",900);
                v.put("header_close_visible",false);
                v.put("header_date_alignment","center");
                v.put("header_date_size",25);
                v.put("header_date_visible",true);
                v.put("header_date_weight",671);
                v.put("header_gap",24);
                v.put("header_settings_visible",true);
                v.put("headline_size",15);
                v.put("icon_corner",10);
                v.put("icon_gap",12);
                v.put("icon_size",40);
                v.put("isle_glass",false);
                v.put("kyant_liquid_glass",true);
                v.put("liquid_blur",9);
                v.put("liquid_depth",true);
                v.put("liquid_dispersion",true);
                v.put("liquid_edge",10);
                v.put("liquid_highlight",61);
                v.put("liquid_refraction",24);
                v.put("liquid_tint",0);
                v.put("preview_lines",3);
                v.put("prism_clock_brightness",98);
                v.put("reference_glass",false);
                v.put("side_margin",28);
                v.put("time_size",15);
                break;
            default:throw new IllegalArgumentException("Unknown theme");
        }
        return v;
    }
    private static SharedPreferences history(Context context){return context.getSharedPreferences("panel_theme_history",0);}
    private static void put(SharedPreferences.Editor edit,String key,Object value){
        if(value instanceof Boolean)edit.putBoolean(key,(Boolean)value);
        else if(value instanceof Integer)edit.putInt(key,(Integer)value);
        else if(value instanceof String)edit.putString(key,(String)value);
        else throw new IllegalArgumentException("Unsupported theme value");
    }
    public static void apply(Context context,String id){
        Map<String,Object> values=values(id);
        SharedPreferences prefs=context.getSharedPreferences("veil_panel",0);
        JSONObject previous=new JSONObject();
        try{
            Map<String,?> current=prefs.getAll();
            for(String key:values.keySet())previous.put(key,current.containsKey(key)?current.get(key):JSONObject.NULL);
        }catch(org.json.JSONException invalid){throw new IllegalStateException(invalid);}
        if(!history(context).edit().putString("previous",previous.toString()).commit())throw new IllegalStateException("Cannot save previous look");
        SharedPreferences.Editor edit=prefs.edit();for(var value:values.entrySet())put(edit,value.getKey(),value.getValue());edit.apply();
    }
    public static boolean canUndo(Context context){return history(context).contains("previous");}
    public static boolean undo(Context context){
        String saved=history(context).getString("previous",null);if(saved==null)return false;
        try{
            JSONObject previous=new JSONObject(saved);Map<String,Object> allowed=base();
            java.util.Set<String> required=new java.util.HashSet<>(allowed.keySet());
            allowed.put("control_borders",false);allowed.put("control_surface_size",28);allowed.put("control_icon_size",18);
            allowed.put("bottom_action_bottom",48);allowed.put("bottom_actions_fade",false);
            // Validate completely before writing; restore absent keys as absent.
            Map<String,Object> restored=new LinkedHashMap<>();
            for(String key:allowed.keySet()){
                if(!previous.has(key)){if(required.contains(key))return false;continue;}
                Object value=previous.get(key);
                if(value!=JSONObject.NULL&&!allowed.get(key).getClass().isInstance(value))return false;
                restored.put(key,value);
            }
            SharedPreferences.Editor edit=context.getSharedPreferences("veil_panel",0).edit();
            for(var value:restored.entrySet())if(value.getValue()==JSONObject.NULL)edit.remove(value.getKey());else put(edit,value.getKey(),value.getValue());
            edit.apply();history(context).edit().remove("previous").apply();return true;
        }catch(org.json.JSONException|IllegalArgumentException invalid){return false;}
    }
}
