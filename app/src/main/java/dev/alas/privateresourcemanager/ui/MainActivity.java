package dev.alas.privateresourcemanager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import dev.alas.privateresourcemanager.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvResources;
    private LinearLayout layoutEmpty;

    private EditText etTagSearch;
    private Button btnSearchByTag;
    private ImageButton btnMore;
    private TextView tvCurrentFilter;

    private FloatingActionButton fabImport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initRecyclerView();
        initListeners();

        updateCurrentFilter("全部资源");
        showEmptyState(true);
    }

    private void initViews() {
        rvResources = findViewById(R.id.rv_resources);
        layoutEmpty = findViewById(R.id.layout_empty);

        etTagSearch = findViewById(R.id.et_tag_search);
        btnSearchByTag = findViewById(R.id.btn_search_by_tag);
        btnMore = findViewById(R.id.btn_more);
        tvCurrentFilter = findViewById(R.id.tv_current_filter);

        fabImport = findViewById(R.id.fab_import);
    }

    private void initRecyclerView() {
        rvResources.setLayoutManager(new GridLayoutManager(this, 3));

        // TODO: 后续接入 ResourceAdapter
        // rvResources.setAdapter(new ResourceAdapter(resourceList));
    }

    private void initListeners() {
        fabImport.setOnClickListener(v ->
                Toast.makeText(this, "导入资源功能待实现", Toast.LENGTH_SHORT).show()
        );

        btnSearchByTag.setOnClickListener(v -> performTagSearch());

        btnMore.setOnClickListener(v -> showMoreMenu());
    }

    private void showMoreMenu() {
        PopupMenu popupMenu = new PopupMenu(this, btnMore);
        popupMenu.getMenu().add("标签管理");

        popupMenu.setOnMenuItemClickListener(item -> {
            if ("标签管理".equals(item.getTitle().toString())) {
                Intent intent = new Intent(MainActivity.this, TagManagementActivity.class);
                startActivity(intent);
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    private void performTagSearch() {
        String tagName = etTagSearch.getText().toString().trim();

        if (TextUtils.isEmpty(tagName)) {
            Toast.makeText(this, "请输入标签名", Toast.LENGTH_SHORT).show();
            return;
        }

        updateCurrentFilter(tagName);

        // TODO: 后续接数据库查询
        // List<Resource> result = queryResourcesByTag(tagName);
        // adapter.updateData(result);

        Toast.makeText(this, "按标签筛选：" + tagName, Toast.LENGTH_SHORT).show();

        showEmptyState(false);
    }

    private void updateCurrentFilter(String tagName) {
        tvCurrentFilter.setText("当前筛选：" + tagName);
    }

    private void showEmptyState(boolean empty) {
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvResources.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();

        // TODO: 后续从数据库重新加载资源
        // loadAllResources();
    }
}