package com.anyNews.anynews.Utils;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.res.ResourcesCompat;

import com.anyNews.anynews.Application.AppController;
import com.anyNews.anynews.R;

public class AppLanguagesFonts {
    static Context context;
    private static AppLanguagesFonts appLanguagesFonts;

    private AppLanguagesFonts(Context context) {
        this.context = context;
    }

    public static AppLanguagesFonts getInstance(Context context) {
        if (appLanguagesFonts == null) {
            appLanguagesFonts = new AppLanguagesFonts(context);
        }
        return appLanguagesFonts;
    }

    private static Context fontContext() {
        if (context != null) {
            return context;
        }
        AppController app = AppController.getInstance();
        return app != null ? app.getApplicationContext() : null;
    }

    private static Typeface loadFont(int fontRes) {
        Context c = fontContext();
        if (c == null) {
            return Typeface.DEFAULT;
        }
        Typeface tf = ResourcesCompat.getFont(c, fontRes);
        return tf != null ? tf : Typeface.DEFAULT;
    }

    public static Typeface getTeluguFont() {
        return loadFont(R.font.sreekrushnadevaraya_regular);
    }

    public static Typeface getTamilLanguage() {
        return loadFont(R.font.mallannaregular);
    }

    public static Typeface getEnglisLanguage() {
        return loadFont(R.font.mallannaregular);
    }

    public static void setTypeFace(TextView view) {
        int languageId = SharedPrefsData.getInt(context, Constants.LanguageID, Constants.PREF_NAME);
        if (languageId == 4) {
            view.setTypeface(AppLanguagesFonts.getTamilLanguage());
        } else {
            if (languageId != 1) {
                view.setTypeface(AppLanguagesFonts.getTeluguFont());
            }
        }

    }

}
