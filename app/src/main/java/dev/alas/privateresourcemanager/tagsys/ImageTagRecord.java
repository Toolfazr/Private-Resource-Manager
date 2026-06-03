package dev.alas.privateresourcemanager.tagsys;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "image_tag_records",
        indices = {
                @Index(value = {"tag_index"}),
                @Index(value = {"tag_index", "tag_text"}),
                @Index(value = {"file_path", "tag_index"}, unique = true)
        }
)
public class ImageTagRecord {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "file_path")
    public String filePath;

    @ColumnInfo(name = "display_name")
    public String displayName;

    @ColumnInfo(name = "mime_type")
    public String mimeType;

    public long size;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    @ColumnInfo(name = "tag_text")
    public String tagText;

    @ColumnInfo(name = "tag_index")
    public long tagIndex;

    public ImageTagRecord(String filePath,
                          String displayName,
                          String mimeType,
                          long size,
                          long createdAt,
                          String tagText,
                          long tagIndex) {
        this.filePath = filePath;
        this.displayName = displayName;
        this.mimeType = mimeType;
        this.size = size;
        this.createdAt = createdAt;
        this.tagText = tagText;
        this.tagIndex = tagIndex;
    }
}