package com.example.phishguard;

import android.view.accessibility.AccessibilityNodeInfo;

public class UrlExtractor {

    public static String extractUrlFromNode(AccessibilityNodeInfo node) {
        if (node == null) return null;

        if (node.getViewIdResourceName() != null &&
                node.getViewIdResourceName().contains("url_bar")) {
            CharSequence text = node.getText();
            return text != null ? text.toString() : null;
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                String result = extractUrlFromNode(child);
                if (result != null) return result;
            }
        }
        return null;
    }
}