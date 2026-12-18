package br.com.rss.docgenerator.core.domain;

import java.util.Base64;

public final class SampleLogoAsset {

    public static final String PNG_BASE64 =
            "iVBORw0KGgoAAAANSUhEUgAAACAAAAAgCAYAAABzenr0AAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAAJ"
                    + "cEhZcwAADsMAAA7DAcdvqGQAAABNSURBVFhH7c6xCQAgDETRbOYMDut82geCIOG84gd+k+J4Meba"
                    + "P4v8UAcAgC+g+/I+AH+AKgAl4PXyzi0AvgBVAEpA9+V9AP4AVQAAADiT+YPXRi3U0wAAAABJRU5ErkJggg==";

    public static final String PNG_DATA_URI = "data:image/png;base64," + PNG_BASE64;

    private SampleLogoAsset() {
    }

    public static byte[] pngBytes() {
        return Base64.getDecoder().decode(PNG_BASE64);
    }
}
