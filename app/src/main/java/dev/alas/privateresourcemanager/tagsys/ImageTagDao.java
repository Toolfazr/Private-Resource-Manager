package dev.alas.privateresourcemanager.tagsys;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ImageTagDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(ImageTagRecord record);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    List<Long> insertAll(List<ImageTagRecord> records);

    @Query("SELECT * FROM image_tag_records ORDER BY created_at DESC")
    List<ImageTagRecord> getAllRecords();

    @Query("SELECT * FROM image_tag_records WHERE id = :id LIMIT 1")
    ImageTagRecord getRecordById(long id);

    @Query("SELECT DISTINCT file_path FROM image_tag_records WHERE tag_index = :tagIndex")
    List<String> getFilePathsByIndex(long tagIndex);

    @Query("SELECT DISTINCT file_path FROM image_tag_records WHERE tag_index = :tagIndex AND tag_text = :tagText")
    List<String> getFilePathsByTag(String tagText, long tagIndex);

    @Query("SELECT * FROM image_tag_records WHERE file_path = :filePath")
    List<ImageTagRecord> getRecordsByFilePath(String filePath);

    @Query("DELETE FROM image_tag_records WHERE file_path = :filePath")
    void deleteImageByFilePath(String filePath);

    @Query("DELETE FROM image_tag_records WHERE file_path = :filePath AND tag_index = :tagIndex")
    void deleteTagFromImage(String filePath, long tagIndex);

    @Query("DELETE FROM image_tag_records")
    void deleteAll();
}