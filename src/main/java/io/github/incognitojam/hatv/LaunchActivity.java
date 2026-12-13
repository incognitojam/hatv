package io.github.incognitojam.hatv;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LaunchActivity extends Activity {
    private static final Pattern EPISODE = Pattern.compile("hatv://iplayer/episode/([a-z0-9]{8})");
    private static final Pattern LAUNCH = Pattern.compile(
            "(?:market://launch\\?id=|hatv://launch/)([a-zA-Z][a-zA-Z0-9_]*(?:\\.[a-zA-Z][a-zA-Z0-9_]*)+)");

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        try {
            Intent request = getIntent();
            if (!Intent.ACTION_VIEW.equals(request.getAction()) || request.getData() == null) {
                return;
            }

            Intent target = resolve(request.getDataString());
            if (target != null) {
                startActivity(target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            }
        } catch (ActivityNotFoundException | SecurityException ignored) {
            // A target may be missing, disabled or restricted.
        } finally {
            finish();
        }
    }

    private Intent resolve(String link) {
        Matcher episode = EPISODE.matcher(link);
        if (episode.matches()) {
            return playback(episode.group(1));
        }

        switch (link) {
            case "hatv://iplayer/live/bbc_one":
                return playback("bbc_one_london/live");
            case "hatv://iplayer/live/bbc_two":
                return playback("bbc_two_england/live");
            case "hatv://iplayer/live/bbc_news":
                return playback("bbc_news24/live");
            case "hatv://iplayer/live/bbc_parliament":
                return playback("bbc_parliament/live");
        }

        Matcher match = LAUNCH.matcher(link);
        if (!match.matches()) {
            return null;
        }
        String name = match.group(1);
        Intent tv = launcher(name, Intent.CATEGORY_LEANBACK_LAUNCHER);
        return tv != null ? tv : launcher(name, Intent.CATEGORY_LAUNCHER);
    }

    private static Intent playback(String path) {
        Uri uri = Uri.parse("https://www.live.bbctvapps.co.uk/tap/iplayer?deeplink=tv/playback/" + path);
        return new Intent(Intent.ACTION_VIEW, uri).setPackage("bbc.iplayer.android");
    }

    private Intent launcher(String name, String category) {
        Intent intent = new Intent(Intent.ACTION_MAIN).addCategory(category).setPackage(name);
        for (ResolveInfo result : getPackageManager().queryIntentActivities(intent, 0)) {
            ActivityInfo activity = result.activityInfo;
            if (activity.exported && activity.permission == null && name.equals(activity.packageName)) {
                return intent.setClassName(name, activity.name);
            }
        }
        return null;
    }
}
