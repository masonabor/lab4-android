package com.example.lab4.utils;

import android.os.Bundle;

public class PathUtil {

    public static String extractPath(Bundle bundle) {
        String path;
        if (bundle != null) {
            path = bundle.getString("path");
        } else {
            path = null;
        }
        return path;
    }
}
