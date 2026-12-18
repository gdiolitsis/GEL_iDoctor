package com.gel.cleaner;

import android.graphics.Color;
import android.os.Build;
import android.text.TextUtils;
import android.widget.TextView;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Renders GEL log font colors as native Android spans.
 * Unlike relying on Html.fromHtml() to interpret the color attribute,
 * this explicitly applies the requested color to the displayed text.
 */
final class GelLogColorFormatter {
    private static final Pattern FONT_COLOR = Pattern.compile(
            "<font\\s+color\\s*=\\s*['\"]?(#[0-9a-fA-F]{6,8})['\"]?\\s*>(.*?)</font>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private GelLogColorFormatter() {}

    static void configureLogView(TextView view) {
        view.setTextColor(Color.WHITE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // We already supply a dark surface and explicit semantic colors.
            // Never change global accessibility / display color settings.
            view.setForceDarkAllowed(false);
        }
    }

    static void appendRendered(TextView view, CharSequence current, CharSequence addition) {
        // Explicit SPANNABLE buffer preserves old and new native spans on the widget.
        view.setText(TextUtils.concat(current, addition), TextView.BufferType.SPANNABLE);
    }

    static CharSequence render(String html) {
        if (html == null || html.isEmpty()) return "";
        Matcher matcher = FONT_COLOR.matcher(html);
        SpannableStringBuilder output = new SpannableStringBuilder();
        int last = 0;
        while (matcher.find()) {
            appendHtml(output, html.substring(last, matcher.start()));
            int start = output.length();
            appendHtml(output, matcher.group(2));
            if (start < output.length()) {
                output.setSpan(new ForegroundColorSpan(Color.parseColor(matcher.group(1))),
                        start, output.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            last = matcher.end();
        }
        appendHtml(output, html.substring(last));
        return output;
    }

    private static void appendHtml(SpannableStringBuilder output, String fragment) {
        if (!fragment.isEmpty()) {
            output.append(Html.fromHtml(fragment, Html.FROM_HTML_MODE_LEGACY));
        }
    }
}
