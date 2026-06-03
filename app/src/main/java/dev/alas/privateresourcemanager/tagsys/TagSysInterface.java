package dev.alas.privateresourcemanager.tagsys;

import android.net.Uri;

import java.util.List;

public interface TagSysInterface {
    boolean importSource(String tag, Uri ExternUri);
    boolean removeSource(Uri InnerUri);
    List<Uri> getSourceNameByTag(String Tag);
    List<String> getTagNameBySource(Uri InnerUri);

    boolean deleteTag(String tag);
    boolean appendTag(String tag, Uri InnerUri);
    boolean unbindTag(String tag, Uri InnerUri);
    boolean updateTag(String oldTag, String newTag);
}
