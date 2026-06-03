package dev.alas.privateresourcemanager.tagsys;

import android.app.Service;
import android.content.Intent;
import android.net.Uri;
import android.os.Binder;
import android.os.IBinder;

import java.util.ArrayList;
import java.util.List;

public class TagSysService extends Service implements TagSysInterface{

    public final IBinder binder = new TagSysBinder();
    public class TagSysBinder extends Binder {
        public TagSysService getService() {
            return TagSysService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public boolean importSource(String tag, Uri ExternUri) {
        return false;
    }
    public boolean removeSource(Uri InnerUri) {
        return false;
    }
    public List<Uri> getSourceNameByTag(String Tag) {
        return new ArrayList<>();
    }
    public List<String> getTagNameBySource(Uri InnerUri) {
        return new ArrayList<>();
    }

    public boolean deleteTag(String tag) {
        return false;
    }
    public boolean appendTag(String tag, Uri InnerUri) {
        return false;

    }
    public boolean unbindTag(String tag, Uri InnerUri) {
        return false;
    }
    public boolean updateTag(String oldTag, String newTag) {
        return false;
    }
}

