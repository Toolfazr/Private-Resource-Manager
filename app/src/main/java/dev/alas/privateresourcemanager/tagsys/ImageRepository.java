package dev.alas.privateresourcemanager.tagsys;

import android.content.Context;
import android.net.Uri;
import android.os.Environment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageRepository {

    private final Context context;
    private final ImageTagDao imageTagDao;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public ImageRepository(Context context) {
        this.context = context.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(this.context);
        this.imageTagDao = db.imageTagDao();
    }

    public interface SaveCallback {
        void onSuccess(String filePath);

        void onError(Exception e);
    }

    public interface QueryCallback {
        void onResult(List<String> filePaths);

        void onError(Exception e);
    }

    public interface RecordQueryCallback {
        void onResult(List<ImageTagRecord> records);

        void onError(Exception e);
    }

    public void saveImage(Uri sourceUri, List<Tag> tags, SaveCallback callback) {
        executorService.execute(() -> {
            try {
                if (sourceUri == null) {
                    throw new IllegalArgumentException("sourceUri must not be null");
                }

                if (tags == null || tags.isEmpty()) {
                    throw new IllegalArgumentException("tags must not be null or empty");
                }

                File savedFile = copyImageToAppStorage(sourceUri);

                String filePath = savedFile.getAbsolutePath();
                String displayName = savedFile.getName();
                String mimeType = getMimeType(sourceUri);
                long size = savedFile.length();
                long createdAt = System.currentTimeMillis();

                List<ImageTagRecord> records = buildRecords(
                        filePath,
                        displayName,
                        mimeType,
                        size,
                        createdAt,
                        tags
                );

                imageTagDao.insertAll(records);

                if (callback != null) {
                    callback.onSuccess(filePath);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getFilePathsByTag(Tag tag, QueryCallback callback) {
        executorService.execute(() -> {
            try {
                if (tag == null) {
                    throw new IllegalArgumentException("tag must not be null");
                }

                List<String> filePaths = imageTagDao.getFilePathsByTag(
                        tag.tag(),
                        tag.index()
                );

                if (callback != null) {
                    callback.onResult(filePaths);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getFilePathsByIndex(long tagIndex, QueryCallback callback) {
        executorService.execute(() -> {
            try {
                List<String> filePaths = imageTagDao.getFilePathsByIndex(tagIndex);

                if (callback != null) {
                    callback.onResult(filePaths);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getRecordsByFilePath(String filePath, RecordQueryCallback callback) {
        executorService.execute(() -> {
            try {
                if (filePath == null || filePath.isEmpty()) {
                    throw new IllegalArgumentException("filePath must not be null or empty");
                }

                List<ImageTagRecord> records = imageTagDao.getRecordsByFilePath(filePath);

                if (callback != null) {
                    callback.onResult(records);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void deleteImageByFilePath(String filePath) {
        executorService.execute(() -> {
            if (filePath == null || filePath.isEmpty()) {
                return;
            }

            imageTagDao.deleteImageByFilePath(filePath);

            File file = new File(filePath);
            if (file.exists()) {
                file.delete();
            }
        });
    }

    public void deleteTagFromImage(String filePath, Tag tag) {
        executorService.execute(() -> {
            if (filePath == null || filePath.isEmpty() || tag == null) {
                return;
            }

            imageTagDao.deleteTagFromImage(filePath, tag.index());
        });
    }

    private List<ImageTagRecord> buildRecords(String filePath,
                                              String displayName,
                                              String mimeType,
                                              long size,
                                              long createdAt,
                                              List<Tag> tags) {
        Map<Long, Tag> uniqueTags = new LinkedHashMap<>();

        for (Tag tag : tags) {
            if (tag != null) {
                uniqueTags.putIfAbsent(tag.index(), tag);
            }
        }

        if (uniqueTags.isEmpty()) {
            throw new IllegalArgumentException("tags must contain at least one valid tag");
        }

        List<ImageTagRecord> records = new ArrayList<>();

        for (Tag tag : uniqueTags.values()) {
            ImageTagRecord record = new ImageTagRecord(
                    filePath,
                    displayName,
                    mimeType,
                    size,
                    createdAt,
                    tag.tag(),
                    tag.index()
            );

            records.add(record);
        }

        return records;
    }

    private File copyImageToAppStorage(Uri sourceUri) throws Exception {
        File picturesDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);

        if (picturesDir == null) {
            throw new IllegalStateException("Pictures directory is unavailable");
        }

        if (!picturesDir.exists()) {
            boolean created = picturesDir.mkdirs();
            if (!created) {
                throw new IllegalStateException("Failed to create pictures directory");
            }
        }

        String extension = getExtension(sourceUri);
        String fileName = UUID.randomUUID().toString() + "." + extension;
        File targetFile = new File(picturesDir, fileName);

        try (
                InputStream inputStream = context.getContentResolver().openInputStream(sourceUri);
                FileOutputStream outputStream = new FileOutputStream(targetFile)
        ) {
            if (inputStream == null) {
                throw new IllegalArgumentException("Cannot open input stream from Uri");
            }

            byte[] buffer = new byte[8 * 1024];
            int length;

            while ((length = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.flush();
        }

        return targetFile;
    }

    private String getMimeType(Uri uri) {
        String type = context.getContentResolver().getType(uri);
        return type != null ? type : "image/*";
    }

    private String getExtension(Uri uri) {
        String mimeType = getMimeType(uri);

        if ("image/png".equals(mimeType)) {
            return "png";
        } else if ("image/webp".equals(mimeType)) {
            return "webp";
        } else {
            return "jpg";
        }
    }
}