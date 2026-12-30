package com.suraj.tvdrop;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

public final class ApkProvider extends ContentProvider {
    static final String AUTHORITY = "com.suraj.tvdrop.apks";
    static final String MIME_APK = "application/vnd.android.package-archive";

    static File apkDir(android.content.Context ctx) {
        File dir = new File(ctx.getCacheDir(), "apks");
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        return dir;
    }

    static Uri uriFor(File file) {
        return new Uri.Builder()
                .scheme("content")
                .authority(AUTHORITY)
                .appendPath(file.getName())
                .build();
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public String getType(Uri uri) {
        return MIME_APK;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (!"r".equals(mode)) {
            throw new SecurityException("Read-only provider");
        }
        String name = uri.getLastPathSegment();
        if (name == null || !name.toLowerCase(java.util.Locale.US).endsWith(".apk")
                || name.contains("..") || name.contains("/") || name.contains("\\")) {
            throw new FileNotFoundException("Invalid APK path");
        }
        try {
            File base = apkDir(getContext()).getCanonicalFile();
            File target = new File(base, name).getCanonicalFile();
            String basePrefix = base.getPath() + File.separator;
            if (!target.getPath().startsWith(basePrefix) || !target.isFile()) {
                throw new FileNotFoundException("APK not found");
            }
            return ParcelFileDescriptor.open(target, ParcelFileDescriptor.MODE_READ_ONLY);
        } catch (IOException e) {
            throw new FileNotFoundException("APK inaccessible");
        }
    }

    @Override
    public Cursor query(Uri uri, String[] proj, String sel, String[] selArgs, String sort) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String sel, String[] selArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String sel, String[] selArgs) {
        return 0;
    }
}
