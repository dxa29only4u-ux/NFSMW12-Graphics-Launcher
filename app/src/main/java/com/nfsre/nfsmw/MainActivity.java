package com.nfsre.nfsmw;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private static final String PREFS = "nfsmw_graphics";
    private static final String[] QUALITY = {"Performance", "Balanced", "Quality"};
    private static final int[] QUALITY_VALUES = {0, 1, 2};
    private static final String[] FPS = {"30 FPS", "45 FPS", "60 FPS", "Unlimited"};
    private static final int[] FPS_VALUES = {30, 45, 60, 0};
    private static final String[] RENDER_SCALE = {
        "100% (Native)", "90%", "80%", "75%", "70%", "60%", "50%"
    };
    private static final int[] RENDER_SCALE_VALUES = {100, 90, 80, 75, 70, 60, 50};
    private static final String[] PROFILES = {
        "Custom", "Smooth 45 FPS", "Balanced 60 FPS", "Visual 60 FPS", "Battery Saver 30 FPS"
    };
    private static final int[] PROFILE_QUALITY = {2, 0, 1, 2, 0};
    private static final int[] PROFILE_FPS = {60, 45, 60, 60, 30};
    private Spinner qualitySpinner, fpsSpinner, profileSpinner, renderScaleSpinner;
    private boolean updatingProfile;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(8,13,23));
        getWindow().setNavigationBarColor(Color.rgb(8,13,23));
        setContentView(buildUi());
    }

    private android.view.View buildUi() {
        int bg=Color.rgb(8,13,23), panel=Color.rgb(17,25,40), cyan=Color.rgb(53,213,255);
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(bg);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22),dp(30),dp(22),dp(26));
        scroll.addView(root);
        root.addView(label("PRE-LAUNCH CONFIGURATION",11,cyan,true));
        TextView title=label("NEED FOR SPEED",28,Color.WHITE,true);
        title.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));
        root.addView(title);
        root.addView(label("MOST WANTED  ·  GRAPHICS MENU",13,0xff91a0b3,true));
        TextView desc=label(
            "Pilih profil cepat, kualitas grafis, batas FPS, dan render scale. "
            + "Render scale mengatur ukuran buffer/swapchain Vulkan, bukan resolusi fisik layar.",
            14,0xff91a0b3,false);
        LinearLayout.LayoutParams dp=lp(-1,-2);
        dp.topMargin=dp(18);
        dp.bottomMargin=dp(18);
        root.addView(desc,dp);

        profileSpinner=setting(root,"QUICK PROFILE",PROFILES,panel,cyan);
        qualitySpinner=setting(root,"GRAPHICS QUALITY",QUALITY,panel,cyan);
        fpsSpinner=setting(root,"FRAME RATE LIMIT",FPS,panel,cyan);
        renderScaleSpinner=setting(root,"RENDER RESOLUTION SCALE",RENDER_SCALE,panel,cyan);

        SharedPreferences p=getSharedPreferences(PREFS,MODE_PRIVATE);
        int savedQuality=p.getInt("quality",2);
        int savedFps=p.getInt("fps_cap",60);
        int savedRenderScale=p.getInt("render_scale",100);
        qualitySpinner.setSelection(index(QUALITY_VALUES,savedQuality));
        fpsSpinner.setSelection(index(FPS_VALUES,savedFps));
        renderScaleSpinner.setSelection(index(RENDER_SCALE_VALUES,savedRenderScale));
        profileSpinner.setSelection(findProfile(savedQuality,savedFps));
        profileSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                if (updatingProfile) return;
                updatingProfile=true;
                if (position>0) {
                    qualitySpinner.setSelection(index(QUALITY_VALUES,PROFILE_QUALITY[position]));
                    fpsSpinner.setSelection(index(FPS_VALUES,PROFILE_FPS[position]));
                }
                updatingProfile=false;
            }
        });

        Button play=button("APPLY  ·  START GAME",cyan,bg);
        LinearLayout.LayoutParams bp=lp(-1,dp(54));
        bp.topMargin=dp(14);
        root.addView(play,bp);
        play.setOnClickListener(v->launchGame());

        Button reset=button("RESET DEFAULT",panel,Color.WHITE);
        LinearLayout.LayoutParams rp=lp(-1,dp(48));
        rp.topMargin=dp(10);
        root.addView(reset,rp);
        reset.setOnClickListener(v->{
            updatingProfile=true;
            profileSpinner.setSelection(0);
            qualitySpinner.setSelection(2);
            fpsSpinner.setSelection(2);
            renderScaleSpinner.setSelection(0);
            updatingProfile=false;
        });

        TextView foot=label("BASE: NFS MOST WANTED v1.0.9  ·  ARM64",10,0xff91a0b3,true);
        foot.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp=lp(-1,-2);
        fp.topMargin=dp(22);
        root.addView(foot,fp);
        return scroll;
    }

    private Spinner setting(LinearLayout root,String title,String[] values,int panel,int accent) {
        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(15),dp(13),dp(15),dp(13));
        box.setBackground(round(panel,dp(13)));
        LinearLayout.LayoutParams p=lp(-1,-2);
        p.bottomMargin=dp(12);
        root.addView(box,p);
        box.addView(label(title,11,accent,true));
        Spinner s=new Spinner(this);
        ArrayAdapter<String> a=new ArrayAdapter<>(
            this,android.R.layout.simple_spinner_item,values);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        s.setAdapter(a);
        LinearLayout.LayoutParams sp=lp(-1,dp(48));
        sp.topMargin=dp(7);
        box.addView(s,sp);
        return s;
    }

    private void launchGame() {
        getSharedPreferences(PREFS,MODE_PRIVATE).edit()
            .putInt("quality",QUALITY_VALUES[qualitySpinner.getSelectedItemPosition()])
            .putInt("fps_cap",FPS_VALUES[fpsSpinner.getSelectedItemPosition()])
            .putInt("render_scale",RENDER_SCALE_VALUES[renderScaleSpinner.getSelectedItemPosition()])
            .apply();
        startActivity(new Intent(this,GameActivity.class));
    }

    private int findProfile(int quality,int fps) {
        for(int i=1;i<PROFILES.length;i++) {
            if(PROFILE_QUALITY[i]==quality && PROFILE_FPS[i]==fps) return i;
        }
        return 0;
    }

    private TextView label(String t,int size,int color,boolean bold) {
        TextView v=new TextView(this);
        v.setText(t);
        v.setTextSize(size);
        v.setTextColor(color);
        if(bold) v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return v;
    }

    private Button button(String t,int color,int fg) {
        Button b=new Button(this);
        b.setText(t);
        b.setTextColor(fg);
        b.setTextSize(13);
        b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackground(round(color,dp(12)));
        return b;
    }

    private GradientDrawable round(int color,int radius) {
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private LinearLayout.LayoutParams lp(int w,int h) {
        return new LinearLayout.LayoutParams(w,h);
    }

    private int dp(float n) {
        return Math.round(n*getResources().getDisplayMetrics().density);
    }

    private static int index(int[] values,int value) {
        for(int i=0;i<values.length;i++) {
            if(values[i]==value) return i;
        }
        return 0;
    }
}
