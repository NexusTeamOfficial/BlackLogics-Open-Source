package com.nexusteam.internal.beans;

import com.google.gson.annotations.Expose;

/**
 * One entry from events.json (SWP / BlackLogics system events).
 * Same idea as ComponentBean for component.json.
 */
public class CustomEventBean {

    @Expose public String name;
    @Expose public String code;
    @Expose public String headerSpec;
    @Expose public String var;          // target type hint: "", "WebView", "ScrollView", component name…
    @Expose public String icon;
    @Expose public String listener;     // listener group id
    @Expose public String description;
    @Expose public String parameters;
    @Expose public String imports;       // extra import lines for listeners.json templates

    public CustomEventBean() {}

    /** Activity-level when var is null/empty. */
    public boolean isActivityEvent() {
        return var == null || var.trim().isEmpty();
    }

    /** Safe display name. */
    public String displayName() {
        if (name != null && name.length() > 0) return name;
        if (headerSpec != null && headerSpec.length() > 0) return headerSpec;
        return "CustomEvent";
    }

    /**
     * Inject user block code into template.
     * Supports %s and %1$s style placeholders.
     */
    public String buildCode(String blockBody) {
        if (code == null) return blockBody != null ? blockBody : "";
        String body = blockBody != null ? blockBody : "";
        String out = code;
        if (out.contains("%1$s")) {
            out = out.replace("%1$s", body);
        }
        // Replace first %s only (template body); leave other format tokens alone if present
        int idx = out.indexOf("%s");
        if (idx >= 0) {
            out = out.substring(0, idx) + body + out.substring(idx + 2);
        } else {
            // A few listeners.json templates mark the body slot with %d / %b / %m instead of %s
            // ("PdfReader" is "//PdfReader\n%d"). Without this the generated file kept a literal
            // "%d" where the user's blocks should be.
            String[] tokens = new String[]{"%d", "%b", "%m", "%f"};
            for (int i = 0; i < tokens.length; i++) {
                int at = out.indexOf(tokens[i]);
                if (at >= 0) {
                    out = out.substring(0, at) + body + out.substring(at + 2);
                    break;
                }
            }
        }
        return out;
    }
}
